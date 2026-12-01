import { readFile, writeFile } from 'node:fs/promises';

const packages = ['react', 'react-dom', 'scheduler', 'lucide-react'];
const notices = await Promise.all(packages.map(async name => {
  const license = await readFile(new URL(`../node_modules/${name}/LICENSE`, import.meta.url), 'utf8');
  return `${name}\n\n${license.trim()}`;
}));
await writeFile(new URL('../dist/THIRD_PARTY_NOTICES.txt', import.meta.url), notices.join('\n\n---\n\n') + '\n');
