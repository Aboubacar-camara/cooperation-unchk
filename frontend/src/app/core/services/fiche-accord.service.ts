import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, map } from 'rxjs';
import { FicheAccord, FormulaireAccord } from '../models/fiche-accord';

/** Fiche d'un accord, formulaire complet et téléchargement des documents joints (espace gestionnaire). */
@Injectable({ providedIn: 'root' })
export class FicheAccordService {
  private readonly http = inject(HttpClient);

  fiche(id: number): Observable<FicheAccord> {
    return this.http.get<FicheAccord>(`/api/accords/${id}/fiche`);
  }

  prochaineReference(): Observable<string> {
    return this.http
      .get<{ reference: string }>('/api/accords/prochaine-reference')
      .pipe(map((r) => r.reference));
  }

  /** Crée l'accord et renvoie son identifiant. */
  creer(formulaire: FormulaireAccord): Observable<number> {
    return this.http
      .post<{ id: number }>('/api/accords/formulaire', formulaire)
      .pipe(map((r) => r.id));
  }

  modifier(id: number, formulaire: FormulaireAccord): Observable<number> {
    return this.http
      .put<{ id: number }>(`/api/accords/${id}/formulaire`, formulaire)
      .pipe(map((r) => r.id));
  }

  /**
   * Contenu d'un document joint. On passe par HttpClient (et non un simple lien)
   * pour que l'intercepteur ajoute le jeton JWT à la requête.
   */
  document(id: number): Observable<Blob> {
    return this.http.get(`/api/document-accords/${id}/fichier`, { responseType: 'blob' });
  }
}
