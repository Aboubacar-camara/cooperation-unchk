package sn.unchk.cooperation.web.rest;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import sn.unchk.cooperation.service.TableauDeBordService;
import sn.unchk.cooperation.service.dto.TableauDeBordDTO;

/**
 * Tableau de bord de l'espace gestionnaire.
 * Réservé aux rôles ADMIN et GESTIONNAIRE (règle « /api/** » de SecurityConfiguration).
 */
@RestController
@RequestMapping("/api")
public class TableauDeBordResource {

    private final TableauDeBordService tableauDeBordService;

    public TableauDeBordResource(TableauDeBordService tableauDeBordService) {
        this.tableauDeBordService = tableauDeBordService;
    }

    /** {@code GET /api/dashboard} : indicateurs, répartitions, échéances et activités récentes. */
    @GetMapping("/dashboard")
    public TableauDeBordDTO getTableauDeBord() {
        return tableauDeBordService.calculer();
    }
}
