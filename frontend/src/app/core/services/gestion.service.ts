import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { DemandePartenariat, UtilisateurAdmin } from '../models/entites';

/** Demandes de partenariat reçues depuis le site public (rôles GESTIONNAIRE et ADMIN). */
@Injectable({ providedIn: 'root' })
export class DemandePartenariatService {
  private readonly http = inject(HttpClient);

  /** Toutes les demandes, les plus récentes d'abord. */
  lister(): Observable<DemandePartenariat[]> {
    return this.http.get<DemandePartenariat[]>('/api/demandes-partenariat');
  }

  /** Marque une demande comme traitée (ou la remet « à traiter »). */
  marquerTraitee(id: number, traitee: boolean): Observable<DemandePartenariat> {
    const params = new HttpParams().set('traitee', traitee);
    return this.http.patch<DemandePartenariat>(`/api/demandes-partenariat/${id}`, null, { params });
  }
}

/** Gestion des comptes utilisateurs, API d'administration générée par JHipster (rôle ADMIN). */
@Injectable({ providedIn: 'root' })
export class UtilisateurService {
  private readonly http = inject(HttpClient);

  /** Tous les comptes, triés par identifiant. */
  lister(): Observable<UtilisateurAdmin[]> {
    const params = new HttpParams().set('size', 200).set('sort', 'login,asc');
    return this.http.get<UtilisateurAdmin[]>('/api/admin/users', { params });
  }

  /** Enregistre un compte modifié (activation, rôles). */
  modifier(utilisateur: UtilisateurAdmin): Observable<UtilisateurAdmin> {
    return this.http.put<UtilisateurAdmin>(`/api/admin/users/${utilisateur.login}`, utilisateur);
  }
}
