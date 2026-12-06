package sn.unchk.cooperation.service.dto;

import java.util.List;
import sn.unchk.cooperation.domain.enumeration.Etablissement;
import sn.unchk.cooperation.domain.enumeration.RoleComite;

/**
 * Données du formulaire « Nouvel accord / modifier l'accord » (maquette 05), envoyées en une seule fois
 * pour que tout soit enregistré dans la même transaction (tout ou rien).
 *
 * @param accord            section 1, 3 et 6 : identification, dates, publication
 *                          (la référence est générée par le serveur à la création)
 * @param nouveauPartenaire section 2 : partenaire à créer (null si on choisit un partenaire existant dans accord.partenaire)
 * @param scan              section 4 : version scannée (null = pas de nouveau fichier)
 * @param membres           section 5 : membres du comité de suivi (la liste remplace l'ancienne)
 * @param brouillon         vrai pour « Enregistrer le brouillon » : l'accord reste « En négociation »
 */
public record FormulaireAccordDTO(
    AccordDTO accord,
    PartenaireDTO nouveauPartenaire,
    Fichier scan,
    List<Membre> membres,
    boolean brouillon
) {
    /** Fichier envoyé en base64 dans le JSON (Jackson le convertit automatiquement en tableau d'octets). */
    public record Fichier(String nomFichier, byte[] fichier, String fichierContentType) {}

    /** Membre du comité (id renseigné pour un membre déjà enregistré). */
    public record Membre(Long id, String nomComplet, RoleComite role, Etablissement etablissement, String fonction, String email) {}
}
