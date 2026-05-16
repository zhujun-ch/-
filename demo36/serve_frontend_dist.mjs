import http from 'node:http'
import fs from 'node:fs/promises'
import path from 'node:path'
import { fileURLToPath } from 'node:url'

const root = 'F:\\workshop\\project-vue\\dist'
const port = 5174
const types = {
  '.html': 'text/html; charset=utf-8',
  '.js': 'text/javascript; charset=utf-8',
  '.css': 'text/css; charset=utf-8',
  '.svg': 'image/svg+xml',
  '.png': 'image/png',
  '.woff': 'font/woff',
  '.ttf': 'font/ttf'
}

const server = http.createServer(async (req, res) => {
  try {
    const url = new URL(req.url || '/', `http://127.0.0.1:${port}`)
    let filePath = path.join(root, decodeURIComponent(url.pathname))
    if (!path.normalize(filePath).startsWith(path.normalize(root))) {
      res.writeHead(403)
      res.end('Forbidden')
      return
    }
    const stat = await fs.stat(filePath).catch(() => null)
    if (!stat || stat.isDirectory()) {
      filePath = path.join(root, 'index.html')
    }
    const ext = path.extname(filePath)
    res.writeHead(200, { 'Content-Type': types[ext] || 'application/octet-stream' })
    res.end(await fs.readFile(filePath))
  } catch (error) {
    res.writeHead(500)
    res.end(String(error))
  }
})

server.listen(port, '127.0.0.1', () => {
  console.log(`Serving ${root} at http://127.0.0.1:${port}`)
})
