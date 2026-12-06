import { FormArray, FormControl, FormGroup } from '@angular/forms';
import { describe, expect, it } from 'vitest';
import {
  auMoinsUnPresident,
  avenantAvecParent,
  dateFinApresSignature,
  dateRealisationSiRealisee,
  partenaireRenseigne,
  verifierScan,
} from './regles-formulaire';

describe('Règles du formulaire d’accord', () => {
  it('refuse une date de fin antérieure ou égale à la signature', () => {
    const dates = (signature: string, fin: string) =>
      dateFinApresSignature(
        new FormGroup({ dateSignature: new FormControl(signature), dateFin: new FormControl(fin) }),
      );
    expect(dates('2025-01-10', '2025-01-10')).toEqual({ dateFinAvantSignature: true });
    expect(dates('2025-01-10', '2024-12-31')).toEqual({ dateFinAvantSignature: true });
    expect(dates('2025-01-10', '2028-01-10')).toBeNull();
    expect(dates('2025-01-10', '')).toBeNull();
  });

  it('exige un accord parent pour un avenant', () => {
    const groupe = (type: string, parent: number | null) =>
      avenantAvecParent(
        new FormGroup({ type: new FormControl(type), accordParentId: new FormControl(parent) }),
      );
    expect(groupe('AVENANT', null)).toEqual({ avenantSansParent: true });
    expect(groupe('AVENANT', 3)).toBeNull();
    expect(groupe('ACCORD_CADRE', null)).toBeNull();
  });

  it('exige un partenaire existant ou un nouveau partenaire avec son pays', () => {
    const groupe = (id: number | null, nom: string, pays: string) =>
      partenaireRenseigne(
        new FormGroup({
          partenaireId: new FormControl(id),
          nom: new FormControl(nom),
          pays: new FormControl(pays),
        }),
      );
    expect(groupe(null, '', '')).toEqual({ partenaireAbsent: true });
    expect(groupe(null, 'Université X', '')).toEqual({ paysAbsent: true });
    expect(groupe(null, 'Université X', 'France')).toBeNull();
    expect(groupe(4, '', '')).toBeNull();
  });

  it('exige un président dès qu’un membre est saisi', () => {
    const membre = (nomComplet: string, role: string) =>
      new FormGroup({ nomComplet: new FormControl(nomComplet), role: new FormControl(role) });
    expect(auMoinsUnPresident(new FormArray([membre('', 'MEMBRE')]))).toBeNull();
    expect(auMoinsUnPresident(new FormArray([membre('Awa Diop', 'MEMBRE')]))).toEqual({
      sansPresident: true,
    });
    expect(auMoinsUnPresident(new FormArray([membre('Awa Diop', 'PRESIDENT')]))).toBeNull();
  });

  it('vérifie le format et la taille de la version scannée', () => {
    expect(verifierScan(new File(['x'], 'a.pdf', { type: 'application/pdf' }))).toBeNull();
    expect(verifierScan(new File(['x'], 'a.txt', { type: 'text/plain' }))).toContain(
      'PDF, JPG ou PNG',
    );
    const gros = new File([new Uint8Array(10 * 1024 * 1024 + 1)], 'gros.pdf', {
      type: 'application/pdf',
    });
    expect(verifierScan(gros)).toContain('10 Mo');
  });

  it('exige la date de réalisation d’une activité réalisée', () => {
    const groupe = (statut: string, date: string) =>
      dateRealisationSiRealisee(
        new FormGroup({ statut: new FormControl(statut), dateRealisation: new FormControl(date) }),
      );
    expect(groupe('REALISEE', '')).toEqual({ dateRealisationManquante: true });
    expect(groupe('REALISEE', '2026-11-20')).toBeNull();
    expect(groupe('PROGRAMMEE', '')).toBeNull();
  });
});
