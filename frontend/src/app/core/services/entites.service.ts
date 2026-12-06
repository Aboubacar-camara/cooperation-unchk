import { Injectable } from '@angular/core';
import {
  Accord,
  Activite,
  ComiteSuivi,
  DocumentAccord,
  MembreComite,
  ModeleDocument,
  Partenaire,
} from '../models/entites';
import { ApiCrud } from './api-crud';

// Services d'accès aux API métier (réservées aux rôles ADMIN et GESTIONNAIRE).
// Chacun hérite des opérations lister / trouver / creer / modifier / supprimer de ApiCrud.

@Injectable({ providedIn: 'root' })
export class AccordService extends ApiCrud<Accord> {
  protected readonly url = '/api/accords';
}

@Injectable({ providedIn: 'root' })
export class PartenaireService extends ApiCrud<Partenaire> {
  protected readonly url = '/api/partenaires';
}

@Injectable({ providedIn: 'root' })
export class ActiviteService extends ApiCrud<Activite> {
  protected readonly url = '/api/activites';
}

@Injectable({ providedIn: 'root' })
export class ComiteSuiviService extends ApiCrud<ComiteSuivi> {
  protected readonly url = '/api/comite-suivis';
}

@Injectable({ providedIn: 'root' })
export class MembreComiteService extends ApiCrud<MembreComite> {
  protected readonly url = '/api/membre-comites';
}

@Injectable({ providedIn: 'root' })
export class DocumentAccordService extends ApiCrud<DocumentAccord> {
  protected readonly url = '/api/document-accords';
}

@Injectable({ providedIn: 'root' })
export class ModeleDocumentService extends ApiCrud<ModeleDocument> {
  protected readonly url = '/api/modele-documents';
}
