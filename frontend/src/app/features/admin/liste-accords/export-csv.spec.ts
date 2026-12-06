import { describe, expect, it } from 'vitest';
import { celluleCsv } from './export-csv';

describe('Export CSV', () => {
  it('laisse les valeurs simples telles quelles', () => {
    expect(celluleCsv('Mobilité Master')).toBe('Mobilité Master');
  });

  it('protège les points-virgules et les guillemets', () => {
    expect(celluleCsv('Recherche; formation')).toBe('"Recherche; formation"');
    expect(celluleCsv('Projet "IA"')).toBe('"Projet ""IA"""');
  });
});
