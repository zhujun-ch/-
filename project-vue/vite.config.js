import { defineConfig } from 'vite'
import vue2 from '@vitejs/plugin-vue2'
import path from 'path'

export default defineConfig({
    plugins: [vue2()],
    resolve: {
        alias: {
            '@components': path.resolve(__dirname, 'src/components')
        }
    },
    server: {
        port: 5173,
        proxy: {
            '/api': {
                target: 'http://localhost:8888',
                changeOrigin: true,
                secure: false
            },
            '/images': {
                target: 'http://localhost:8888',
                changeOrigin: true,
                secure: false
            }
        }
    }
})
