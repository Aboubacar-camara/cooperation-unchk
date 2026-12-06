package sn.unchk.cooperation.service.dto;

import sn.unchk.cooperation.domain.enumeration.TypeModele;

/**
 * Modèle de document téléchargeable sur le site public (sans le contenu du fichier :
 * celui-ci est téléchargé séparément via GET /api/public/modeles/{id}/fichier).
 *
 * @param taille taille du fichier en octets (affichée « PDF · 240 Ko » sur le site)
 */
public record ModelePublicDTO(Long id, String titre, TypeModele type, String fichierContentType, long taille) {}
