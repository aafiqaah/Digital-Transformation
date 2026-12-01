import { readFile, mkdir, writeFile } from 'node:fs/promises';
import { resolve } from 'node:path';

const dist = new URL('../dist/', import.meta.url);
const html = await readFile(new URL('index.html', dist), 'utf8');
const script = html.match(/<script type="module" crossorigin src="([^"]+)"><\/script>/);
const css = html.match(/<link rel="stylesheet" crossorigin href="([^"]+)">/);
if (!script || !css) throw new Error('Expected the single-entry Vite build output.');
const jsContent = await readFile(new URL(script[1], dist), 'utf8');
const cssContent = await readFile(new URL(css[1], dist), 'utf8');
const notices = await readFile(new URL('THIRD_PARTY_NOTICES.txt', dist), 'utf8');
const standalone = html
  .replace(script[0], () => `<script type="module">\n${jsContent.replace(/<\/script/gi, '<\\/script')}\n</script>`)
  .replace(css[0], () => `<style>\n${cssContent}\n</style>`)
  .replace('</body>', () => `<!-- Third-party notices\n${notices.replace(/-->/g, '--&gt;')}-->\n</body>`);
const output = resolve(process.argv[2] ?? 'artifacts');
await mkdir(output, { recursive: true });
await writeFile(resolve(output, 'MOST_JobFlow_Offline.html'), standalone);
