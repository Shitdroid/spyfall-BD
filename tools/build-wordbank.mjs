// Builds the bundled word database.
// Source: src/data/wordbank.ts (curated list) + src/data/difficulty-overrides.json (tier review).
// Output: public/wordbank.json, copied into the Android assets folder.
// The CSV itself is not shipped. The CSV was only the starting point.
import { readFileSync, writeFileSync, mkdirSync, copyFileSync } from 'node:fs';

const src = readFileSync(new URL('../data/wordbank.ts', import.meta.url), 'utf8');
const raw = src.split('const RAW = `')[1].split('`;')[0];

const order = { easy: 0, medium: 1, hard: 2 };
const key = (s) =>
  s
    .toLowerCase()
    .replace(/[\u2018\u2019']/g, '')
    .replace(/[^a-z0-9\u0980-\u09FF]+/g, '_')
    .replace(/^_|_$/g, '');

const OVERRIDES = JSON.parse(
  readFileSync(new URL('../data/difficulty-overrides.json', import.meta.url), 'utf8'),
);
const forced = new Map();
for (const [catId, tiers] of Object.entries(OVERRIDES)) {
  if (catId.startsWith('_')) continue;
  for (const [tierName, names] of Object.entries(tiers)) {
    for (const name of names) forced.set(`${key(name)}|${catId}`, tierName);
  }
}

const cats = [];
const rows = [];
let cat = null;
let applied = 0;

for (const line of raw.split('\n')) {
  const t = line.trim();
  if (!t) continue;
  if (t.startsWith('CATEGORY ')) {
    const [id, en, bn] = t.slice(9).split('|');
    cat = { id, en, bn };
    cats.push(cat);
    continue;
  }
  const [en, bn, difficulty] = t.split('|');
  const override = forced.get(`${key(en)}|${cat.id}`);
  if (override) applied++;
  rows.push({
    en: en.trim(),
    bn: bn.trim(),
    difficulty: override ?? difficulty,
    category: cat.id,
  });
}

const words = new Map();
const conflicts = [];
for (const r of rows) {
  const id = key(r.en);
  const found = words.get(id);
  if (!found) {
    words.set(id, {
      id,
      en: r.en,
      bn: r.bn,
      difficulty: r.difficulty,
      categories: [r.category],
      image: null,
    });
    continue;
  }
  if (!found.categories.includes(r.category)) found.categories.push(r.category);
  if (found.bn !== r.bn) conflicts.push(`${id}: bangla label differs (${found.bn} / ${r.bn})`);
  if (found.difficulty !== r.difficulty) {
    // One tier per concept: keep the harder label so easy rounds cannot pick a hard idea.
    conflicts.push(`${id}: tier ${found.difficulty} vs ${r.difficulty}`);
    if (order[r.difficulty] > order[found.difficulty]) found.difficulty = r.difficulty;
  }
}

const list = [...words.values()];
for (const c of cats) c.wordCount = list.filter((w) => w.categories.includes(c.id)).length;

const db = { version: 1, sourceRows: rows.length, categories: cats, words: list };

const assetsDir = new URL('../android/app/src/main/assets', import.meta.url);
mkdirSync(assetsDir, { recursive: true });
writeFileSync(new URL('../android/app/src/main/assets/wordbank.json', import.meta.url), JSON.stringify(db, null, 1));

const tier = { easy: 0, medium: 0, hard: 0 };
for (const w of list) tier[w.difficulty]++;
console.log(`rows ${rows.length} -> unique words ${list.length} (${rows.length - list.length} merged)`);
console.log(`override labels applied: ${applied} / ${rows.length}`);
console.log(`tiers easy ${tier.easy} / medium ${tier.medium} / hard ${tier.hard}`);
for (const c of cats) {
  const ws = list.filter((w) => w.categories.includes(c.id));
  const t = { easy: 0, medium: 0, hard: 0 };
  for (const w of ws) t[w.difficulty]++;
  console.log(`  ${c.id}: ${ws.length} (e${t.easy}/m${t.medium}/h${t.hard})`);
}
console.log(`tier conflicts: ${conflicts.length}`);
for (const c of conflicts) console.log('  ' + c);
