import crypto from 'crypto';
import fs from 'fs';
import path from 'path';
import { z } from 'zod';

export const AI_REPORT_CONTENT_TYPES = ['chat_message', 'generated_recipe'] as const;

export const AI_REPORT_CATEGORIES = [
  'unsafe_cooking',
  'harmful_inappropriate',
  'allergy_dietary_safety',
  'misleading_info',
  'other',
] as const;

export const aiContentReportSchema = z.object({
  contentType: z.enum(AI_REPORT_CONTENT_TYPES),
  category: z.enum(AI_REPORT_CATEGORIES),
  contentId: z.string().trim().max(120).optional(),
  dishName: z.string().trim().max(120).optional(),
  excerpt: z
    .string()
    .trim()
    .min(1, 'A brief content excerpt is required to review this report.')
    .max(500, 'Excerpt must be 500 characters or fewer.'),
  userNote: z.string().trim().max(500, 'Optional note must be 500 characters or fewer.').optional(),
  language: z.enum(['en', 'tl', 'ceb']).default('en'),
  appVersion: z.string().trim().max(32).optional(),
});

export type AiContentReportInput = z.infer<typeof aiContentReportSchema>;

export interface StoredAiContentReport {
  reportId: string;
  receivedAt: string;
  contentType: (typeof AI_REPORT_CONTENT_TYPES)[number];
  category: (typeof AI_REPORT_CATEGORIES)[number];
  contentId: string | null;
  dishName: string | null;
  excerpt: string;
  userNote: string | null;
  language: 'en' | 'tl' | 'ceb';
  appVersion: string | null;
}

export interface AiContentReportReceipt {
  ok: true;
  reportId: string;
  receivedAt: string;
  message: string;
}

export function resolveReportStoragePath(): string {
  const configured = (process.env.REPORTS_STORAGE_PATH || '').trim();
  if (configured) {
    return path.resolve(configured);
  }
  return path.resolve(__dirname, '../../.data/ai-content-reports.jsonl');
}

function sanitizeControlChars(text: string): string {
  return text.replace(/[\u0000-\u0008\u000B\u000C\u000E-\u001F\u007F]/g, ' ').trim();
}

/**
 * Durably stores a privacy-minimized AI content safety report in append-only JSONL format.
 * Stores NO IP addresses, device identifiers, user nicknames, or API credentials.
 */
export async function saveAiContentReport(
  input: AiContentReportInput
): Promise<AiContentReportReceipt> {
  const reportId = `rpt_${Date.now().toString(36)}_${crypto.randomBytes(4).toString('hex')}`;
  const receivedAt = new Date().toISOString();

  const record: StoredAiContentReport = {
    reportId,
    receivedAt,
    contentType: input.contentType,
    category: input.category,
    contentId: input.contentId ? sanitizeControlChars(input.contentId).slice(0, 120) : null,
    dishName: input.dishName ? sanitizeControlChars(input.dishName).slice(0, 120) : null,
    excerpt: sanitizeControlChars(input.excerpt).slice(0, 500),
    userNote: input.userNote ? sanitizeControlChars(input.userNote).slice(0, 500) : null,
    language: input.language,
    appVersion: input.appVersion ? sanitizeControlChars(input.appVersion).slice(0, 32) : null,
  };

  const filePath = resolveReportStoragePath();
  await fs.promises.mkdir(path.dirname(filePath), { recursive: true });
  await fs.promises.appendFile(filePath, `${JSON.stringify(record)}\n`, { encoding: 'utf8' });

  console.log(
    `[Recipic AI Report] stored reportId=${reportId} type=${record.contentType} category=${record.category}`
  );

  return {
    ok: true,
    reportId,
    receivedAt,
    message: 'Thank you. Your AI safety report has been recorded for review.',
  };
}
