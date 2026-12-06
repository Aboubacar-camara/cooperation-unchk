package sn.unchk.cooperation.service.dto;

import java.time.Instant;

/**
 * Demande de partenariat telle qu'elle est affichée dans l'espace gestionnaire
 * (écran « Partenaires », bloc « Demandes de partenariat »).
 */
public record DemandeRecueDTO(Long id, String etablissement, String email, String projet, Instant dateDemande, boolean traitee) {}
