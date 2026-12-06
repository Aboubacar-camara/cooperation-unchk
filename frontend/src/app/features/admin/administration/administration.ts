import { DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { AuthService, ROLE_ADMIN, ROLE_GESTIONNAIRE } from '../../../core/auth/auth.service';
import { UtilisateurAdmin } from '../../../core/models/entites';
import { UtilisateurService } from '../../../core/services/gestion.service';
import { messageErreurApi } from '../../../core/utils/erreurs';

/** Profil d'accès à l'espace gestionnaire, déduit des rôles du compte. */
export type Profil = 'ADMIN' | 'GESTIONNAIRE' | 'AUCUN';

export function profilDe(roles: string[]): Profil {
  if (roles.includes(ROLE_ADMIN)) return 'ADMIN';
  if (roles.includes(ROLE_GESTIONNAIRE)) return 'GESTIONNAIRE';
  return 'AUCUN';
}

/**
 * Rôles correspondant à un profil. Les autres rôles du compte (ex. ROLE_USER de JHipster) sont conservés.
 * Un administrateur a aussi le rôle gestionnaire (comme le compte « admin » des données de démonstration).
 */
export function rolesPourProfil(rolesActuels: string[], profil: Profil): string[] {
  const autres = rolesActuels.filter((r) => r !== ROLE_ADMIN && r !== ROLE_GESTIONNAIRE);
  if (profil === 'ADMIN') return [...autres, ROLE_GESTIONNAIRE, ROLE_ADMIN];
  if (profil === 'GESTIONNAIRE') return [...autres, ROLE_GESTIONNAIRE];
  return autres;
}

/**
 * Écran « Administration » (rôle ADMIN) : comptes utilisateurs de la plateforme.
 * L'administrateur peut activer / désactiver un compte et choisir son profil d'accès.
 * S'appuie sur l'API d'administration générée par JHipster (/api/admin/users).
 */
@Component({
  selector: 'app-administration',
  imports: [RouterLink, DatePipe],
  templateUrl: './administration.html',
  styleUrl: '../gestion-commune.scss',
  host: { class: 'page-admin' },
})
export class AdministrationComponent {
  private readonly utilisateurService = inject(UtilisateurService);
  private readonly auth = inject(AuthService);

  protected readonly libellesProfil: Record<Profil, string> = {
    ADMIN: 'Administrateur',
    GESTIONNAIRE: 'Gestionnaire',
    AUCUN: "Pas d'accès à l'espace gestionnaire",
  };
  protected readonly profils: Profil[] = ['GESTIONNAIRE', 'ADMIN', 'AUCUN'];
  protected readonly profilDe = profilDe;

  protected readonly utilisateurs = signal<UtilisateurAdmin[]>([]);
  protected readonly chargement = signal(true);
  protected readonly erreurChargement = signal(false);
  protected readonly message = signal<string | null>(null);

  constructor() {
    this.charger();
  }

  private charger(): void {
    this.utilisateurService.lister().subscribe({
      next: (liste) => {
        this.utilisateurs.set(liste);
        this.erreurChargement.set(false);
        this.chargement.set(false);
      },
      error: () => {
        this.erreurChargement.set(true);
        this.chargement.set(false);
      },
    });
  }

  /** Nom affiché : prénom + nom, sinon l'identifiant. */
  protected nom(u: UtilisateurAdmin): string {
    return [u.firstName, u.lastName].filter(Boolean).join(' ') || u.login;
  }

  /** On ne peut pas se désactiver soi-même ni se retirer le rôle administrateur (on perdrait l'accès). */
  protected estMoi(u: UtilisateurAdmin): boolean {
    return u.login === this.auth.compte()?.login;
  }

  protected basculerActivation(u: UtilisateurAdmin): void {
    this.enregistrer(
      { ...u, activated: !u.activated },
      u.activated
        ? `Le compte « ${u.login} » est désactivé.`
        : `Le compte « ${u.login} » est activé.`,
    );
  }

  protected changerProfil(u: UtilisateurAdmin, profil: Profil): void {
    this.enregistrer(
      { ...u, authorities: rolesPourProfil(u.authorities, profil) },
      `« ${u.login} » a maintenant le profil ${this.libellesProfil[profil].toLowerCase()}.`,
    );
  }

  private enregistrer(modifie: UtilisateurAdmin, messageSucces: string): void {
    this.utilisateurService.modifier(modifie).subscribe({
      next: (enregistre) => {
        this.utilisateurs.update((liste) =>
          liste.map((u) => (u.id === enregistre.id ? enregistre : u)),
        );
        this.message.set(messageSucces);
      },
      error: (erreur: HttpErrorResponse) => {
        this.message.set(messageErreurApi(erreur, "Le compte n'a pas pu être modifié. Réessayez."));
        this.charger(); // remet l'affichage dans l'état réel
      },
    });
  }
}
