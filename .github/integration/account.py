"""Configure and verify the public account settings used by the release APK."""
import argparse
import base64
import json
import os
from pathlib import Path
import re
from urllib.parse import urlsplit
import zipfile


def public_client_key(key):
    if re.fullmatch(r"sb_publishable_[A-Za-z0-9_-]+", key):
        return True
    jwt = re.fullmatch(r"[A-Za-z0-9_-]+\.([A-Za-z0-9_-]+)\.[A-Za-z0-9_-]+", key)
    if not jwt:
        return False
    try:
        payload = base64.urlsafe_b64decode(jwt[1] + "=" * (-len(jwt[1]) % 4))
        claims = json.loads(payload)
    except ValueError:
        return False
    return isinstance(claims, dict) and claims.get("role") == "anon"


def configure(path):
    url = os.environ.get("NUVIO_SUPABASE_URL", "")
    key = os.environ.get("NUVIO_SUPABASE_ANON_KEY", "")
    if not re.fullmatch(r"https://[A-Za-z0-9.-]+(?::[0-9]+)?(?:/[A-Za-z0-9._~/%-]*)?", url):
        raise SystemExit("Set NUVIO_SUPABASE_URL to the hosted HTTPS API address.")
    try:
        urlsplit(url).port  # Validate the optional port range.
    except ValueError:
        raise SystemExit("NUVIO_SUPABASE_URL has an invalid port.") from None
    if not public_client_key(key):
        raise SystemExit("Set NUVIO_SUPABASE_ANON_KEY to a publishable key or a JWT with the anon role.")
    with path.open("x", encoding="ascii") as properties:
        properties.write(f"NUVIO_SUPABASE_URL={url}\nNUVIO_SUPABASE_ANON_KEY={key}\n")


def verify_apk(path, apk):
    expected = {line.split(b"=", 1)[1] for line in path.read_bytes().splitlines()}
    if len(expected) != 2 or b"" in expected:
        raise SystemExit("Missing account configuration for APK verification.")
    with zipfile.ZipFile(apk) as contents:
        for name in contents.namelist():
            if re.fullmatch(r"classes\d*\.dex", name):
                dex = contents.read(name)
                expected = {value for value in expected if value not in dex}
                if not expected:
                    return
    raise SystemExit("The release APK is missing configured account settings.")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("properties", type=Path)
    parser.add_argument("--verify-apk", type=Path)
    args = parser.parse_args()
    if args.verify_apk:
        verify_apk(args.properties, args.verify_apk)
    else:
        configure(args.properties)
