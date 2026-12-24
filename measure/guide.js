// Made-up playlist and guides for timing guide updates. Usage: node guide.js make <dir> | serve <dir> <port> <MB/s>
const fs = require('fs'), path = require('path'), zlib = require('zlib'), http = require('http')
const { once } = require('events')
const [, , cmd, dir, port, mbps] = process.argv
const H = 3600000
const stamp = ms => new Date(ms).toISOString().replace(/[-:T]/g, '').slice(0, 14) + ' +0000'
let seed = 7
const rnd = n => { seed = (seed * 1103515245 + 12345) & 0x7fffffff; return seed % n }
const words = 'morning evening city river world great little house story market garden night summer winter family road mountain ocean train music kitchen legend secret island forest doctor captain journey history science football cricket racing news weather travel comedy drama classic special report live talk show late early'.split(' ')
const text = n => Array.from({ length: n }, () => words[rnd(words.length)]).join(' ')
async function guide(file, ids, start, version) {
  const gz = zlib.createGzip({ level: 6 }); const out = fs.createWriteStream(file); gz.pipe(out)
  let raw = 0, shows = 0
  const put = async s => { raw += s.length; if (!gz.write(s)) await once(gz, 'drain') }
  await put('<?xml version="1.0" encoding="UTF-8"?>\n<tv>\n')
  for (const id of ids) await put(`<channel id="${id}"><display-name>${id.startsWith('ch') ? 'Channel ' + id.slice(2) : 'Other ' + id}</display-name><icon src="http://logos.invalid/${id}.png"/></channel>\n`)
  for (const id of ids) {
    let at = start, s = ''
    while (at < start + 84 * H) {
      const len = (30 + 30 * rnd(3)) * 60000
      const title = rnd(20) === 0 ? 'To Be Announced' : text(3) + (version > 1 && rnd(10) === 0 ? ' updated' : '')
      s += `<programme start="${stamp(at)}" stop="${stamp(at + len)}" channel="${id}"><title lang="en">${title}</title><desc lang="en">${text(28)} (${1990 + rnd(35)})</desc><category lang="en">${words[rnd(12)]}</category><episode-num system="onscreen">S${1 + rnd(9)}E${1 + rnd(20)}</episode-num></programme>\n`
      at += len; shows++
    }
    await put(s)
  }
  await put('</tv>\n'); gz.end(); await once(out, 'close')
  console.log(path.basename(file), ids.length, 'channels', shows, 'shows', (raw / 1048576).toFixed(0) + ' MB', (fs.statSync(file).size / 1048576).toFixed(1) + ' MB zipped')
}
const range = (a, b, p = 'ch') => Array.from({ length: b - a }, (_, i) => p + (a + i))
async function make() {
  fs.mkdirSync(dir, { recursive: true })
  let m = '#EXTM3U\n'
  for (let i = 0; i < 10000; i++) m += `#EXTINF:-1 tvg-id="ch${i}" group-title="Group ${i % 40}",Channel ${i}\nhttp://stream.invalid/live/${i}.ts\n`
  fs.writeFileSync(path.join(dir, 'list.m3u'), m)
  const start = Math.floor(Date.now() / H) * H - 12 * H
  for (const v of [1, 2]) {
    seed = 7 * v
    // The second version of guide 1 no longer has 300 channels that guide 3 also lists.
    const g1 = range(0, 4000).filter(id => v === 1 || !(+id.slice(2) >= 500 && +id.slice(2) < 800))
    await guide(path.join(dir, `guide1.v${v}.xml.gz`), g1, start, v)
    await guide(path.join(dir, `guide2.v${v}.xml.gz`), range(4000, 8000), start, v)
    await guide(path.join(dir, `guide3.v${v}.xml.gz`), [...range(7000, 10000), ...range(0, 1000), ...range(0, 500, 'x')], start, v)
  }
}
function serve() {
  let version = 1
  const rate = +mbps * 1048576
  http.createServer(async (req, res) => {
    const name = path.basename(req.url.split('?')[0])
    if (name.startsWith('version')) { version = +name.slice(7); return res.end('ok ' + version) }
    const file = path.join(dir, name.endsWith('.gz') ? name.replace('.xml.gz', `.v${version}.xml.gz`) : name)
    if (!fs.existsSync(file)) { res.statusCode = 404; return res.end() }
    const data = fs.readFileSync(file), t0 = Date.now()
    res.writeHead(200, { 'Content-Length': data.length, 'Content-Type': 'application/octet-stream' })
    for (let at = 0; at < data.length && !res.destroyed; at += 65536) {
      res.write(data.subarray(at, at + 65536))
      const due = (at + 65536) / rate * 1000 - (Date.now() - t0)
      if (due > 5) await new Promise(r => setTimeout(r, due))
    }
    res.end(); console.log(new Date().toISOString(), name, 'v' + version, Date.now() - t0, 'ms')
  }).listen(+port, '127.0.0.1', () => console.log('listening'))
}
cmd === 'make' ? make() : serve()
