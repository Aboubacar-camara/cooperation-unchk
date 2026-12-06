import { initiales } from './section-partenaires';

describe('initiales', () => {
  it('prend la première lettre des deux premiers mots de plus de 3 lettres', () => {
    expect(initiales('Université Lumière Atlantique')).toBe('UL');
    expect(initiales('Université des Grands Lacs')).toBe('UG');
    expect(initiales('Teranga Tech')).toBe('TT');
  });
});
