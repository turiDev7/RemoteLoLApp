import { createRequire } from 'node:module';
import { mkdir } from 'node:fs/promises';
import { resolve, join, dirname } from 'node:path';
import { spawnSync } from 'node:child_process';
import { renderMotion } from './trailer-motion.mjs';
import { makeScore } from './trailer-score.mjs';

// Install sharp and @ffmpeg-installer/win32-x64 in a separate directory.
const require = createRequire(process.env.TRAILER_TOOLS
  ? join(process.env.TRAILER_TOOLS, 'package.json') : import.meta.url);
const sharp = require('sharp');
const ffmpeg = join(dirname(require.resolve('@ffmpeg-installer/win32-x64/package.json')), 'ffmpeg.exe');
const root = resolve(import.meta.dirname, '..');
const work = join(root, 'work', 'trailer');
const out = join(root, 'docs', 'trailer', 'RemoteQueue-Trailer.mp4');
const shots = join(root, 'docs', 'screenshots');
function run(args) {
  const p = spawnSync(ffmpeg, ['-hide_banner', '-loglevel', 'error', '-y', ...args], { cwd: work, encoding: 'utf8', maxBuffer: 8e6 });
  if (p.status !== 0) throw new Error(p.stderr || String(p.error));
}
await mkdir(work,{recursive:true}); await mkdir(join(root,'docs','trailer'),{recursive:true});
await renderMotion({ sharp, run, work, shots, out, score: (seconds,cuts) => makeScore(work,seconds,cuts) });
console.log(out);
