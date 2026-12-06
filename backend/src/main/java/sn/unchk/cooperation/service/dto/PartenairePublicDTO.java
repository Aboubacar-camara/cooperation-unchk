package sn.unchk.cooperation.service.dto;

import java.util.List;
import sn.unchk.cooperation.domain.enumeration.Region;
import sn.unchk.cooperation.domain.enumeration.TypeOrganisme;

/**
 * Partenaire tel qu'affiché sur le site public (cartes « Nos partenaires » et cartographie).
 * <p>
 * Nous utilisons un « record » Java : une classe immuable dont les getters, equals et toString
 * sont générés automatiquement. L'e-mail du partenaire n'est volontairement pas exposé.
 *
 * @param nbAccordsActifs nombre d'accords en cours (statut ACTIF ou ECHEANCE_PROCHE)
 * @param depuis          année de signature du premier accord (null si aucun accord)
 * @param domaines        domaines de coopération des accords du partenaire, du plus fréquent au moins fréquent
 */
public record PartenairePublicDTO(
    Long id,
    String nom,
    String sigle,
    TypeOrganisme typeOrganisme,
    String pays,
    String ville,
    Region region,
    Double latitude,
    Double longitude,
    String siteWeb,
    long nbAccordsActifs,
    Integer depuis,
    List<String> domaines
) {}
