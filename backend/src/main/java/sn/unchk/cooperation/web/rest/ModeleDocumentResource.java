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
import sn.unchk.cooperation.repository.ModeleDocumentRepository;
import sn.unchk.cooperation.service.ModeleDocumentService;
import sn.unchk.cooperation.service.dto.ModeleDocumentDTO;
import sn.unchk.cooperation.web.rest.errors.BadRequestAlertException;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link sn.unchk.cooperation.domain.ModeleDocument}.
 */
@RestController
@RequestMapping("/api/modele-documents")
public class ModeleDocumentResource {

    private static final Logger LOG = LoggerFactory.getLogger(ModeleDocumentResource.class);

    private static final String ENTITY_NAME = "modeleDocument";

    @Value("${jhipster.clientApp.name:cooperation}")
    private String applicationName;

    private final ModeleDocumentService modeleDocumentService;

    private final ModeleDocumentRepository modeleDocumentRepository;

    public ModeleDocumentResource(ModeleDocumentService modeleDocumentService, ModeleDocumentRepository modeleDocumentRepository) {
        this.modeleDocumentService = modeleDocumentService;
        this.modeleDocumentRepository = modeleDocumentRepository;
    }

    /**
     * {@code POST  /modele-documents} : Create a new modeleDocument.
     *
     * @param modeleDocumentDTO the modeleDocumentDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new modeleDocumentDTO, or with status {@code 400 (Bad Request)} if the modeleDocument already has an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<ModeleDocumentDTO> createModeleDocument(@Valid @RequestBody ModeleDocumentDTO modeleDocumentDTO)
        throws URISyntaxException {
        LOG.debug("REST request to save ModeleDocument : {}", modeleDocumentDTO);
        if (modeleDocumentDTO.getId() != null) {
            throw new BadRequestAlertException("A new modeleDocument cannot already have an ID", ENTITY_NAME, "idexists");
        }
        modeleDocumentDTO = modeleDocumentService.save(modeleDocumentDTO);
        return ResponseEntity.created(new URI("/api/modele-documents/" + modeleDocumentDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, modeleDocumentDTO.getId().toString()))
            .body(modeleDocumentDTO);
    }

    /**
     * {@code PUT  /modele-documents/:id} : Updates an existing modeleDocument.
     *
     * @param id the id of the modeleDocumentDTO to save.
     * @param modeleDocumentDTO the modeleDocumentDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated modeleDocumentDTO,
     * or with status {@code 400 (Bad Request)} if the modeleDocumentDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the modeleDocumentDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<ModeleDocumentDTO> updateModeleDocument(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody ModeleDocumentDTO modeleDocumentDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update ModeleDocument : {}, {}", id, modeleDocumentDTO);
        if (modeleDocumentDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, modeleDocumentDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!modeleDocumentRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        modeleDocumentDTO = modeleDocumentService.update(modeleDocumentDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, modeleDocumentDTO.getId().toString()))
            .body(modeleDocumentDTO);
    }

    /**
     * {@code PATCH  /modele-documents/:id} : Partial updates given fields of an existing modeleDocument, field will ignore if it is null
     *
     * @param id the id of the modeleDocumentDTO to save.
     * @param modeleDocumentDTO the modeleDocumentDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated modeleDocumentDTO,
     * or with status {@code 400 (Bad Request)} if the modeleDocumentDTO is not valid,
     * or with status {@code 404 (Not Found)} if the modeleDocumentDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the modeleDocumentDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<ModeleDocumentDTO> partialUpdateModeleDocument(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody ModeleDocumentDTO modeleDocumentDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partially update ModeleDocument : {}, {}", id, modeleDocumentDTO);
        if (modeleDocumentDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, modeleDocumentDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!modeleDocumentRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<ModeleDocumentDTO> result = modeleDocumentService.partialUpdate(modeleDocumentDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, modeleDocumentDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /modele-documents} : get all the Modele Documents.
     *
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Modele Documents in body.
     */
    @GetMapping("")
    public List<ModeleDocumentDTO> getAllModeleDocuments() {
        LOG.debug("REST request to get all ModeleDocuments");
        return modeleDocumentService.findAll();
    }

    /**
     * {@code GET  /modele-documents/:id} : get the "id" modeleDocument.
     *
     * @param id the id of the modeleDocumentDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the modeleDocumentDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ModeleDocumentDTO> getModeleDocument(@PathVariable("id") Long id) {
        LOG.debug("REST request to get ModeleDocument : {}", id);
        Optional<ModeleDocumentDTO> modeleDocumentDTO = modeleDocumentService.findOne(id);
        return ResponseUtil.wrapOrNotFound(modeleDocumentDTO);
    }

    /**
     * {@code DELETE  /modele-documents/:id} : delete the "id" modeleDocument.
     *
     * @param id the id of the modeleDocumentDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteModeleDocument(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete ModeleDocument : {}", id);
        modeleDocumentService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
