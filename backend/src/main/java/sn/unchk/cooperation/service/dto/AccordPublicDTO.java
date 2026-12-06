package sn.unchk.cooperation.service.dto;

import java.time.LocalDate;
import sn.unchk.cooperation.domain.enumeration.DomaineCooperation;
import sn.unchk.cooperation.domain.enumeration.Region;
import sn.unchk.cooperation.domain.enumeration.StatutAccord;
import sn.unchk.cooperation.domain.enumeration.TypeAccord;

/**
 * Accord publié sur le site public (uniquement les accords marqués « visiblePublic »).
 * Seules les informations non confidentielles sont exposées (pas de documents, pas de comité).
 */
public record AccordPublicDTO(
    Long id,
    String reference,
    String intitule,
    TypeAccord type,
    DomaineCooperation domaine,
    String objet,
    LocalDate dateSignature,
    LocalDate dateFin,
    StatutAccord statut,
    Long partenaireId,
    String partenaireNom,
    String partenairePays,
    String partenaireVille,
    Region partenaireRegion
) {}
