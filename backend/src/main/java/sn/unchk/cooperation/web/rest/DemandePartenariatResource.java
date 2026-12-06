package sn.unchk.cooperation.web.rest;

import java.util.List;
import org.springframework.web.bind.annotation.*;
import sn.unchk.cooperation.service.DemandePartenariatService;
import sn.unchk.cooperation.service.dto.DemandeRecueDTO;

/**
 * Demandes de partenariat reçues depuis le site public, consultées par le Service de la Coopération.
 * Réservé aux rôles ADMIN et GESTIONNAIRE (règle « /api/** » de SecurityConfiguration).
 */
@RestController
@RequestMapping("/api/demandes-partenariat")
public class DemandePartenariatResource {

    private final DemandePartenariatService demandePartenariatService;

    public DemandePartenariatResource(DemandePartenariatService demandePartenariatService) {
        this.demandePartenariatService = demandePartenariatService;
    }

    /** {@code GET /api/demandes-partenariat} : toutes les demandes, les plus récentes d'abord. */
    @GetMapping
    public List<DemandeRecueDTO> lister() {
        return demandePartenariatService.lister();
    }

    /** {@code PATCH /api/demandes-partenariat/{id}?traitee=true} : marque une demande comme traitée (ou non). */
    @PatchMapping("/{id}")
    public DemandeRecueDTO marquerTraitee(@PathVariable("id") Long id, @RequestParam("traitee") boolean traitee) {
        return demandePartenariatService.marquerTraitee(id, traitee);
    }
}
