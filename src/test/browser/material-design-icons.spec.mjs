import test from 'node:test';
import assert from 'node:assert/strict';

const { openFixture, assertCleanLoad, closeBrowser } = await import(process.env.JWEBMP_BROWSER_HARNESS);
const dir = process.env.PLUGIN_DIR;
const FAMILIES = { Filled: 'Material Icons', Outlined: 'Material Icons Outlined', Rounded: 'Material Icons Round', TwoTone: 'Material Icons Two Tone', Sharp: 'Material Icons Sharp' };

test.after(closeBrowser);

/**
 * Runs in the page. The icon is a ligature: the element's text is the icon name and the font replaces it with one glyph.
 * A name the font has no ligature for stays literal text, so the element is far wider than one em and draws the letters.
 * Each element is measured in the DOM and painted on a canvas with its own font and with a plain fallback.
 */
const LIGATURE_PROBE = () => {
  const SIZE = 48;
  const paint = (text, family) => {
    const c = document.createElement('canvas'); c.width = SIZE * 3; c.height = SIZE * 2;
    const x = c.getContext('2d', { willReadFrequently: true });
    x.font = `${SIZE}px ${family}`; x.textBaseline = 'alphabetic'; x.fillStyle = '#000'; x.fillText(text, 2, SIZE * 1.2);
    const w = x.measureText(text).width;
    const d = x.getImageData(0, 0, c.width, c.height).data;
    let ink = 0, h = 7; for (let i = 3; i < d.length; i += 4) { if (d[i] > 8) ink++; h = (h * 31 + d[i]) >>> 0; }
    return { ink, key: String(h), width: w };
  };
  return (els) => els.map((el) => {
    const cs = getComputedStyle(el);
    const text = el.textContent;
    const family = cs.fontFamily;
    const rect = el.getBoundingClientRect();
    const real = paint(text, family), fallback = paint(text, 'serif');
    return { name: el.getAttribute('data-icon'), theme: el.getAttribute('data-theme'), cls: el.className, text, family, fontSize: parseFloat(cs.fontSize), width: rect.width, height: rect.height,
      ink: real.ink, canvasWidth: real.width, differsFromFallback: real.key !== fallback.key };
  });
};

const loadFonts = (page) => page.evaluate(async (fams) => { await Promise.all(Object.values(fams).map((f) => document.fonts.load(`48px "${f}"`))); return Object.values(fams).map((f) => document.fonts.check(`48px "${f}"`)); }, FAMILIES);

test('every icon constant resolves to a ligature glyph in every theme font', async () => {
  const f = await openFixture(dir, 'material-design-icons-all', { jwScript: false });
  try {
    assertCleanLoad(f);
    const loaded = await loadFonts(f.page);
    assert.deepEqual(loaded, Object.values(FAMILIES).map(() => true), 'a theme font face did not load: ' + JSON.stringify(loaded));
    const results = await f.page.evaluate(`(${LIGATURE_PROBE.toString()})()(Array.from(document.querySelectorAll('#all i')))`);
    assert.ok(results.length >= 4600, 'expected every constant in every theme, got ' + results.length);
    assert.deepEqual([...new Set(results.map((r) => r.theme))].sort(), Object.keys(FAMILIES).sort());
    const bad = [];
    for (const r of results) {
      const expectedFamily = FAMILIES[r.theme];
      const problems = [];
      if (!r.family.replace(/["']/g, '').startsWith(expectedFamily)) problems.push(`family ${r.family}`);
      // a ligature collapses to a single square glyph; literal text would be many em wide
      if (!(r.width > 0 && r.width <= r.fontSize * 1.5)) problems.push(`width ${r.width} for font-size ${r.fontSize}`);
      if (!(r.canvasWidth <= 48 * 1.5)) problems.push(`canvas width ${r.canvasWidth}`);
      if (r.ink === 0) problems.push('draws nothing');
      if (!r.differsFromFallback) problems.push('same as fallback font');
      if (problems.length) bad.push(`${r.theme}/${r.name}: ${problems.join(', ')}`);
    }
    assert.deepEqual(bad.slice(0, 40), [], `${bad.length} of ${results.length} icons do not resolve to a glyph:\n` + bad.slice(0, 40).join('\n'));
  } finally { await f.close(); }
});

test('size, colour scheme, inactive, defaults and nulls render the classes and inline style the plugin emitted', async () => {
  const f = await openFixture(dir, 'material-design-icons-variants', { jwScript: false });
  try {
    assertCleanLoad(f);
    await loadFonts(f.page);
    const by = (name) => f.page.locator(`[data-case="${name}"]`);
    const info = (name) => by(name).evaluate((e) => { const cs = getComputedStyle(e); return { cls: e.className, color: cs.color, size: cs.fontSize, w: e.getBoundingClientRect().width, text: e.textContent, family: cs.fontFamily }; });
    const plain = await info('plain'), big = await info('big'), small = await info('small'), dark = await info('dark'), inactive = await info('inactive');
    assert.equal(plain.size, '24px'); assert.equal(big.size, '48px'); assert.equal(small.size, '18px');
    assert.ok(Math.abs(big.w - 48) < 3 && Math.abs(plain.w - 24) < 3 && Math.abs(small.w - 18) < 3, `glyph boxes follow the size: ${small.w} ${plain.w} ${big.w}`);
    assert.equal(plain.color, 'rgba(0, 0, 0, 0.54)');
    assert.equal(dark.color, 'rgb(255, 255, 255)');
    assert.equal(inactive.color, 'rgba(0, 0, 0, 0.26)');
    assert.match(inactive.family, /Outlined/);
    // defaults and nulls: filled, 24px, the question_answer fallback icon
    const none = await info('none');
    assert.equal(none.text, 'question_answer');
    assert.equal(none.size, '24px');
    assert.ok(none.w > 0 && none.w <= 36, 'the fallback icon must be one glyph, width ' + none.w);
    const nulls = await info('nulls');
    assert.equal(nulls.cls, 'material-icons md-dark md-24');
    assert.equal(nulls.size, '24px');
    // accessibility: the ligature text of a bare icon IS its accessible text ("search"); aria-hidden removes it, role=img + aria-label names it
    const tree = await f.page.locator('body').ariaSnapshot();
    assert.equal(await by('decorative').getAttribute('aria-hidden'), 'true');
    const labelled = f.page.getByRole('img', { name: 'Search' });
    assert.equal(await labelled.count(), 1);
    // the decorative icon contributes no "search" text; the unlabelled one does (it is read aloud as the ligature name)
    const outsideTheImage = tree.split(String.fromCharCode(10)).filter((l) => !/\bimg\b/.test(l)).join(String.fromCharCode(10));
    assert.equal((outsideTheImage.match(/search/gi) ?? []).length, 1, 'only the unlabelled icon may expose its ligature text: ' + tree);
  } finally { await f.close(); }
});

test('without the stylesheet the ligature text shows as literal words (regression guard)', async () => {
  const f = await openFixture(dir, 'material-design-icons-variants', {
    jwScript: false,
    extraRoutes: { '/node_modules/material-icons/iconfont/material-icons.css': (req, res) => { res.writeHead(404); res.end('gone'); return true; } },
  });
  try {
    assert.ok(f.failedRequests.some((x) => x.includes('material-icons.css')));
    const w = await f.page.locator('[data-case="none"]').evaluate((e) => e.getBoundingClientRect().width);
    assert.ok(w > 60, 'without the font the name "question_answer" must be wide literal text, got ' + w);
  } finally { await f.close(); }
});

test('without the font file the icons are not drawn as glyphs (regression guard)', async () => {
  const f = await openFixture(dir, 'material-design-icons-variants', {
    jwScript: false,
    extraRoutes: Object.fromEntries(['woff2', 'woff', 'ttf', 'otf'].map((ext) => [`/node_modules/material-icons/iconfont/material-icons.${ext}`, (req, res) => { res.writeHead(404); res.end('gone'); return true; }])),
  });
  try {
    assert.ok(f.failedRequests.some((x) => /material-icons\.(woff2|woff|ttf|otf)/.test(x)), JSON.stringify(f.failedRequests));
    const w = await f.page.locator('[data-case="none"]').evaluate((e) => e.getBoundingClientRect().width);
    assert.ok(w > 60, 'literal text expected without the font file, got ' + w);
  } finally { await f.close(); }
});
