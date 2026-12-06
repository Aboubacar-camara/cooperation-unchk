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
import sn.unchk.cooperation.repository.ComiteSuiviRepository;
import sn.unchk.cooperation.service.ComiteSuiviService;
import sn.unchk.cooperation.service.dto.ComiteSuiviDTO;
import sn.unchk.cooperation.web.rest.errors.BadRequestAlertException;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link sn.unchk.cooperation.domain.ComiteSuivi}.
 */
@RestController
@RequestMapping("/api/comite-suivis")
public class ComiteSuiviResource {

    private static final Logger LOG = LoggerFactory.getLogger(ComiteSuiviResource.class);

    private static final String ENTITY_NAME = "comiteSuivi";

    @Value("${jhipster.clientApp.name:cooperation}")
    private String applicationName;

    private final ComiteSuiviService comiteSuiviService;

    private final ComiteSuiviRepository comiteSuiviRepository;

    public ComiteSuiviResource(ComiteSuiviService comiteSuiviService, ComiteSuiviRepository comiteSuiviRepository) {
        this.comiteSuiviService = comiteSuiviService;
        this.comiteSuiviRepository = comiteSuiviRepository;
    }

    /**
     * {@code POST  /comite-suivis} : Create a new comiteSuivi.
     *
     * @param comiteSuiviDTO the comiteSuiviDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new comiteSuiviDTO, or with status {@code 400 (Bad Request)} if the comiteSuivi already has an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<ComiteSuiviDTO> createComiteSuivi(@Valid @RequestBody ComiteSuiviDTO comiteSuiviDTO) throws URISyntaxException {
        LOG.debug("REST request to save ComiteSuivi : {}", comiteSuiviDTO);
        if (comiteSuiviDTO.getId() != null) {
            throw new BadRequestAlertException("A new comiteSuivi cannot already have an ID", ENTITY_NAME, "idexists");
        }
        comiteSuiviDTO = comiteSuiviService.save(comiteSuiviDTO);
        return ResponseEntity.created(new URI("/api/comite-suivis/" + comiteSuiviDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, comiteSuiviDTO.getId().toString()))
            .body(comiteSuiviDTO);
    }

    /**
     * {@code PUT  /comite-suivis/:id} : Updates an existing comiteSuivi.
     *
     * @param id the id of the comiteSuiviDTO to save.
     * @param comiteSuiviDTO the comiteSuiviDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated comiteSuiviDTO,
     * or with status {@code 400 (Bad Request)} if the comiteSuiviDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the comiteSuiviDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<ComiteSuiviDTO> updateComiteSuivi(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody ComiteSuiviDTO comiteSuiviDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update ComiteSuivi : {}, {}", id, comiteSuiviDTO);
        if (comiteSuiviDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, comiteSuiviDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!comiteSuiviRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        comiteSuiviDTO = comiteSuiviService.update(comiteSuiviDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, comiteSuiviDTO.getId().toString()))
            .body(comiteSuiviDTO);
    }

    /**
     * {@code PATCH  /comite-suivis/:id} : Partial updates given fields of an existing comiteSuivi, field will ignore if it is null
     *
     * @param id the id of the comiteSuiviDTO to save.
     * @param comiteSuiviDTO the comiteSuiviDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated comiteSuiviDTO,
     * or with status {@code 400 (Bad Request)} if the comiteSuiviDTO is not valid,
     * or with status {@code 404 (Not Found)} if the comiteSuiviDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the comiteSuiviDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<ComiteSuiviDTO> partialUpdateComiteSuivi(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody ComiteSuiviDTO comiteSuiviDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partially update ComiteSuivi : {}, {}", id, comiteSuiviDTO);
        if (comiteSuiviDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, comiteSuiviDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!comiteSuiviRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<ComiteSuiviDTO> result = comiteSuiviService.partialUpdate(comiteSuiviDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, comiteSuiviDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /comite-suivis} : get all the Comite Suivis.
     *
     * @param eagerload flag to eager load entities from relationships (This is applicable for many-to-many).
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Comite Suivis in body.
     */
    @GetMapping("")
    public List<ComiteSuiviDTO> getAllComiteSuivis(
        @RequestParam(name = "eagerload", required = false, defaultValue = "true") boolean eagerload
    ) {
        LOG.debug("REST request to get all ComiteSuivis");
        if (eagerload) {
            return comiteSuiviService.findAllWithEagerRelationships();
        } else {
            return comiteSuiviService.findAll();
        }
    }

    /**
     * {@code GET  /comite-suivis/:id} : get the "id" comiteSuivi.
     *
     * @param id the id of the comiteSuiviDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the comiteSuiviDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ComiteSuiviDTO> getComiteSuivi(@PathVariable("id") Long id) {
        LOG.debug("REST request to get ComiteSuivi : {}", id);
        Optional<ComiteSuiviDTO> comiteSuiviDTO = comiteSuiviService.findOne(id);
        return ResponseUtil.wrapOrNotFound(comiteSuiviDTO);
    }

    /**
     * {@code DELETE  /comite-suivis/:id} : delete the "id" comiteSuivi.
     *
     * @param id the id of the comiteSuiviDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteComiteSuivi(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete ComiteSuivi : {}", id);
        comiteSuiviService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
