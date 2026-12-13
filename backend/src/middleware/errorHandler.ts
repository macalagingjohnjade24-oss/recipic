import { Request, Response, NextFunction } from 'express';
import { ServiceError } from '../services/geminiService';

export function errorHandler(
  err: unknown,
  _req: Request,
  res: Response,
  _next: NextFunction
): void {
  if (err instanceof ServiceError) {
    res.status(err.status).json({
      code: err.code,
      error: err.message,
    });
    return;
  }

  if (err instanceof SyntaxError && 'status' in err) {
    res.status(400).json({
      code: 'VALIDATION_ERROR',
      error: 'Invalid JSON request body.',
    });
    return;
  }

  // Safe error logging (never dumps secrets or raw image payloads)
  const message = err instanceof Error ? err.message : 'Unexpected backend error.';
  console.error('[Recipic Backend Error]:', message);

  res.status(500).json({
    code: 'SERVER_ERROR',
    error: 'The AI service encountered an error. Please try again in a moment.',
  });
}
