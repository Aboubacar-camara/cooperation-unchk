import { registerLocaleData } from '@angular/common';
import localeFr from '@angular/common/locales/fr';
import { LOCALE_ID } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { AccordPublic } from '../../../core/models/site-public';
import { SectionAccordsComponent } from './section-accords';

registerLocaleData(localeFr);

function accord(
  id: number,
  intitule: string,
  pays: string,
  type: AccordPublic['type'],
): AccordPublic {
  return {
    id,
    reference: `AC-${id}`,
    intitule,
    type,
    domaine: 'FORMATION',
    objet: null,
    dateSignature: '2026-01-15',
    dateFin: null,
    statut: 'ACTIF',
    partenaireId: id,
    partenaireNom: `Partenaire ${id}`,
    partenairePays: pays,
    partenaireVille: null,
    partenaireRegion: 'AFRIQUE',
  };
}

describe('SectionAccordsComponent', () => {
  const accords = [
    accord(1, 'Mobilité étudiante', 'Sénégal', 'ACCORD_CADRE'),
    accord(2, 'Recherche commune', 'Mali', 'MEMORANDUM'),
    accord(3, 'Stages', 'Sénégal', 'MEMORANDUM'),
    accord(4, 'Formation des tuteurs', 'Canada', 'ACCORD_CADRE'),
  ];

  async function afficher(recherche: unknown) {
    await TestBed.configureTestingModule({
      imports: [SectionAccordsComponent],
      providers: [{ provide: LOCALE_ID, useValue: 'fr-FR' }],
    }).compileComponents();
    const fixture = TestBed.createComponent(SectionAccordsComponent);
    fixture.componentRef.setInput('accords', accords);
    fixture.componentRef.setInput('recherche', recherche);
    await fixture.whenStable();
    return (fixture.nativeElement as HTMLElement).querySelectorAll('article').length;
  }

  it('affiche les 3 accords les plus récents sans recherche', async () => {
    expect(await afficher(null)).toBe(3);
  });

  it('trouve « Sénégal » même tapé sans accent, et filtre par type', async () => {
    expect(await afficher({ texte: 'senegal', type: 'MEMORANDUM' })).toBe(1);
  });
});
