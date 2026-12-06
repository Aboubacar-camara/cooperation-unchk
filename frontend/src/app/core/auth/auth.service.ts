import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, catchError, map, of, switchMap, tap } from 'rxjs';
import { Compte } from '../models/entites';

/** Rôles définis côté backend (AuthoritiesConstants.java). */
export const ROLE_ADMIN = 'ROLE_ADMIN';
export const ROLE_GESTIONNAIRE = 'ROLE_GESTIONNAIRE';

const CLE_JETON = 'cooperation-jeton';

/**
 * Authentification par jeton JWT.
 * <ol>
 *   <li>POST /api/authenticate avec identifiant et mot de passe → le backend renvoie un jeton (id_token) ;</li>
 *   <li>le jeton est conservé dans le navigateur (localStorage si « Se souvenir de moi », sinon sessionStorage) ;</li>
 *   <li>l'intercepteur (jwt.interceptor.ts) l'ajoute ensuite à chaque appel de l'API ;</li>
 *   <li>GET /api/account renvoie l'utilisateur connecté et ses rôles.</li>
 * </ol>
 */
@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);

  /** Utilisateur connecté (null tant qu'il n'est pas chargé ou si personne n'est connecté). */
  readonly compte = signal<Compte | null>(null);

  /** Nom affiché dans l'en-tête, ex. « Aboubacar Camara ». */
  readonly nomComplet = computed(() => {
    const c = this.compte();
    if (!c) return '';
    const nom = [c.firstName, c.lastName].filter(Boolean).join(' ');
    return nom || c.login;
  });

  /** Initiales pour la pastille de l'en-tête, ex. « AC ». */
  readonly initiales = computed(() =>
    this.nomComplet()
      .split(' ')
      .filter((mot) => mot.length > 0)
      .slice(0, 2)
      .map((mot) => mot[0].toUpperCase())
      .join(''),
  );

  /** Libellé du rôle affiché sous le nom. */
  readonly libelleRole = computed(() =>
    this.aLeRole(ROLE_ADMIN) ? 'Administrateur' : 'Gestionnaire coopération',
  );

  /** Connexion : récupère le jeton puis charge le compte. */
  connecter(
    identifiant: string,
    motDePasse: string,
    seSouvenir: boolean,
  ): Observable<Compte | null> {
    return this.http
      .post<{ id_token: string }>('/api/authenticate', {
        username: identifiant,
        password: motDePasse,
        rememberMe: seSouvenir,
      })
      .pipe(
        tap((reponse) => this.enregistrerJeton(reponse.id_token, seSouvenir)),
        switchMap(() => this.chargerCompte()),
      );
  }

  /** Charge l'utilisateur connecté (renvoie null si le jeton est absent ou expiré). */
  chargerCompte(): Observable<Compte | null> {
    if (!this.jeton()) {
      return of(null);
    }
    return this.http.get<Compte>('/api/account').pipe(
      tap((compte) => this.compte.set(compte)),
      catchError(() => {
        this.effacerSession();
        return of(null);
      }),
    );
  }

  /** Vrai si un compte est chargé ; sinon tente de le charger avec le jeton enregistré. */
  estConnecte(): Observable<boolean> {
    if (this.compte()) {
      return of(true);
    }
    return this.chargerCompte().pipe(map((compte) => compte !== null));
  }

  deconnecter(): void {
    this.effacerSession();
    this.router.navigate(['/connexion']);
  }

  /** Vrai si l'utilisateur connecté possède au moins un des rôles donnés. */
  aLeRole(...roles: string[]): boolean {
    const autorisations = this.compte()?.authorities ?? [];
    return roles.some((role) => autorisations.includes(role));
  }

  /** Jeton JWT enregistré (ou null). */
  jeton(): string | null {
    return localStorage.getItem(CLE_JETON) ?? sessionStorage.getItem(CLE_JETON);
  }

  /** Supprime le jeton et le compte (sans redirection). */
  effacerSession(): void {
    localStorage.removeItem(CLE_JETON);
    sessionStorage.removeItem(CLE_JETON);
    this.compte.set(null);
  }

  private enregistrerJeton(jeton: string, seSouvenir: boolean): void {
    this.effacerSession();
    (seSouvenir ? localStorage : sessionStorage).setItem(CLE_JETON, jeton);
  }
}
