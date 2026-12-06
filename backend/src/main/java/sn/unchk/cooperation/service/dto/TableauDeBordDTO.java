package sn.unchk.cooperation.service.dto;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import sn.unchk.cooperation.domain.enumeration.StatutActivite;

/**
 * Données du tableau de bord de l'espace gestionnaire (maquette 02).
 *
 * @param nbAccords           nombre total d'accords enregistrés
 * @param nbAccordsActifs     accords en cours (ACTIF ou ECHEANCE_PROCHE)
 * @param nbPartenaires       nombre de partenaires
 * @param nbPays              nombre de pays couverts
 * @param nbPaysAfrique       dont pays africains (Sénégal compris)
 * @param nbEcheanceProche    accords dont la date de fin est à moins de 90 jours
 * @param accordsParType      répartition des accords par type (ACCORD_CADRE, AVENANT...)
 * @param accordsParRegion    répartition des accords par région du partenaire
 * @param echeances           accords arrivant à échéance, du plus urgent au moins urgent
 * @param activitesRecentes   dernières activités (réalisées ou programmées)
 */
public record TableauDeBordDTO(
    long nbAccords,
    long nbAccordsActifs,
    long nbPartenaires,
    long nbPays,
    long nbPaysAfrique,
    long nbEcheanceProche,
    Map<String, Long> accordsParType,
    Map<String, Long> accordsParRegion,
    List<Echeance> echeances,
    List<ActiviteRecente> activitesRecentes
) {
    /** Ligne du tableau « Accords arrivant à échéance ». */
    public record Echeance(Long accordId, String reference, String intitule, String partenaireNom, String partenairePays, LocalDate dateFin) {}

    /** Ligne de la liste « Activités récentes ». */
    public record ActiviteRecente(
        Long activiteId,
        String titre,
        StatutActivite statut,
        LocalDate date,
        Long accordId,
        String partenaireNom
    ) {}
}
