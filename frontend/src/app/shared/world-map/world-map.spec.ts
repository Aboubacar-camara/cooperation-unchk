import { TestBed } from '@angular/core/testing';
import { VilleCarte, WorldMapComponent, positionEnPourcentage } from './world-map';

describe('WorldMapComponent', () => {
  it('place Dakar à la position de la maquette (45,16 % ; 48,02 %)', () => {
    const p = positionEnPourcentage(14.69, -17.44);
    expect(p.x).toBeCloseTo(45.16, 1);
    expect(p.y).toBeCloseTo(48.02, 1);
  });

  it('trace une ligne vers chaque ville sauf Dakar (point de départ)', async () => {
    const villes: VilleCarte[] = [
      {
        cle: 'Dakar|Sénégal',
        ville: 'Dakar',
        pays: 'Sénégal',
        region: 'SENEGAL',
        latitude: 14.6928,
        longitude: -17.4467,
      },
      {
        cle: 'Bamako|Mali',
        ville: 'Bamako',
        pays: 'Mali',
        region: 'AFRIQUE',
        latitude: 12.6392,
        longitude: -8.0029,
      },
      {
        cle: 'Lyon|France',
        ville: 'Lyon',
        pays: 'France',
        region: 'EUROPE',
        latitude: 45.764,
        longitude: 4.8357,
      },
    ];
    await TestBed.configureTestingModule({ imports: [WorldMapComponent] }).compileComponents();
    const fixture = TestBed.createComponent(WorldMapComponent);
    fixture.componentRef.setInput('villes', villes);
    await fixture.whenStable();

    const element = fixture.nativeElement as HTMLElement;
    expect(element.querySelectorAll('path.arc').length).toBe(2);
    expect(element.querySelectorAll('button.ville').length).toBe(3);
  });
});
