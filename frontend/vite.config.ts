import { spawnSync } from 'node:child_process'
import { dirname, join } from 'node:path'
import { fileURLToPath } from 'node:url'
import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

const frontendRoot = dirname(fileURLToPath(import.meta.url))

function spaFallbackPages() {
  return {
    name: 'spa-fallback-pages',
    closeBundle() {
      const result = spawnSync(process.execPath, [join(frontendRoot, 'scripts', 'write-spa-fallbacks.mjs')], {
        cwd: frontendRoot,
        stdio: 'inherit',
      })
      if (result.status !== 0) {
        throw new Error('Failed to write SPA fallback pages.')
      }
    },
  }
}

export default defineConfig({
  plugins: [react(), spaFallbackPages()],
  server: {
    port: 5173,
    strictPort: true,
  },
})
