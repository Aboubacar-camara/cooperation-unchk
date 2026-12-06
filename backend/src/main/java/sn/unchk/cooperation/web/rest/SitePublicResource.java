package sn.unchk.cooperation.web.rest;

import java.nio.charset.StandardCharsets;
import java.util.List;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import sn.unchk.cooperation.service.SitePublicService;
import sn.unchk.cooperation.service.dto.AccordPublicDTO;
import sn.unchk.cooperation.service.dto.ModelePublicDTO;
import sn.unchk.cooperation.service.dto.PartenairePublicDTO;
import sn.unchk.cooperation.service.dto.StatistiquesPubliquesDTO;

/**
 * API publique en LECTURE SEULE utilisée par le site public de la coopération.
 * <p>
 * Ces adresses sont accessibles sans connexion (voir SecurityConfiguration : GET /api/public/** en permitAll).
 * Elles ne renvoient que des informations non confidentielles.
 */
@RestController
@RequestMapping("/api/public")
public class SitePublicResource {

    private final SitePublicService sitePublicService;

    public SitePublicResource(SitePublicService sitePublicService) {
        this.sitePublicService = sitePublicService;
    }

    /** {@code GET /api/public/partenaires} : liste des partenaires (cartes et cartographie). */
    @GetMapping("/partenaires")
    public List<PartenairePublicDTO> getPartenaires() {
        return sitePublicService.listerPartenaires();
    }

    /** {@code GET /api/public/accords} : accords marqués « visibles sur le site public ». */
    @GetMapping("/accords")
    public List<AccordPublicDTO> getAccords() {
        return sitePublicService.listerAccordsPublics();
    }

    /** {@code GET /api/public/statistiques} : chiffres clés (accords actifs, partenaires, pays, régions). */
    @GetMapping("/statistiques")
    public StatistiquesPubliquesDTO getStatistiques() {
        return sitePublicService.calculerStatistiques();
    }

    /** {@code GET /api/public/modeles} : modèles de documents publiés. */
    @GetMapping("/modeles")
    public List<ModelePublicDTO> getModeles() {
        return sitePublicService.listerModeles();
    }

    /** {@code GET /api/public/modeles/{id}/fichier} : téléchargement du fichier d'un modèle publié. */
    @GetMapping("/modeles/{id}/fichier")
    public ResponseEntity<byte[]> telechargerModele(@PathVariable Long id) {
        return sitePublicService
            .trouverModelePublie(id)
            .map(modele -> {
                String nomFichier = modele.getTitre() + extension(modele.getFichierContentType());
                return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentTypeOuDefaut(modele.getFichierContentType())))
                    .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(nomFichier, StandardCharsets.UTF_8).build().toString())
                    .body(modele.getFichier());
            })
            .orElse(ResponseEntity.notFound().build());
    }

    private static String contentTypeOuDefaut(String contentType) {
        return contentType == null ? MediaType.APPLICATION_OCTET_STREAM_VALUE : contentType;
    }

    /** Extension du fichier téléchargé, déduite de son type MIME. */
    private static String extension(String contentType) {
        if (contentType == null) {
            return "";
        }
        if (contentType.equals("application/pdf")) {
            return ".pdf";
        }
        if (contentType.contains("wordprocessingml")) {
            return ".docx";
        }
        if (contentType.equals("application/msword")) {
            return ".doc";
        }
        return "";
    }
}
