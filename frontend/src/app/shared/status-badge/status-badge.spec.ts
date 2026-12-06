import { TestBed } from '@angular/core/testing';
import { StatusBadgeComponent } from './status-badge';

describe('StatusBadgeComponent', () => {
  it('affiche « Échéance proche » avec la couleur orange', async () => {
    await TestBed.configureTestingModule({ imports: [StatusBadgeComponent] }).compileComponents();
    const fixture = TestBed.createComponent(StatusBadgeComponent);
    fixture.componentRef.setInput('statut', 'ECHEANCE_PROCHE');
    await fixture.whenStable();

    const pastille = (fixture.nativeElement as HTMLElement).querySelector('span')!;
    expect(pastille.textContent).toBe('Échéance proche');
    expect(pastille.classList).toContain('echeance_proche');
  });
});
