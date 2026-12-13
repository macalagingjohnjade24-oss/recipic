import { Ingredient, LanguageCode } from '@/types';
import { Translations } from '@/i18n/translations';

export function formatQuantity(quantity: number): string {
  if (!Number.isFinite(quantity) || quantity <= 0) return '';
  const whole = Math.floor(quantity);
  const frac = quantity - whole;
  const fractions: [number, string][] = [
    [0.125, '⅛'],
    [0.25, '¼'],
    [0.333, '⅓'],
    [0.5, '½'],
    [0.667, '⅔'],
    [0.75, '¾'],
  ];
  for (const [val, sym] of fractions) {
    if (Math.abs(frac - val) < 0.04) {
      return whole > 0 ? `${whole} ${sym}` : sym;
    }
  }
  if (Math.abs(frac) < 0.04) return String(whole);
  if (Math.abs(1 - frac) < 0.04) return String(whole + 1);
  return Number(quantity.toFixed(1)).toString();
}

export function formatIngredientLine(ingredient: Ingredient, ratio = 1): string {
  const scaled = ingredient.quantity * ratio;
  const qty = formatQuantity(scaled);
  const unit = ingredient.unit ? ` ${ingredient.unit}` : '';
  return `${qty}${unit} ${ingredient.name}`.trim();
}

export function formatIngredientAmount(ingredient: Ingredient, ratio = 1): string {
  const scaled = ingredient.quantity * ratio;
  const qty = formatQuantity(scaled);
  return `${qty} ${ingredient.unit}`.trim();
}

export function scaleCost(baseCostPHP: number, baseServings: number, targetServings: number): number {
  if (baseServings <= 0) return Math.round(baseCostPHP);
  return Math.max(1, Math.round((baseCostPHP / baseServings) * targetServings));
}

export function formatPHP(amount: number): string {
  return `₱${Math.round(amount).toLocaleString('en-PH')}`;
}

export function formatRelativeDate(isoDate: string): string {
  const date = new Date(isoDate);
  if (Number.isNaN(date.getTime())) return 'Recently';
  const now = new Date();
  const diffMs = now.getTime() - date.getTime();
  const diffDays = Math.floor(diffMs / (1000 * 60 * 60 * 24));
  if (diffDays <= 0 && now.getDate() === date.getDate()) return 'Today';
  if (diffDays === 1) return 'Yesterday';
  if (diffDays < 7) return `${diffDays} days ago`;
  return date.toLocaleDateString('en-PH', { month: 'short', day: 'numeric' });
}

export function getGreeting(language: LanguageCode, nickname: string): string {
  const hour = new Date().getHours();
  const t = Translations[language].home;
  const prefix =
    hour < 12 ? t.greetingMorning : hour < 18 ? t.greetingAfternoon : t.greetingEvening;
  const cleanName = nickname.trim() || 'Chef';
  return `${prefix}, ${cleanName}!`;
}

export function formatTimerSeconds(totalSeconds: number): string {
  const safe = Math.max(0, Math.floor(totalSeconds));
  const mins = Math.floor(safe / 60);
  const secs = safe % 60;
  return `${String(mins).padStart(2, '0')}:${String(secs).padStart(2, '0')}`;
}

export function slugifyId(name: string): string {
  return (
    name
      .toLowerCase()
      .replace(/[^a-z0-9]+/g, '-')
      .replace(/^-|-$/g, '') || `recipe-${Date.now()}`
  );
}
