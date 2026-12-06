import { DatePipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../../core/auth/auth.service';
import {
  LIBELLES_TYPE_ACCORD,
  Region,
  StatutActivite,
  TypeAccord,
} from '../../../core/models/enumerations';
import { TableauDeBord } from '../../../core/models/site-public';
import { TableauDeBordService } from '../../../core/services/site-public.service';
import { AdminHeaderComponent } from '../../../shared/admin-header/admin-header';
import { KpiCardComponent } from '../../../shared/kpi-card/kpi-card';

/** Libellés des zones du tableau de bord (maquette 02). */
const LIBELLES_ZONE: Record<Region, string> = {
  SENEGAL: 'Sénégal',
  AFRIQUE: 'Afrique (hors Sénégal)',
  EUROPE: 'Europe',
  AMERIQUES: 'Amériques',
  ASIE: 'Asie',
};

/** Couleur de la puce d'une activité selon son statut. */
const COULEUR_ACTIVITE: Record<StatutActivite, string> = {
  REALISEE: 'var(--bleu)',
  PROGRAMMEE: 'var(--orange)',
  ANNULEE: 'var(--texte-2)',
};

/** Une ligne de barre horizontale (« Accords par type », « Répartition géographique »). */
interface Barre {
  libelle: string;
  nombre: number;
  pourcentage: number;
}

/**
 * Tableau de bord de l'espace gestionnaire (maquette 02) :
 * bannière, 4 indicateurs, répartitions par type et par zone, échéances et activités récentes.
 */
@Component({
  selector: 'app-tableau-de-bord',
  imports: [RouterLink, DatePipe, AdminHeaderComponent, KpiCardComponent],
  templateUrl: './tableau-de-bord.html',
  styleUrl: './tableau-de-bord.scss',
})
export class TableauDeBordComponent {
  private readonly auth = inject(AuthService);

  protected readonly donnees = signal<TableauDeBord | null>(null);
  protected readonly erreur = signal(false);

  protected readonly prenom = computed(
    () => this.auth.compte()?.firstName ?? this.auth.nomComplet(),
  );

  protected readonly couleurActivite = COULEUR_ACTIVITE;

  protected readonly types = computed<Barre[]>(() => {
    const d = this.donnees();
    if (!d) return [];
    return versBarres(
      (Object.keys(LIBELLES_TYPE_ACCORD) as TypeAccord[]).map((t) => ({
        libelle: LIBELLES_TYPE_ACCORD[t],
        nombre: d.accordsParType[t] ?? 0,
      })),
    );
  });

  protected readonly zones = computed<Barre[]>(() => {
    const d = this.donnees();
    if (!d) return [];
    return versBarres(
      (Object.keys(LIBELLES_ZONE) as Region[]).map((r) => ({
        libelle: LIBELLES_ZONE[r],
        nombre: d.accordsParRegion[r] ?? 0,
      })),
    );
  });

  constructor() {
    inject(TableauDeBordService)
      .charger()
      .subscribe({ next: (d) => this.donnees.set(d), error: () => this.erreur.set(true) });
  }
}

/** Calcule la largeur de chaque barre par rapport à la plus grande valeur (qui fait 100 %). */
function versBarres(lignes: { libelle: string; nombre: number }[]): Barre[] {
  const max = Math.max(1, ...lignes.map((l) => l.nombre));
  return lignes.map((l) => ({ ...l, pourcentage: Math.round((l.nombre / max) * 100) }));
}
