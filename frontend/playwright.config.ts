import { defineConfig } from '@playwright/test'
import process from 'node:process'

export default defineConfig({
  testDir: './e2e',
  timeout: 60_000,
  use: {
    baseURL: 'http://localhost:5173',
    browserName: 'chromium',
    launchOptions: process.env.CONSENTHUB_CHROMIUM_EXECUTABLE
      ? { executablePath: process.env.CONSENTHUB_CHROMIUM_EXECUTABLE }
      : undefined,
  },
})
