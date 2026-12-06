import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import {
  AccordPublic,
  DemandePartenariat,
  ModelePublic,
  PartenairePublic,
  StatistiquesPubliques,
  TableauDeBord,
} from '../models/site-public';

/** API publique en lecture seule (aucune connexion nécessaire). */
@Injectable({ providedIn: 'root' })
export class SitePublicService {
  private readonly http = inject(HttpClient);

  partenaires(): Observable<PartenairePublic[]> {
    return this.http.get<PartenairePublic[]>('/api/public/partenaires');
  }

  accords(): Observable<AccordPublic[]> {
    return this.http.get<AccordPublic[]>('/api/public/accords');
  }

  statistiques(): Observable<StatistiquesPubliques> {
    return this.http.get<StatistiquesPubliques>('/api/public/statistiques');
  }

  modeles(): Observable<ModelePublic[]> {
    return this.http.get<ModelePublic[]>('/api/public/modeles');
  }

  /** Envoie une demande de partenariat (formulaire du site public). */
  envoyerDemande(demande: DemandePartenariat): Observable<void> {
    return this.http.post<void>('/api/public/demandes-partenariat', demande);
  }

  /** Adresse de téléchargement d'un modèle (utilisée directement dans un lien <a href>). */
  urlTelechargementModele(id: number): string {
    return `/api/public/modeles/${id}/fichier`;
  }
}

/** Indicateurs du tableau de bord de l'espace gestionnaire. */
@Injectable({ providedIn: 'root' })
export class TableauDeBordService {
  private readonly http = inject(HttpClient);

  charger(): Observable<TableauDeBord> {
    return this.http.get<TableauDeBord>('/api/dashboard');
  }
}
