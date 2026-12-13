import crypto from 'node:crypto';
import fs from 'node:fs';
import path from 'node:path';
import { z } from 'zod';
import { ServiceError } from './geminiService';

export type ImageProviderName = 'Pixabay' | 'Wikimedia Commons';

export interface RecipeImageResult {
  imageUrl: string;
  dishName: string;
  provider: ImageProviderName;
  photographer: string;
  license?: string;
  licenseUrl?: string;
  sourceUrl: string;
  attribution: string;
  width: number;
  height: number;
}

export interface RecipeImageSearchPayload {
  success: true;
  cached: boolean;
  providerConfigured: {
    pixabay: boolean;
    wikimedia: true;
  };
  image: RecipeImageResult | null;
}

interface RawCandidate {
  provider: ImageProviderName;
  title: string;
  tags: string;
  description: string;
  downloadUrl: string;
  sourceUrl: string;
  photographer: string;
  license?: string;
  licenseUrl?: string;
  width: number;
  height: number;
  mimeType: string;
}

interface CacheIndexEntry {
  expiresAt: number;
  image: (Omit<RecipeImageResult, 'imageUrl'> & { cachedFilename: string }) | null;
}

interface CacheIndexFile {
  queries: Record<string, CacheIndexEntry>;
  urlToFile: Record<string, string>;
}

const IMAGE_CACHE_DIR = path.resolve(__dirname, '..', '..', '.image-cache');
const CACHE_INDEX_PATH = path.join(IMAGE_CACHE_DIR, 'index.json');
const DEFAULT_CACHE_TTL_MS = 24 * 60 * 60 * 1000; // 24 hours (satisfies Pixabay API caching requirement)
const REQUEST_TIMEOUT_MS = 12_000;
const DOWNLOAD_TIMEOUT_MS = 15_000;
const MAX_DOWNLOAD_BYTES = 5 * 1024 * 1024;
const MIN_DOWNLOAD_BYTES = 2_000;
const MAX_CACHED_FILES = 150;
const MAX_QUERY_CACHE_ENTRIES = 300;
const MIN_RELEVANCE_SCORE = 45;

// Compliant Wikimedia User-Agent per Wikimedia API etiquette policy
const WIKIMEDIA_USER_AGENT =
  'RecipicApp/1.0 (Filipino cooking assistant; https://github.com/recipic-app; contact@recipic.local)';

const SAFE_CACHE_FILENAME_REGEX = /^img-[a-f0-9]{16}\.(jpg|png|webp)$/;

// Protein / main-ingredient contradiction groups (prevents Shrimp Sinigang showing for Fish Sinigang,
// Chicken Inasal showing for Beef Tapsilog, Pork Adobo showing for Chicken Adobo, etc.)
const PROTEIN_GROUPS: Record<string, string[]> = {
  fish: [
    'isda',
    'fish',
    'bangus',
    'milkfish',
    'tilapia',
    'maya-maya',
    'lapu-lapu',
    'salmon',
    'tuna',
    'galunggong',
    'tanigue',
    'mackerel',
    'pompano',
    'hito',
    'catfish',
    'pampano',
    'sardines',
  ],
  shrimp: ['hipon', 'shrimp', 'prawn', 'prawns', 'sugpo', 'suahe'],
  pork: ['baboy', 'pork', 'liempo', 'lechon', 'bacon', 'ham', 'belly', 'pata', 'spareribs', 'ribs', 'bagnet', 'chicharon'],
  beef: ['beef', 'baka', 'tapa', 'tapsilog', 'brisket', 'sirloin', 'steak', 'bulalo', 'oxtail', 'shank', 'kaldereta'],
  chicken: ['manok', 'chicken', 'inasal', 'poultry', 'drumstick', 'wings', 'thigh', 'breast', 'chicksilog'],
  squid: ['pusit', 'squid', 'calamari'],
  crab: ['alimango', 'alimasag', 'crab'],
  tofu: ['tofu', 'tokwa'],
};

// Mutually exclusive iconic dishes that should never substitute for each other
const DISTINCT_DISH_FAMILIES = [
  'sinigang',
  'adobo',
  'tinola',
  'tapsilog',
  'inasal',
  'pancit',
  'monggo',
  'turon',
  'sisig',
  'kare-kare',
  'bicol express',
  'caldereta',
  'kaldereta',
  'menudo',
  'afritada',
  'mechado',
  'laing',
  'pinakbet',
  'pakbet',
  'bulalo',
  'nilaga',
  'paksiw',
  'dinuguan',
  'bistek',
  'lumpia',
  'longsilog',
  'tocilog',
  'bangsilog',
  'longganisa',
  'tocino',
  'halo-halo',
  'leche flan',
  'bibingka',
  'puto',
  'arroz caldo',
  'lugaw',
  'champorado',
  'batchoy',
  'lomi',
  'palabok',
  'bihon',
  'canton',
  'sotanghon',
  'spaghetti',
  'ramen',
  'curry',
];

const NON_FOOD_REJECT_TERMS = [
  'logo',
  'icon',
  'flag',
  'map',
  'coat of arms',
  'emblem',
  'diagram',
  'chart',
  'screenshot',
  'storefront',
  'exterior',
  'building',
  'signboard',
  'billboard',
  'menu board',
  'price list',
  'aquarium',
  'live fish',
  'swimming',
  'farm',
  'rooster',
  'hen',
  'cow',
  'cattle',
  'piglet',
  'portrait',
  'selfie',
  'wedding',
  'festival parade',
  'cartoon',
  'clipart',
  'vector',
];

const GENERIC_WORDS = new Set([
  'the',
  'and',
  'with',
  'for',
  'style',
  'easy',
  'classic',
  'homemade',
  'traditional',
  'authentic',
  'recipe',
  'dish',
  'meal',
  'food',
  'filipino',
  'pinoy',
  'low',
  'carb',
  'sodium',
  'healthy',
  'quick',
  'simple',
  'beginner',
  'friendly',
  'spicy',
  'sweet',
  'sour',
  'savory',
  'soup',
  'stew',
  'fried',
  'grilled',
  'roasted',
  'baked',
  'rice',
  'noodles',
  'na',
  'ng',
  'sa',
  'at',
]);

const pixabayResponseSchema = z.object({
  hits: z
    .array(
      z.object({
        id: z.number(),
        pageURL: z.string().url(),
        tags: z.string().default(''),
        webformatURL: z.string().url().optional(),
        largeImageURL: z.string().url().optional(),
        imageWidth: z.number().optional(),
        imageHeight: z.number().optional(),
        webformatWidth: z.number().optional(),
        webformatHeight: z.number().optional(),
        user: z.string().default('Pixabay Contributor'),
      })
    )
    .default([]),
});

let memoryIndex: CacheIndexFile | null = null;

export function isPixabayConfigured(): boolean {
  const key = (process.env.PIXABAY_API_KEY || '').trim();
  return key.length >= 10 && key !== 'your_pixabay_api_key_here';
}

function getCacheTtlMs(): number {
  const envVal = Number(process.env.IMAGE_CACHE_TTL_MS);
  if (Number.isFinite(envVal) && envVal >= 1_000) {
    return Math.round(envVal);
  }
  return DEFAULT_CACHE_TTL_MS;
}

function ensureCacheDir(): void {
  if (!fs.existsSync(IMAGE_CACHE_DIR)) {
    fs.mkdirSync(IMAGE_CACHE_DIR, { recursive: true });
  }
}

function loadCacheIndex(): CacheIndexFile {
  if (memoryIndex) return memoryIndex;
  ensureCacheDir();
  if (fs.existsSync(CACHE_INDEX_PATH)) {
    try {
      const raw = JSON.parse(fs.readFileSync(CACHE_INDEX_PATH, 'utf8')) as CacheIndexFile;
      if (raw && typeof raw === 'object' && raw.queries && raw.urlToFile) {
        memoryIndex = raw;
        return memoryIndex;
      }
    } catch {
      // Recover cleanly from corrupt index
    }
  }
  memoryIndex = { queries: {}, urlToFile: {} };
  return memoryIndex;
}

function saveCacheIndex(index: CacheIndexFile): void {
  ensureCacheDir();
  const keys = Object.keys(index.queries);
  if (keys.length > MAX_QUERY_CACHE_ENTRIES) {
    const now = Date.now();
    for (const k of keys) {
      if (index.queries[k].expiresAt <= now) {
        delete index.queries[k];
      }
    }
    const remaining = Object.keys(index.queries);
    if (remaining.length > MAX_QUERY_CACHE_ENTRIES) {
      for (const k of remaining.slice(0, remaining.length - MAX_QUERY_CACHE_ENTRIES)) {
        delete index.queries[k];
      }
    }
  }
  fs.writeFileSync(CACHE_INDEX_PATH, JSON.stringify(index, null, 2), 'utf8');
}

function evictOverflowCachedFiles(index: CacheIndexFile): void {
  ensureCacheDir();
  const files = fs
    .readdirSync(IMAGE_CACHE_DIR)
    .filter((f) => SAFE_CACHE_FILENAME_REGEX.test(f))
    .map((f) => {
      const full = path.join(IMAGE_CACHE_DIR, f);
      return { name: f, full, mtimeMs: fs.statSync(full).mtimeMs };
    })
    .sort((a, b) => a.mtimeMs - b.mtimeMs);

  while (files.length > MAX_CACHED_FILES) {
    const oldest = files.shift();
    if (!oldest) break;
    try {
      fs.unlinkSync(oldest.full);
    } catch {}
    for (const [url, fname] of Object.entries(index.urlToFile)) {
      if (fname === oldest.name) {
        delete index.urlToFile[url];
      }
    }
  }
}

function escapeRegExp(str: string): string {
  return str.replace(/[.*+?^${}()|[\]\\]/g, '\\$&');
}

function hasWord(text: string, term: string): boolean {
  const clean = term.trim().toLowerCase();
  if (!clean) return false;
  return new RegExp(`(^|[^a-z0-9])${escapeRegExp(clean)}(?:s|es)?([^a-z0-9]|$)`, 'i').test(text);
}

function stripHtml(raw: string | undefined): string {
  if (!raw) return '';
  return raw
    .replace(/<[^>]*>/g, ' ')
    .replace(/&amp;/g, '&')
    .replace(/&quot;/g, '"')
    .replace(/&#39;/g, "'")
    .replace(/&lt;/g, '<')
    .replace(/&gt;/g, '>')
    .replace(/\s+/g, ' ')
    .trim();
}

function normalizeDishText(dish: string): string {
  return dish.replace(/\s+/g, ' ').trim();
}

function extractProteinGroups(text: string): Set<string> {
  const lower = text.toLowerCase();
  const found = new Set<string>();
  for (const [group, terms] of Object.entries(PROTEIN_GROUPS)) {
    if (terms.some((t) => hasWord(lower, t))) {
      found.add(group);
    }
  }
  return found;
}

function extractDishFamilies(text: string): Set<string> {
  const lower = text.toLowerCase();
  const found = new Set<string>();
  for (const family of DISTINCT_DISH_FAMILIES) {
    if (hasWord(lower, family)) {
      found.add(family);
    }
  }
  return found;
}

function detectImageTypeFromBuffer(
  buf: Buffer
): { ext: 'jpg' | 'png' | 'webp'; mime: string } | null {
  if (buf.length < 12) return null;
  if (buf[0] === 0xff && buf[1] === 0xd8 && buf[2] === 0xff) {
    return { ext: 'jpg', mime: 'image/jpeg' };
  }
  if (buf[0] === 0x89 && buf[1] === 0x50 && buf[2] === 0x4e && buf[3] === 0x47) {
    return { ext: 'png', mime: 'image/png' };
  }
  if (
    buf.subarray(0, 4).toString('ascii') === 'RIFF' &&
    buf.subarray(8, 12).toString('ascii') === 'WEBP'
  ) {
    return { ext: 'webp', mime: 'image/webp' };
  }
  return null;
}

/**
 * Constructs ordered dish-specific search queries from the exact AI-recommended dish
 * and optional ingredient/category context without collapsing to generic words.
 */
export function buildDishImageQueries(params: {
  dishName: string;
  ingredients?: string[];
  category?: string;
}): string[] {
  const dish = normalizeDishText(params.dishName);
  const lower = dish.toLowerCase();
  const queries: string[] = [];
  const pushUnique = (q: string) => {
    const clean = q.replace(/\s+/g, ' ').trim();
    if (clean.length >= 2 && !queries.some((x) => x.toLowerCase() === clean.toLowerCase())) {
      queries.push(clean);
    }
  };

  // Strip common AI dietary prefixes ("Low-Carb", "Easy", "Healthy", "Low-Sodium") for clean alternate query
  const coreDish = dish
    .replace(
      /^(low[- ]carb|low[- ]sodium|easy|classic|homemade|quick|healthy|beginner[- ]friendly|spicy|authentic|traditional|filipino)\s+/i,
      ''
    )
    .trim();

  // Primary exact dish queries with targeted culinary context
  if (lower.includes('sinigang') && (lower.includes('isda') || lower.includes('fish'))) {
    pushUnique('Sinigang na Isda');
    pushUnique('Sinigang na Isda Filipino fish sour soup');
    pushUnique('Sinigang na Bangus');
  } else if (lower.includes('sinigang') && (lower.includes('hipon') || lower.includes('shrimp'))) {
    pushUnique('Sinigang na Hipon');
    pushUnique('Sinigang na Hipon shrimp sour soup');
  } else if (lower.includes('tinola')) {
    pushUnique('Tinolang Manok');
    pushUnique('Chicken Tinola Filipino soup');
    pushUnique('Tinola chicken papaya');
  } else if (lower.includes('tapsilog') || lower.includes('beef tapa')) {
    pushUnique('Tapsilog');
    pushUnique('Beef Tapsilog Filipino');
    pushUnique('Beef Tapa garlic rice egg');
  } else if (lower.includes('inasal')) {
    pushUnique('Chicken Inasal');
    pushUnique('Chicken Inasal Filipino');
  } else if (lower.includes('chicken') && lower.includes('adobo')) {
    pushUnique('Chicken Adobo');
    pushUnique('Adobong Manok');
    pushUnique('Filipino chicken adobo');
  } else if (lower.includes('pork') && lower.includes('adobo')) {
    pushUnique('Pork Adobo');
    pushUnique('Adobong Baboy');
  } else if (lower.includes('sisig')) {
    pushUnique(coreDish || dish);
    pushUnique('Filipino pork sisig');
  } else if (lower.includes('pancit canton')) {
    pushUnique('Pancit Canton');
    pushUnique('Filipino pancit canton noodles');
  } else {
    pushUnique(dish);
    if (coreDish && coreDish.toLowerCase() !== lower) {
      pushUnique(coreDish);
    }
    const keyIngs = (params.ingredients || [])
      .map((i) => i.trim())
      .filter((i) => i.length > 2 && !lower.includes(i.toLowerCase()))
      .slice(0, 2);
    const isFilipino =
      (params.category || '').toLowerCase().includes('filipino') ||
      extractDishFamilies(dish).size > 0;
    const enriched = [isFilipino ? 'Filipino' : '', coreDish || dish, ...keyIngs]
      .filter(Boolean)
      .join(' ');
    pushUnique(enriched);
  }

  return queries.slice(0, 3);
}

/**
 * Evaluates a candidate photograph against the exact target dish.
 * Rejects non-food assets, low-resolution images, and contradictory ingredients/dishes.
 */
export function scoreImageCandidate(
  candidate: RawCandidate,
  target: { dishName: string; ingredients?: string[]; category?: string }
): { score: number; rejectedReason?: string } {
  const allowedMimes = new Set(['image/jpeg', 'image/jpg', 'image/png', 'image/webp']);
  if (!allowedMimes.has(candidate.mimeType.toLowerCase())) {
    return { score: -Infinity, rejectedReason: `unsupported_mime:${candidate.mimeType}` };
  }
  if (candidate.width < 320 || candidate.height < 220) {
    return { score: -Infinity, rejectedReason: 'low_resolution' };
  }
  const aspect = candidate.width / Math.max(1, candidate.height);
  if (aspect < 0.5 || aspect > 2.6) {
    return { score: -Infinity, rejectedReason: 'extreme_aspect_ratio' };
  }

  const cleanTitle = candidate.title
    .replace(/^File:/i, '')
    .replace(/\.[a-z0-9]{2,5}$/i, '')
    .replace(/[_-]+/g, ' ')
    .trim();
  const titleLower = cleanTitle.toLowerCase();
  const tagsLower = candidate.tags.toLowerCase();
  const descLower = candidate.description.toLowerCase();
  const combined = `${titleLower} ${tagsLower} ${descLower}`;

  // Reject clearly non-food images (logos, maps, live animals, signs, storefronts)
  for (const badTerm of NON_FOOD_REJECT_TERMS) {
    if (hasWord(titleLower, badTerm) || hasWord(tagsLower, badTerm)) {
      return { score: -Infinity, rejectedReason: `non_food_term:${badTerm}` };
    }
  }

  const dishClean = normalizeDishText(target.dishName)
    .replace(
      /^(low[- ]carb|low[- ]sodium|easy|classic|homemade|quick|healthy|beginner[- ]friendly|spicy|authentic|traditional|filipino)\s+/i,
      ''
    )
    .trim();
  const dishLower = dishClean.toLowerCase();

  // Extract required proteins and dish families from target vs candidate
  const targetProteins = extractProteinGroups(
    `${target.dishName} ${(target.ingredients || []).slice(0, 4).join(' ')}`
  );
  const dishOnlyProteins = extractProteinGroups(target.dishName);
  const candidateTitleProteins = extractProteinGroups(titleLower);
  const candidateAllProteins = extractProteinGroups(`${titleLower} ${tagsLower}`);

  const targetFamilies = extractDishFamilies(target.dishName);
  const candidateTitleFamilies = extractDishFamilies(titleLower);

  // HARD CONTRADICTION RULE 1: Conflicting protein in candidate title/tags
  // e.g., Sinigang na Isda (fish) MUST reject shrimp/hipon or pork/baboy candidates;
  // Beef Tapsilog (beef) MUST reject chicken/inasal/pork candidates.
  if (dishOnlyProteins.size > 0) {
    for (const candProt of candidateTitleProteins) {
      if (!targetProteins.has(candProt)) {
        return { score: -Infinity, rejectedReason: `conflicting_protein:${candProt}` };
      }
    }
    // Also reject if tags strongly assert a conflicting protein and title lacks target protein
    const titleHasRequiredProtein = Array.from(dishOnlyProteins).some((p) =>
      candidateTitleProteins.has(p)
    );
    if (!titleHasRequiredProtein) {
      for (const candProt of candidateAllProteins) {
        if (!targetProteins.has(candProt)) {
          return { score: -Infinity, rejectedReason: `conflicting_tag_protein:${candProt}` };
        }
      }
    }
  }

  // HARD CONTRADICTION RULE 2: Conflicting iconic dish family in candidate title
  // e.g., Beef Tapsilog must reject Chicken Inasal, Bangsilog, Longsilog, Tocilog;
  // Sinigang na Isda must reject Paksiw-dominant or Adobo candidates.
  if (targetFamilies.size > 0) {
    for (const candFam of candidateTitleFamilies) {
      if (!targetFamilies.has(candFam)) {
        // Allow complementary rice/noodle modifiers if target already includes them, otherwise reject
        return { score: -Infinity, rejectedReason: `conflicting_dish:${candFam}` };
      }
    }
  }

  let score = 0;

  // 1. Exact dish phrase match in title or tags
  const exactInTitle = titleLower.includes(dishLower);
  const exactInTags = tagsLower.includes(dishLower);
  if (exactInTitle) score += 55;
  else if (exactInTags) score += 40;

  // Clean standalone title bonus (starts with the dish name instead of camera/batch numbering)
  if (titleLower.startsWith(dishLower)) {
    score += 18;
  }

  // 2. Distinctive dish family match (sinigang, tinola, tapsilog, inasal, adobo, etc.)
  let matchedFamily = false;
  for (const fam of targetFamilies) {
    if (hasWord(titleLower, fam)) {
      score += 30;
      matchedFamily = true;
    } else if (hasWord(combined, fam)) {
      score += 18;
      matchedFamily = true;
    }
  }
  // Special synonym bridge: "Chicken Adobo" <-> "Adobong Manok", "Beef Tapsilog" <-> "Tapa"
  if (
    dishLower.includes('chicken') &&
    dishLower.includes('adobo') &&
    hasWord(titleLower, 'adobong') &&
    hasWord(titleLower, 'manok')
  ) {
    score += 45;
    matchedFamily = true;
  }
  if (dishLower.includes('tapsilog') && hasWord(titleLower, 'tapsilog')) {
    score += 20;
    matchedFamily = true;
  }
  if (dishLower.includes('tinola') && (hasWord(titleLower, 'tinola') || hasWord(titleLower, 'tinolang'))) {
    score += 25;
    matchedFamily = true;
  }

  // 3. Required main protein match
  let matchedProtein = false;
  if (dishOnlyProteins.size > 0) {
    for (const reqProt of dishOnlyProteins) {
      const terms = PROTEIN_GROUPS[reqProt] || [];
      if (terms.some((t) => hasWord(titleLower, t))) {
        score += 26;
        matchedProtein = true;
      } else if (terms.some((t) => hasWord(combined, t))) {
        score += 14;
        matchedProtein = true;
      }
    }
    // For multi-variant dishes (e.g. Sinigang na Isda vs Sinigang na Hipon, Chicken Adobo vs Pork Adobo),
    // require explicit evidence of the target protein (except Tapsilog where "tapsilog" itself implies beef tapa)
    const selfImpliedProtein =
      (dishLower.includes('tapsilog') && hasWord(titleLower, 'tapsilog')) ||
      (dishLower.includes('inasal') && hasWord(titleLower, 'inasal')) ||
      (dishLower.includes('tinolang manok') && hasWord(titleLower, 'tinolang manok'));
    if (!matchedProtein && !selfImpliedProtein) {
      return { score: -Infinity, rejectedReason: 'missing_required_protein' };
    }
  }

  // 4. Individual meaningful dish-word overlap
  const significantTokens = dishLower
    .split(/[^a-z0-9]+/)
    .filter((tok) => tok.length >= 3 && !GENERIC_WORDS.has(tok));
  let matchedTokens = 0;
  for (const tok of significantTokens) {
    if (hasWord(titleLower, tok)) {
      score += 12;
      matchedTokens++;
    } else if (hasWord(combined, tok)) {
      score += 6;
      matchedTokens++;
    }
  }

  // Must match at least one distinctive dish family OR significant dish token
  if (!exactInTitle && !matchedFamily && matchedTokens === 0) {
    return { score: -Infinity, rejectedReason: 'no_dish_keyword_match' };
  }

  // 5. Supporting ingredient & culinary context clues
  const culinaryTerms = ['filipino', 'philippine', 'food', 'dish', 'meal', 'bowl', 'plate', 'cooked', 'cuisine'];
  let contextBonus = 0;
  for (const term of culinaryTerms) {
    if (hasWord(combined, term)) contextBonus += 3;
  }
  for (const ing of (target.ingredients || []).slice(0, 6)) {
    const firstWord = ing.trim().toLowerCase().split(/\s+/)[0];
    if (firstWord && firstWord.length >= 4 && !GENERIC_WORDS.has(firstWord) && hasWord(combined, firstWord)) {
      contextBonus += 4;
    }
  }
  score += Math.min(18, contextBonus);

  // 6. Resolution & orientation quality bonus
  if (candidate.width >= 800 && candidate.height >= 500) score += 8;
  else if (candidate.width >= 500 && candidate.height >= 350) score += 4;
  if (aspect >= 0.85 && aspect <= 1.9) score += 5;

  // 7. Penalize unrequested major flavor/format twists (e.g. Coconut Milk Adobo when classic Chicken Adobo was requested)
  const UNREQUESTED_VARIANT_TERMS = [
    'coconut',
    'gata',
    'pineapple',
    'puti',
    'curry',
    'flakes',
    'taco',
    'tacos',
    'sandwich',
    'burger',
    'wrap',
    'pizza',
    'pasta',
    'salad',
    'empanada',
    'siopao',
    'dumpling',
    'sushi',
    'cake',
    'pie',
  ];
  for (const variantTerm of UNREQUESTED_VARIANT_TERMS) {
    if (hasWord(titleLower, variantTerm) && !hasWord(dishLower, variantTerm)) {
      score -= 35;
    }
  }

  // 8. Mild penalty for bulk/numbered documentary camera dumps (e.g. "fvf...", "2909...")
  if (/^\d{3,}/.test(cleanTitle) || /^fvf/i.test(cleanTitle)) {
    score -= 10;
  }
  if (/\b(and|at)\b/i.test(titleLower) && !/\b(and|at)\b/i.test(dishLower)) {
    score -= 6;
  }

  return { score };
}

async function fetchWithTimeout(
  url: string,
  options: RequestInit,
  timeoutMs: number
): Promise<globalThis.Response> {
  const controller = new AbortController();
  const timer = setTimeout(() => controller.abort(), timeoutMs);
  try {
    return await fetch(url, { ...options, signal: controller.signal });
  } catch (err) {
    if (err instanceof Error && err.name === 'AbortError') {
      throw new ServiceError(504, 'TIMEOUT', 'Image search timed out. Please try again.');
    }
    throw new ServiceError(502, 'IMAGE_UPSTREAM_ERROR', 'Unable to reach online image provider.');
  } finally {
    clearTimeout(timer);
  }
}

async function searchPixabay(query: string): Promise<RawCandidate[]> {
  const apiKey = (process.env.PIXABAY_API_KEY || '').trim();
  if (!apiKey) return [];

  const params = new URLSearchParams({
    key: apiKey,
    q: query.slice(0, 100),
    image_type: 'photo',
    category: 'food',
    safesearch: 'true',
    per_page: '20',
    editors_choice: 'false',
  });

  const res = await fetchWithTimeout(
    `https://pixabay.com/api/?${params.toString()}`,
    { headers: { Accept: 'application/json' } },
    REQUEST_TIMEOUT_MS
  );

  if (res.status === 429) {
    throw new ServiceError(
      429,
      'RATE_LIMITED',
      'Pixabay image search rate limit reached. Please try again shortly.'
    );
  }
  if (!res.ok) {
    throw new ServiceError(
      502,
      'IMAGE_UPSTREAM_ERROR',
      `Pixabay image search failed with status ${res.status}.`
    );
  }

  const raw = await res.json();
  const parsed = pixabayResponseSchema.safeParse(raw);
  if (!parsed.success) {
    throw new ServiceError(502, 'INVALID_RESPONSE', 'Pixabay returned an unexpected response.');
  }

  return parsed.data.hits
    .filter((h) => Boolean(h.largeImageURL || h.webformatURL))
    .map((h) => {
      const downloadUrl = h.webformatURL || h.largeImageURL!;
      const extMatch = downloadUrl.match(/\.(png|webp)(?:\?|$)/i);
      const mimeType =
        extMatch?.[1]?.toLowerCase() === 'png'
          ? 'image/png'
          : extMatch?.[1]?.toLowerCase() === 'webp'
          ? 'image/webp'
          : 'image/jpeg';
      return {
        provider: 'Pixabay' as const,
        title: h.tags,
        tags: h.tags,
        description: '',
        downloadUrl,
        sourceUrl: h.pageURL,
        photographer: h.user || 'Pixabay Contributor',
        license: 'Pixabay Content License',
        licenseUrl: 'https://pixabay.com/service/license-summary/',
        width: h.webformatWidth || h.imageWidth || 640,
        height: h.webformatHeight || h.imageHeight || 480,
        mimeType,
      };
    });
}

async function searchWikimediaCommons(query: string): Promise<RawCandidate[]> {
  const params = new URLSearchParams({
    action: 'query',
    generator: 'search',
    gsrnamespace: '6',
    gsrlimit: '15',
    gsrsearch: query,
    prop: 'imageinfo',
    iiprop: 'url|size|mime|extmetadata',
    iiurlwidth: '960',
    format: 'json',
  });

  const res = await fetchWithTimeout(
    `https://commons.wikimedia.org/w/api.php?${params.toString()}`,
    {
      headers: {
        Accept: 'application/json',
        'User-Agent': WIKIMEDIA_USER_AGENT,
      },
    },
    REQUEST_TIMEOUT_MS
  );

  if (res.status === 429) {
    throw new ServiceError(
      429,
      'RATE_LIMITED',
      'Wikimedia Commons rate limit reached. Please try again shortly.'
    );
  }
  if (!res.ok) {
    throw new ServiceError(
      502,
      'IMAGE_UPSTREAM_ERROR',
      `Wikimedia Commons search failed with status ${res.status}.`
    );
  }

  const raw = (await res.json()) as {
    query?: {
      pages?: Record<
        string,
        {
          title?: string;
          imageinfo?: {
            url?: string;
            thumburl?: string;
            descriptionurl?: string;
            width?: number;
            height?: number;
            thumbwidth?: number;
            thumbheight?: number;
            mime?: string;
            extmetadata?: {
              Artist?: { value?: string };
              LicenseShortName?: { value?: string };
              LicenseUrl?: { value?: string };
              ImageDescription?: { value?: string };
              Categories?: { value?: string };
            };
          }[];
        }
      >;
    };
  };

  const pages = Object.values(raw?.query?.pages || {});
  const results: RawCandidate[] = [];

  for (const page of pages) {
    const info = page.imageinfo?.[0];
    if (!info) continue;
    const downloadUrl = info.thumburl || info.url;
    const sourceUrl = info.descriptionurl;
    if (!downloadUrl || !sourceUrl) continue;

    const meta = info.extmetadata || {};
    const photographer = stripHtml(meta.Artist?.value) || 'Wikimedia Commons Contributor';
    const license = stripHtml(meta.LicenseShortName?.value) || undefined;
    const licenseUrl =
      meta.LicenseUrl?.value && /^https?:\/\//i.test(meta.LicenseUrl.value)
        ? meta.LicenseUrl.value
        : undefined;
    const description = stripHtml(meta.ImageDescription?.value);
    const categories = stripHtml(meta.Categories?.value).replace(/\|/g, ', ');

    results.push({
      provider: 'Wikimedia Commons',
      title: page.title || '',
      tags: categories,
      description,
      downloadUrl,
      sourceUrl,
      photographer: photographer.slice(0, 120),
      license,
      licenseUrl,
      width: info.thumbwidth || info.width || 0,
      height: info.thumbheight || info.height || 0,
      mimeType: info.mime || 'image/jpeg',
    });
  }

  return results;
}

function buildAttributionText(candidate: {
  provider: ImageProviderName;
  photographer: string;
  license?: string;
}): string {
  if (candidate.provider === 'Pixabay') {
    return `Photo by ${candidate.photographer} on Pixabay`;
  }
  const licensePart = candidate.license ? ` (${candidate.license})` : '';
  return `Photo by ${candidate.photographer}${licensePart} via Wikimedia Commons`;
}

async function downloadAndCacheImage(
  candidate: RawCandidate,
  index: CacheIndexFile
): Promise<{ filename: string; width: number; height: number } | null> {
  ensureCacheDir();

  // Reuse already downloaded file for the same URL (never re-download duplicate images)
  const existingFilename = index.urlToFile[candidate.downloadUrl];
  if (existingFilename && SAFE_CACHE_FILENAME_REGEX.test(existingFilename)) {
    const existingPath = path.join(IMAGE_CACHE_DIR, existingFilename);
    if (fs.existsSync(existingPath)) {
      return { filename: existingFilename, width: candidate.width, height: candidate.height };
    }
  }

  const headers: Record<string, string> = { Accept: 'image/jpeg,image/png,image/webp' };
  if (candidate.provider === 'Wikimedia Commons') {
    headers['User-Agent'] = WIKIMEDIA_USER_AGENT;
  }

  let res: globalThis.Response;
  try {
    res = await fetchWithTimeout(candidate.downloadUrl, { headers }, DOWNLOAD_TIMEOUT_MS);
  } catch {
    return null;
  }
  if (!res.ok) return null;

  const contentType = (res.headers.get('content-type') || '').toLowerCase();
  if (
    contentType &&
    !contentType.includes('image/jpeg') &&
    !contentType.includes('image/jpg') &&
    !contentType.includes('image/png') &&
    !contentType.includes('image/webp')
  ) {
    return null;
  }

  const contentLengthHeader = Number(res.headers.get('content-length') || 0);
  if (contentLengthHeader > MAX_DOWNLOAD_BYTES) {
    return null;
  }

  const arrayBuf = await res.arrayBuffer();
  const buf = Buffer.from(arrayBuf);
  if (buf.length < MIN_DOWNLOAD_BYTES || buf.length > MAX_DOWNLOAD_BYTES) {
    return null;
  }

  const detected = detectImageTypeFromBuffer(buf);
  if (!detected) {
    return null;
  }

  const hash = crypto.createHash('sha256').update(candidate.downloadUrl).digest('hex').slice(0, 16);
  const filename = `img-${hash}.${detected.ext}`;
  const fullPath = path.join(IMAGE_CACHE_DIR, filename);

  fs.writeFileSync(fullPath, buf);
  index.urlToFile[candidate.downloadUrl] = filename;
  evictOverflowCachedFiles(index);

  return { filename, width: candidate.width, height: candidate.height };
}

export function resolveCachedImageFile(
  filename: string
): { filePath: string; mimeType: string } | null {
  if (!SAFE_CACHE_FILENAME_REGEX.test(filename)) {
    return null;
  }
  const fullPath = path.join(IMAGE_CACHE_DIR, filename);
  if (!fs.existsSync(fullPath)) {
    return null;
  }
  const ext = path.extname(filename).toLowerCase();
  const mimeType =
    ext === '.png' ? 'image/png' : ext === '.webp' ? 'image/webp' : 'image/jpeg';
  return { filePath: fullPath, mimeType };
}

export async function searchRecipeImage(
  params: {
    dishName: string;
    ingredients?: string[];
    category?: string;
    language?: string;
  },
  publicBaseUrl: string
): Promise<RecipeImageSearchPayload> {
  const dishName = normalizeDishText(params.dishName);
  const pixabayReady = isPixabayConfigured();
  const providerTag = pixabayReady ? 'pixabay' : 'wikimedia';
  const cacheKey = `${providerTag}::${dishName.toLowerCase()}::${(params.category || '').toLowerCase()}`;
  const index = loadCacheIndex();
  const now = Date.now();

  // 1. Check 24-hour cache first
  const cachedEntry = index.queries[cacheKey];
  if (cachedEntry && cachedEntry.expiresAt > now) {
    if (!cachedEntry.image) {
      return {
        success: true,
        cached: true,
        providerConfigured: { pixabay: pixabayReady, wikimedia: true },
        image: null,
      };
    }
    const cachedFile = resolveCachedImageFile(cachedEntry.image.cachedFilename);
    if (cachedFile) {
      const { cachedFilename, ...rest } = cachedEntry.image;
      return {
        success: true,
        cached: true,
        providerConfigured: { pixabay: pixabayReady, wikimedia: true },
        image: {
          ...rest,
          imageUrl: `${publicBaseUrl}/api/images/cache/${cachedFilename}`,
        },
      };
    }
  }

  // 2. Build ordered exact-dish queries & search configured provider
  const queries = buildDishImageQueries(params);
  const scoredByUrl = new Map<string, { candidate: RawCandidate; score: number }>();
  let bestScore = -Infinity;

  const runProviderQueries = async (provider: ImageProviderName) => {
    for (const q of queries) {
      const candidates =
        provider === 'Pixabay' ? await searchPixabay(q) : await searchWikimediaCommons(q);
      for (const candidate of candidates) {
        const { score } = scoreImageCandidate(candidate, params);
        if (score >= MIN_RELEVANCE_SCORE) {
          const prev = scoredByUrl.get(candidate.downloadUrl);
          if (!prev || score > prev.score) {
            scoredByUrl.set(candidate.downloadUrl, { candidate, score });
          }
          if (score > bestScore) {
            bestScore = score;
          }
        }
      }
      // Stop querying once a very high-confidence exact match is found (conserves API quota)
      if (bestScore >= 125) break;
    }
  };

  if (pixabayReady) {
    await runProviderQueries('Pixabay');
    // If Pixabay returned no sufficiently relevant photo for a specialized regional Filipino dish,
    // allow Wikimedia Commons fallback so dishes like Sinigang na Isda still get genuine photos.
    if (scoredByUrl.size === 0) {
      await runProviderQueries('Wikimedia Commons');
    }
  } else {
    await runProviderQueries('Wikimedia Commons');
  }

  const expiresAt = now + getCacheTtlMs();
  const rankedCandidates = Array.from(scoredByUrl.values()).sort((a, b) => b.score - a.score);

  if (rankedCandidates.length === 0) {
    index.queries[cacheKey] = { expiresAt, image: null };
    saveCacheIndex(index);
    return {
      success: true,
      cached: false,
      providerConfigured: { pixabay: pixabayReady, wikimedia: true },
      image: null,
    };
  }

  // Try top ranked candidates in descending relevance order in case an upstream file fails validation/download
  let chosen: RawCandidate | null = null;
  let stored: { filename: string; width: number; height: number } | null = null;
  for (const entry of rankedCandidates.slice(0, 5)) {
    const attempt = await downloadAndCacheImage(entry.candidate, index);
    if (attempt) {
      chosen = entry.candidate;
      stored = attempt;
      break;
    }
  }

  if (!chosen || !stored) {
    return {
      success: true,
      cached: false,
      providerConfigured: { pixabay: pixabayReady, wikimedia: true },
      image: null,
    };
  }

  const attribution = buildAttributionText(chosen);
  const metadataRecord = {
    dishName,
    provider: chosen.provider,
    photographer: chosen.photographer,
    ...(chosen.license ? { license: chosen.license } : {}),
    ...(chosen.licenseUrl ? { licenseUrl: chosen.licenseUrl } : {}),
    sourceUrl: chosen.sourceUrl,
    attribution,
    width: stored.width,
    height: stored.height,
    cachedFilename: stored.filename,
  };

  index.queries[cacheKey] = { expiresAt, image: metadataRecord };
  saveCacheIndex(index);

  const { cachedFilename, ...publicMeta } = metadataRecord;
  return {
    success: true,
    cached: false,
    providerConfigured: { pixabay: pixabayReady, wikimedia: true },
    image: {
      ...publicMeta,
      imageUrl: `${publicBaseUrl}/api/images/cache/${cachedFilename}`,
    },
  };
}

/**
 * Helper exported strictly for unit/integration testing of cache expiry.
 */
export function clearMemoryImageCache(): void {
  memoryIndex = null;
}
