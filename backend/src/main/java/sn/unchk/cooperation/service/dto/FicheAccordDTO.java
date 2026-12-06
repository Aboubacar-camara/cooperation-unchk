package sn.unchk.cooperation.service.dto;

import java.time.LocalDate;
import java.util.List;
import sn.unchk.cooperation.domain.enumeration.TypeDocument;

/**
 * Toutes les informations de la fiche d'un accord (maquette 04), renvoyées en un seul appel :
 * GET /api/accords/{id}/fiche.
 *
 * @param accord        l'accord (avec la référence, le type et l'intitulé de son accord parent)
 * @param partenaire    le partenaire complet (ville, pays, région...)
 * @param joursRestants nombre de jours avant la date de fin (négatif si dépassée, null sans date de fin)
 * @param activites     activités : programmées (de la plus proche à la plus lointaine) puis les autres (plus récentes d'abord)
 * @param documents     documents joints, sans leur contenu (téléchargement séparé)
 * @param comite        comité de suivi (null s'il n'y en a pas)
 * @param membres       membres du comité de suivi
 * @param avenants      avenants qui modifient cet accord
 */
public record FicheAccordDTO(
    AccordDTO accord,
    PartenaireDTO partenaire,
    Long joursRestants,
    List<ActiviteDTO> activites,
    List<DocumentResume> documents,
    ComiteSuiviDTO comite,
    List<MembreComiteDTO> membres,
    List<AvenantResume> avenants
) {
    /** Document joint, sans le contenu du fichier. */
    public record DocumentResume(Long id, String nomFichier, TypeDocument typeDocument, String fichierContentType, long taille) {}

    /** Avenant rattaché à l'accord. */
    public record AvenantResume(Long id, String reference, String intitule, LocalDate dateSignature, boolean documentJoint) {}
}
