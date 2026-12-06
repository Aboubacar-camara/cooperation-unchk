package sn.unchk.cooperation.service;

import java.time.LocalDate;
import sn.unchk.cooperation.domain.enumeration.StatutActivite;

/**
 * Règles métier des activités d'un accord (méthodes statiques, testées par ActiviteReglesTest).
 */
public final class ActiviteRegles {

    private ActiviteRegles() {}

    /**
     * Une activité « réalisée » doit indiquer la date à laquelle elle a eu lieu :
     * c'est ce qui permet de suivre son déroulement sur la fiche de l'accord.
     *
     * @throws RegleMetierException si la règle n'est pas respectée.
     */
    public static void valider(StatutActivite statut, LocalDate dateRealisation) {
        if (statut == StatutActivite.REALISEE && dateRealisation == null) {
            throw new RegleMetierException(
                "Une activité réalisée doit avoir une date de réalisation.",
                "activitesansdaterealisation"
            );
        }
    }
}
