package sn.unchk.cooperation.service.dto;

import java.util.Map;

/**
 * Chiffres clés affichés sur la page d'accueil du site public
 * (« 48 accords actifs · 36 partenaires · 14 pays »).
 *
 * @param nbAccordsActifs       accords en cours (statut ACTIF ou ECHEANCE_PROCHE)
 * @param nbPartenaires         nombre total de partenaires
 * @param nbPays                nombre de pays différents parmi les partenaires
 * @param nbNouveauxAccordsAnnee accords signés depuis le 1er janvier de l'année en cours
 * @param partenairesParRegion  nombre de partenaires par région (SENEGAL, AFRIQUE, EUROPE...)
 * @param accordsParRegion      nombre d'accords en cours par région du partenaire (« 17 accords au Sénégal »)
 */
public record StatistiquesPubliquesDTO(
    long nbAccordsActifs,
    long nbPartenaires,
    long nbPays,
    long nbNouveauxAccordsAnnee,
    Map<String, Long> partenairesParRegion,
    Map<String, Long> accordsParRegion
) {}
