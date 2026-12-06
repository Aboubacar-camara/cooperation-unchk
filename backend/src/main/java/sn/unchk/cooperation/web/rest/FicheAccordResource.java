package sn.unchk.cooperation.web.rest;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import sn.unchk.cooperation.service.FicheAccordService;
import sn.unchk.cooperation.service.dto.FicheAccordDTO;
import sn.unchk.cooperation.service.dto.FormulaireAccordDTO;

/**
 * Adresses de l'espace gestionnaire pour la fiche d'un accord et son formulaire complet.
 * Réservées aux rôles ADMIN et GESTIONNAIRE (règle « /api/** » de SecurityConfiguration).
 */
@RestController
@RequestMapping("/api")
public class FicheAccordResource {

    private final FicheAccordService ficheAccordService;

    public FicheAccordResource(FicheAccordService ficheAccordService) {
        this.ficheAccordService = ficheAccordService;
    }

    /** {@code GET /api/accords/{id}/fiche} : fiche complète d'un accord (maquette 04). */
    @GetMapping("/accords/{id}/fiche")
    public ResponseEntity<FicheAccordDTO> getFiche(@PathVariable Long id) {
        return ficheAccordService.fiche(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    /** {@code GET /api/accords/prochaine-reference} : référence qui sera attribuée au prochain accord. */
    @GetMapping("/accords/prochaine-reference")
    public Map<String, String> getProchaineReference() {
        return Map.of("reference", ficheAccordService.prochaineReference());
    }

    /** {@code POST /api/accords/formulaire} : création d'un accord à partir du formulaire complet (maquette 05). */
    @PostMapping("/accords/formulaire")
    public ResponseEntity<Map<String, Long>> creer(@RequestBody FormulaireAccordDTO formulaire) {
        Long id = ficheAccordService.enregistrer(null, formulaire);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("id", id));
    }

    /** {@code PUT /api/accords/{id}/formulaire} : modification d'un accord à partir du formulaire complet. */
    @PutMapping("/accords/{id}/formulaire")
    public Map<String, Long> modifier(@PathVariable Long id, @RequestBody FormulaireAccordDTO formulaire) {
        return Map.of("id", ficheAccordService.enregistrer(id, formulaire));
    }

    /** {@code GET /api/document-accords/{id}/fichier} : téléchargement d'un document joint (version scannée...). */
    @GetMapping("/document-accords/{id}/fichier")
    public ResponseEntity<byte[]> telechargerDocument(@PathVariable Long id) {
        return ficheAccordService
            .document(id)
            .map(document ->
                ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(document.getFichierContentType()))
                    .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.inline().filename(document.getNomFichier(), StandardCharsets.UTF_8).build().toString()
                    )
                    .body(document.getFichier())
            )
            .orElse(ResponseEntity.notFound().build());
    }
}
