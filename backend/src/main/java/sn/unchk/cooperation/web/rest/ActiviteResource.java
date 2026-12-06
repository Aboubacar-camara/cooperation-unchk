package sn.unchk.cooperation.web.rest;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sn.unchk.cooperation.repository.ActiviteRepository;
import sn.unchk.cooperation.service.ActiviteService;
import sn.unchk.cooperation.service.dto.ActiviteDTO;
import sn.unchk.cooperation.web.rest.errors.BadRequestAlertException;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link sn.unchk.cooperation.domain.Activite}.
 */
@RestController
@RequestMapping("/api/activites")
public class ActiviteResource {

    private static final Logger LOG = LoggerFactory.getLogger(ActiviteResource.class);

    private static final String ENTITY_NAME = "activite";

    @Value("${jhipster.clientApp.name:cooperation}")
    private String applicationName;

    private final ActiviteService activiteService;

    private final ActiviteRepository activiteRepository;

    public ActiviteResource(ActiviteService activiteService, ActiviteRepository activiteRepository) {
        this.activiteService = activiteService;
        this.activiteRepository = activiteRepository;
    }

    /**
     * {@code POST  /activites} : Create a new activite.
     *
     * @param activiteDTO the activiteDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new activiteDTO, or with status {@code 400 (Bad Request)} if the activite already has an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<ActiviteDTO> createActivite(@Valid @RequestBody ActiviteDTO activiteDTO) throws URISyntaxException {
        LOG.debug("REST request to save Activite : {}", activiteDTO);
        if (activiteDTO.getId() != null) {
            throw new BadRequestAlertException("A new activite cannot already have an ID", ENTITY_NAME, "idexists");
        }
        activiteDTO = activiteService.save(activiteDTO);
        return ResponseEntity.created(new URI("/api/activites/" + activiteDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, activiteDTO.getId().toString()))
            .body(activiteDTO);
    }

    /**
     * {@code PUT  /activites/:id} : Updates an existing activite.
     *
     * @param id the id of the activiteDTO to save.
     * @param activiteDTO the activiteDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated activiteDTO,
     * or with status {@code 400 (Bad Request)} if the activiteDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the activiteDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<ActiviteDTO> updateActivite(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody ActiviteDTO activiteDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update Activite : {}, {}", id, activiteDTO);
        if (activiteDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, activiteDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!activiteRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        activiteDTO = activiteService.update(activiteDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, activiteDTO.getId().toString()))
            .body(activiteDTO);
    }

    /**
     * {@code PATCH  /activites/:id} : Partial updates given fields of an existing activite, field will ignore if it is null
     *
     * @param id the id of the activiteDTO to save.
     * @param activiteDTO the activiteDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated activiteDTO,
     * or with status {@code 400 (Bad Request)} if the activiteDTO is not valid,
     * or with status {@code 404 (Not Found)} if the activiteDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the activiteDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<ActiviteDTO> partialUpdateActivite(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody ActiviteDTO activiteDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partially update Activite : {}, {}", id, activiteDTO);
        if (activiteDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, activiteDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!activiteRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<ActiviteDTO> result = activiteService.partialUpdate(activiteDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, activiteDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /activites} : get all the Activites.
     *
     * @param eagerload flag to eager load entities from relationships (This is applicable for many-to-many).
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Activites in body.
     */
    @GetMapping("")
    public List<ActiviteDTO> getAllActivites(@RequestParam(name = "eagerload", required = false, defaultValue = "true") boolean eagerload) {
        LOG.debug("REST request to get all Activites");
        if (eagerload) {
            return activiteService.findAllWithEagerRelationships();
        } else {
            return activiteService.findAll();
        }
    }

    /**
     * {@code GET  /activites/:id} : get the "id" activite.
     *
     * @param id the id of the activiteDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the activiteDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ActiviteDTO> getActivite(@PathVariable("id") Long id) {
        LOG.debug("REST request to get Activite : {}", id);
        Optional<ActiviteDTO> activiteDTO = activiteService.findOne(id);
        return ResponseUtil.wrapOrNotFound(activiteDTO);
    }

    /**
     * {@code DELETE  /activites/:id} : delete the "id" activite.
     *
     * @param id the id of the activiteDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteActivite(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete Activite : {}", id);
        activiteService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
