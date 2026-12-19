import { execSync } from 'node:child_process';
import { readFileSync } from 'node:fs';
import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';
import tailwindcss from '@tailwindcss/vite';

function stripPlatformTagPrefix(raw: string): string {
  return raw
    .trim()
    .replace(/^(android|apk|ios|ipa|windows|win|exe)-/i, '')
    .replace(/^v/i, '')
    .trim();
}

function resolveReleaseVersion(): string {
  if (process.env.VITE_APP_VERSION) {
    return stripPlatformTagPrefix(process.env.VITE_APP_VERSION) || '1.0.0';
  }
  const refType = process.env.GITHUB_REF_TYPE;
  const refName = process.env.GITHUB_REF_NAME;
  if (refType === 'tag' && refName) {
    return stripPlatformTagPrefix(refName) || '1.0.0';
  }
  try {
    const tag = execSync('git describe --tags --abbrev=0', { stdio: ['ignore', 'pipe', 'ignore'] })
      .toString()
      .trim();
    const clean = stripPlatformTagPrefix(tag);
    if (clean) return clean;
  } catch {
    // Fallback when running outside a git repo with tags
  }
  try {
    const pkg = JSON.parse(readFileSync(new URL('./package.json', import.meta.url), 'utf8')) as {
      version?: string;
    };
    if (pkg.version) return pkg.version;
  } catch {
    // Ignore
  }
  return '1.0.0';
}

export default defineConfig({
  base: './',
  plugins: [react(), tailwindcss()],
  define: {
    __APP_VERSION__: JSON.stringify(resolveReleaseVersion()),
  },
  server: {
    host: '0.0.0.0',
    port: 3000,
    allowedHosts: true,
    hmr: false,
  },
  preview: {
    host: '0.0.0.0',
    port: 3000,
  },
});
