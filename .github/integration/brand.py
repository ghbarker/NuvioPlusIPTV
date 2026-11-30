"""Brand the full release test variant on a merged Nuvio + IPTV candidate checkout."""
import argparse
import os
from pathlib import Path
import re
import stat
import sys
import tempfile

APP_ID = "com.nuvio.livetv.integration"
APP_NAME = "Nuvio + IPTV Integration"
GRADLE = Path("app/build.gradle.kts")
REPOSITORY = Path("app/src/full/java/com/nuvio/tv/updater/UpdateRepository.kt")
JOBS = Path("app/src/full/java/com/nuvio/tv/updater/UpdateJobService.kt")
MANIFESTS = (Path("app/src/main/AndroidManifest.xml"), Path("app/src/full/AndroidManifest.xml"))
START = "        // BEGIN personal integration variant"
END = "        // END personal integration variant"
GUARD = '        if (!isPlaystore) variant.applicationId.set(if (testBuild) "com.nuvio.livetv.test" else "com.nuvio.livetv")'
DEFAULT_ID = '        applicationId = "com.nuvio.tv"'
DEFAULT_LABEL = '        manifestPlaceholders["personalLauncherLabel"] = "@string/app_name"'
LABEL_REF = 'android:label="@string/app_name"'
LABEL_PLACEHOLDER = 'android:label="${personalLauncherLabel}"'

def require_once(text, needle, file):
    if text.count(needle) != 1:
        raise ValueError(f"{file}: expected exactly one {needle!r}; review upstream changes")

def ensure_after(text, anchor, new_line, file):
    require_once(text, anchor, file)
    joined = anchor + "\n" + new_line
    if new_line in text:
        require_once(text, joined, file)
        return text
    return text.replace(anchor,joined)

def render(root, code, name, previous):
    paths = (GRADLE, REPOSITORY, JOBS, *MANIFESTS)
    original = {p:(root/p).read_bytes() for p in paths}
    files = {p:raw.decode("utf-8").replace("\r\n","\n") for p,raw in original.items()}
    gradle = files[GRADLE]
    for anchor in (GUARD, 'onVariants(selector().withBuildType("release")) { variant ->',
                   'val testBuild = (findProperty("livetvTestBuild") as String?)?.toBoolean() == true',
                   'android.sourceSets.getByName("release").res.srcDir("src/livetvTest/res")',
                   'buildConfigField("boolean", "FEATURE_IN_APP_UPDATES_ENABLED", "true")'):
        require_once(gradle,anchor,GRADLE)
    gradle=ensure_after(gradle,DEFAULT_ID,DEFAULT_LABEL,GRADLE)
    old_block = re.compile(re.escape(START)+r".*?"+re.escape(END),re.S)
    if START in gradle or END in gradle:
        require_once(gradle, START, GRADLE)
        require_once(gradle, END, GRADLE)
        block = old_block.search(gradle)
        if not block or GUARD+"\n"+block.group() not in gradle:
            raise ValueError("Unexpected integration block placement")
        old=re.search(r'out\.versionCode\.set\((\d+)\)',block.group())
        old_name=re.search(r'out\.versionName\.set\("([^"]+)"\)',block.group())
        if not old or not old_name or block.group()!=variant_block(int(old[1]),old_name[1]):
            raise ValueError("Existing branding block differs from the expected template")
        if code<int(old[1]) or (code==int(old[1]) and name!=old_name[1]):
            raise ValueError("Version code must increase when replacing a branded build")
        gradle=gradle.replace(GUARD+"\n"+block.group(),GUARD)
    if previous is not None and code<=previous:
        raise ValueError("Version code must be greater than the last distributed integration version")
    files[GRADLE] = gradle.replace(GUARD,GUARD+"\n"+variant_block(code,name))
    for p in MANIFESTS:
        text=files[p]
        if LABEL_REF in text and LABEL_PLACEHOLDER in text:
            raise ValueError(f"{p}: partially replaced label references")
        if LABEL_REF not in text and LABEL_PLACEHOLDER not in text:
            raise ValueError(f"{p}: expected app/launcher labels were not found")
        files[p]=text.replace(LABEL_REF,LABEL_PLACEHOLDER)
    repo=files[REPOSITORY]
    for anchor in ('if (BuildConfig.NUVIO_CHANNEL == "test")', 'class NoEligibleUpdateException(channel: UpdateChannel)'):
        require_once(repo,anchor,REPOSITORY)
    files[REPOSITORY]=ensure_after(repo,"    suspend fun getLatestUpdate(channel: UpdateChannel): Result<AppUpdate> {",
                                   "        if (!BuildConfig.FEATURE_IN_APP_UPDATES_ENABLED) return Result.failure(NoEligibleUpdateException(channel))",REPOSITORY)
    files[JOBS]=ensure_after(files[JOBS],"    override fun onStartJob(params: JobParameters): Boolean {",
                             "        if (!BuildConfig.FEATURE_IN_APP_UPDATES_ENABLED) return false",JOBS)
    changes={}
    for p,text in files.items():
        if b'\r\n' in original[p]:
            text=text.replace('\n','\r\n')
        data=text.encode("utf-8")
        if data!=original[p]:changes[p]=data
    return changes

def variant_block(code,name):
    return "\n".join([START, '        if (!isPlaystore && testBuild) {',
        f'            variant.applicationId.set("{APP_ID}")',
        f'            variant.manifestPlaceholders.put("personalLauncherLabel", "{APP_NAME}")',
        '            requireNotNull(variant.buildConfigFields).put("FEATURE_IN_APP_UPDATES_ENABLED",',
        '                com.android.build.api.variant.BuildConfigField("boolean", "false", null))',
        '            variant.outputs.forEach { out ->',f'                out.versionCode.set({code})',
        f'                out.versionName.set("{name}")','            }','        }',END])

def main():
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument("checkout",type=Path)
    p.add_argument("--version-code",required=True,type=int)
    p.add_argument("--previous-version-code",type=int,help="last code actually distributed for this application ID")
    p.add_argument("--version-name",help="defaults to integration.<version-code>")
    p.add_argument("--check",action="store_true",help="require the checkout already matches the requested branding")
    a=p.parse_args()
    name=a.version_name if a.version_name is not None else f"integration.{a.version_code}"
    if not 1<=a.version_code<=2_100_000_000 or not re.fullmatch(r"[0-9A-Za-z][0-9A-Za-z._+-]{0,79}",name):
        p.error("invalid Android version code or version name")
    try:
        edits=render(a.checkout.resolve(strict=True),a.version_code,name,a.previous_version_code)
        if a.check and edits: raise ValueError("checkout is not branded for the requested version")
        for rel,data in edits.items():
            path=a.checkout/rel
            with tempfile.NamedTemporaryFile(dir=path.parent,delete=False) as f:
                tmp=Path(f.name)
                try:
                    f.write(data)
                except BaseException:
                    tmp.unlink(missing_ok=True)
                    raise
            try:
                os.chmod(tmp,stat.S_IMODE(path.stat().st_mode))
                os.replace(tmp,path)
            finally:tmp.unlink(missing_ok=True)
    except (OSError,ValueError) as exc:
        p.exit(2,f"branding error: {exc}\n")
    print(f"{APP_ID} {name} ({a.version_code}), {len(edits)} file(s) changed")

if __name__=="__main__":
    main()
