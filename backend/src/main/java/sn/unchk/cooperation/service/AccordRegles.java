package sn.unchk.cooperation.service;

import java.time.LocalDate;
import sn.unchk.cooperation.domain.enumeration.StatutAccord;
import sn.unchk.cooperation.domain.enumeration.TypeAccord;
import sn.unchk.cooperation.service.dto.AccordDTO;

/**
 * Règles métier des accords de coopération, regroupées dans une petite classe utilitaire.
 * <p>
 * Les méthodes sont statiques et n'accèdent pas à la base de données :
 * elles sont donc faciles à tester avec de simples tests JUnit (voir AccordReglesTest).
 */
public final class AccordRegles {

    /** Un accord passe en « échéance proche » lorsque sa date de fin est à moins de 90 jours. */
    public static final int JOURS_ECHEANCE_PROCHE = 90;

    private AccordRegles() {
        // classe utilitaire : pas d'instance
    }

    /**
     * Calcule le statut d'un accord à une date donnée.
     * <ul>
     *   <li>un accord en négociation garde ce statut (il n'est pas encore signé) ;</li>
     *   <li>sans date de fin (durée indéterminée) : ACTIF ;</li>
     *   <li>date de fin dépassée : EXPIRE ;</li>
     *   <li>date de fin dans moins de 90 jours : ECHEANCE_PROCHE ;</li>
     *   <li>sinon : ACTIF.</li>
     * </ul>
     *
     * @param statutActuel le statut enregistré (peut être null pour un nouvel accord)
     * @param dateFin      la date de fin de l'accord (peut être null)
     * @param aujourdhui   la date du jour (passée en paramètre pour pouvoir tester)
     * @return le statut calculé
     */
    public static StatutAccord calculerStatut(StatutAccord statutActuel, LocalDate dateFin, LocalDate aujourdhui) {
        if (statutActuel == StatutAccord.EN_NEGOCIATION) {
            return StatutAccord.EN_NEGOCIATION;
        }
        if (dateFin == null) {
            return StatutAccord.ACTIF;
        }
        if (dateFin.isBefore(aujourdhui)) {
            return StatutAccord.EXPIRE;
        }
        if (dateFin.isBefore(aujourdhui.plusDays(JOURS_ECHEANCE_PROCHE))) {
            return StatutAccord.ECHEANCE_PROCHE;
        }
        return StatutAccord.ACTIF;
    }

    /**
     * Un accord est « en cours » s'il est actif, y compris lorsqu'il arrive bientôt à échéance.
     * C'est ce qui est compté dans les chiffres « accords actifs ».
     */
    public static boolean estEnCours(StatutAccord statut) {
        return statut == StatutAccord.ACTIF || statut == StatutAccord.ECHEANCE_PROCHE;
    }

    /**
     * Vérifie les règles de cohérence d'un accord avant son enregistrement.
     * (L'unicité de la référence est vérifiée dans AccordService car elle nécessite la base.)
     *
     * @param accord l'accord à vérifier
     * @throws RegleMetierException si une règle n'est pas respectée
     */
    public static void valider(AccordDTO accord) {
        // 1. La date de fin doit être postérieure à la date de signature
        if (accord.getDateSignature() != null && accord.getDateFin() != null && !accord.getDateFin().isAfter(accord.getDateSignature())) {
            throw new RegleMetierException("La date de fin doit être postérieure à la date de signature.", "datefininvalide");
        }

        // 2. Un avenant modifie obligatoirement un accord existant (l'accord parent)
        if (accord.getType() == TypeAccord.AVENANT && (accord.getAccordParent() == null || accord.getAccordParent().getId() == null)) {
            throw new RegleMetierException("Un avenant doit obligatoirement être rattaché à un accord parent.", "avenantsansparent");
        }

        // 3. Un accord ne peut pas être son propre parent
        if (accord.getId() != null && accord.getAccordParent() != null && accord.getId().equals(accord.getAccordParent().getId())) {
            throw new RegleMetierException("Un accord ne peut pas être son propre accord parent.", "parentinvalide");
        }
    }
}
