import { HttpClient, HttpParams, HttpResponse } from '@angular/common/http';
import { inject } from '@angular/core';
import { Observable, map } from 'rxjs';

/** Une page de résultats : les éléments + le nombre total (en-tête X-Total-Count de JHipster). */
export interface Page<T> {
  elements: T[];
  total: number;
}

/** Paramètres de requête : filtres JHipster (« intitule.contains »...), page, size, sort. */
export type ParametresRequete = Record<
  string,
  string | number | boolean | string[] | null | undefined
>;

/**
 * Classe de base des services d'accès à l'API REST générée par JHipster.
 * Chaque entité (Accord, Partenaire...) a les mêmes 5 opérations : lister, trouver, créer, modifier, supprimer.
 * Plutôt que de recopier ce code 7 fois, chaque service hérite de cette classe et indique seulement son URL.
 */
export abstract class ApiCrud<T extends { id?: number }> {
  protected readonly http = inject(HttpClient);

  /** Adresse de la ressource, par exemple « /api/accords ». */
  protected abstract readonly url: string;

  /** Liste (éventuellement filtrée, paginée et triée). */
  lister(parametres: ParametresRequete = {}): Observable<Page<T>> {
    return this.http
      .get<T[]>(this.url, { params: versHttpParams(parametres), observe: 'response' })
      .pipe(map((reponse: HttpResponse<T[]>) => versPage(reponse)));
  }

  trouver(id: number): Observable<T> {
    return this.http.get<T>(`${this.url}/${id}`);
  }

  creer(element: T): Observable<T> {
    return this.http.post<T>(this.url, element);
  }

  modifier(element: T): Observable<T> {
    return this.http.put<T>(`${this.url}/${element.id}`, element);
  }

  supprimer(id: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}`);
  }
}

/** Convertit un objet de paramètres en HttpParams en ignorant les valeurs vides. */
export function versHttpParams(parametres: ParametresRequete): HttpParams {
  let params = new HttpParams();
  for (const [cle, valeur] of Object.entries(parametres)) {
    if (valeur === null || valeur === undefined || valeur === '') {
      continue;
    }
    if (Array.isArray(valeur)) {
      valeur.forEach((v) => (params = params.append(cle, v)));
    } else {
      params = params.set(cle, String(valeur));
    }
  }
  return params;
}

function versPage<T>(reponse: HttpResponse<T[]>): Page<T> {
  const elements = reponse.body ?? [];
  const total = Number(reponse.headers.get('X-Total-Count') ?? elements.length);
  return { elements, total };
}
