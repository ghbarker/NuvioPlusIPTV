"""Made-up channels and guide for emulator checks. Nothing here is real."""
import os, sys, time, shutil, subprocess, threading
from http.server import ThreadingHTTPServer, BaseHTTPRequestHandler
HOST = "10.0.2.2:8627"
D = "/tmp/emu-media"; os.makedirs(D + "/hls", exist_ok=True)
FLAGS = {}
def src(tone, video=True):
    a = ["ffmpeg", "-hide_banner", "-loglevel", "error", "-re"]
    if video:
        a += ["-f", "lavfi", "-i", "testsrc2=size=640x360:rate=25"]
    a += ["-f", "lavfi", "-i", f"sine=frequency={tone}:sample_rate=48000"]
    if video:
        a += ["-c:v", "libx264", "-preset", "ultrafast", "-pix_fmt", "yuv420p", "-g", "50", "-b:v", "600k"]
    a += ["-c:a", "aac", "-b:a", "96k"]
    return a
CHANNELS = [  # name, group, path, guide id
    ("News One", "News", "live/one.ts", "one"),
    ("News Two", "News", "live/two.ts", "two"),
    ("News Three", "News", "live/three.ts", "three"),
    ("Movies One", "Movies", "live/four.ts", "four"),
    ("Movies Two", "Movies", "live/five.ts", "five"),
    ("Radio One", "Radio", "radio/one.ts", "radio"),
    ("Rewind HLS", "Extra", "hls/live.m3u8", "hls"),
    ("Backup Test", "Extra", "broken/x.ts", "bk"),
    ("Looks Like HLS", "Extra", "hls/plain-stream.m3u8", "fake"),
    ("Backup Test", "Spare", "live/six.ts", "bk"),
]
def playlist():
    out = [f'#EXTM3U x-tvg-url="http://{HOST}/guide.xml"']
    for i, (n, g, p, gid) in enumerate(CHANNELS, 1):
        if FLAGS.get("rename") and n.startswith("News"):
            n = n + " HD"
        radio = ' radio="true"' if g == "Radio" else ""
        out.append(f'#EXTINF:-1 tvg-id="{gid}" tvg-chno="{i}" group-title="{g}"{radio},{n}')
        out.append(f"http://{HOST}/{p}")
    return "\n".join(out) + "\n"
def guide():
    out = ['<?xml version="1.0" encoding="UTF-8"?>', "<tv>"]
    ids = sorted({c[3] for c in CHANNELS})
    for c in ids:
        out.append(f'<channel id="{c}"><display-name>{c}</display-name></channel>')
    base = (int(time.time()) // 1800) * 1800 - 24 * 3600
    for c in ids:
        for k in range(96):
            a, b = base + k * 1800, base + (k + 1) * 1800
            f = lambda t: time.strftime("%Y%m%d%H%M%S +0000", time.gmtime(t))
            out.append(f'<programme start="{f(a)}" stop="{f(b)}" channel="{c}"><title>{c.title()} show {k}</title><desc>Made-up programme.</desc></programme>')
    out.append("</tv>")
    return "\n".join(out)
def hls_writer():
    subprocess.run(src(500) + ["-f", "hls", "-hls_time", "4", "-hls_list_size", "450", "-hls_flags", "delete_segments",
                    "-hls_segment_filename", D + "/hls/s%05d.ts", D + "/hls/live.m3u8"])
class H(BaseHTTPRequestHandler):
    def log_message(self, fmt, *a):
        print(time.strftime("%H:%M:%S"), fmt % a, flush=True)
    def send(self, body, kind):
        self.send_response(200); self.send_header("Content-Type", kind)
        self.send_header("Content-Length", str(len(body))); self.end_headers(); self.wfile.write(body)
    def pipe(self, args):
        self.send_response(200); self.send_header("Content-Type", "video/mp2t"); self.end_headers()
        p = subprocess.Popen(args + ["-f", "mpegts", "pipe:1"], stdout=subprocess.PIPE)
        sent = 0
        try:
            while True:
                b = p.stdout.read1(65536)
                if not b: break
                self.wfile.write(b); sent += len(b)
        except Exception as e:
            print("closed", self.path, e, flush=True)
        finally:
            p.kill(); print("sent", sent, "bytes for", self.path, flush=True)
    def do_GET(self):
        path = self.path.split("?")[0].lstrip("/")
        if path == "list.m3u": return self.send(playlist().encode(), "audio/x-mpegurl")
        if path == "guide.xml": return self.send(guide().encode(), "application/xml")
        if path.startswith("flag/"):
            k, v = path.split("/")[1:3]; FLAGS[k] = v == "1"; return self.send(b"ok", "text/plain")
        if FLAGS.get("down") and path.startswith("hls/"):
            self.send_response(503); self.end_headers(); return
        if path == "hls/plain-stream.m3u8":  # never ends, is not a playlist
            return self.pipe(src(700))
        if path == "radio/one.ts": return self.pipe(src(330, video=False))
        if path.startswith("live/"):
            return self.pipe(src({"one": 300, "two": 400, "three": 450}.get(path[5:-3], 600)))
        if path.startswith("hls/"):
            f = D + "/" + path
            if os.path.isfile(f):
                return self.send(open(f, "rb").read(), "application/vnd.apple.mpegurl" if f.endswith("m3u8") else "video/mp2t")
        self.send_response(404); self.end_headers()
shutil.rmtree(D + "/hls", ignore_errors=True); os.makedirs(D + "/hls")
threading.Thread(target=hls_writer, daemon=True).start()
ThreadingHTTPServer(("127.0.0.1", 8627), H).serve_forever()
