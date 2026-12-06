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
import sn.unchk.cooperation.repository.DocumentAccordRepository;
import sn.unchk.cooperation.service.DocumentAccordService;
import sn.unchk.cooperation.service.dto.DocumentAccordDTO;
import sn.unchk.cooperation.web.rest.errors.BadRequestAlertException;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link sn.unchk.cooperation.domain.DocumentAccord}.
 */
@RestController
@RequestMapping("/api/document-accords")
public class DocumentAccordResource {

    private static final Logger LOG = LoggerFactory.getLogger(DocumentAccordResource.class);

    private static final String ENTITY_NAME = "documentAccord";

    @Value("${jhipster.clientApp.name:cooperation}")
    private String applicationName;

    private final DocumentAccordService documentAccordService;

    private final DocumentAccordRepository documentAccordRepository;

    public DocumentAccordResource(DocumentAccordService documentAccordService, DocumentAccordRepository documentAccordRepository) {
        this.documentAccordService = documentAccordService;
        this.documentAccordRepository = documentAccordRepository;
    }

    /**
     * {@code POST  /document-accords} : Create a new documentAccord.
     *
     * @param documentAccordDTO the documentAccordDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new documentAccordDTO, or with status {@code 400 (Bad Request)} if the documentAccord already has an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<DocumentAccordDTO> createDocumentAccord(@Valid @RequestBody DocumentAccordDTO documentAccordDTO)
        throws URISyntaxException {
        LOG.debug("REST request to save DocumentAccord : {}", documentAccordDTO);
        if (documentAccordDTO.getId() != null) {
            throw new BadRequestAlertException("A new documentAccord cannot already have an ID", ENTITY_NAME, "idexists");
        }
        documentAccordDTO = documentAccordService.save(documentAccordDTO);
        return ResponseEntity.created(new URI("/api/document-accords/" + documentAccordDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, documentAccordDTO.getId().toString()))
            .body(documentAccordDTO);
    }

    /**
     * {@code PUT  /document-accords/:id} : Updates an existing documentAccord.
     *
     * @param id the id of the documentAccordDTO to save.
     * @param documentAccordDTO the documentAccordDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated documentAccordDTO,
     * or with status {@code 400 (Bad Request)} if the documentAccordDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the documentAccordDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<DocumentAccordDTO> updateDocumentAccord(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody DocumentAccordDTO documentAccordDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update DocumentAccord : {}, {}", id, documentAccordDTO);
        if (documentAccordDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, documentAccordDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!documentAccordRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        documentAccordDTO = documentAccordService.update(documentAccordDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, documentAccordDTO.getId().toString()))
            .body(documentAccordDTO);
    }

    /**
     * {@code PATCH  /document-accords/:id} : Partial updates given fields of an existing documentAccord, field will ignore if it is null
     *
     * @param id the id of the documentAccordDTO to save.
     * @param documentAccordDTO the documentAccordDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated documentAccordDTO,
     * or with status {@code 400 (Bad Request)} if the documentAccordDTO is not valid,
     * or with status {@code 404 (Not Found)} if the documentAccordDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the documentAccordDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<DocumentAccordDTO> partialUpdateDocumentAccord(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody DocumentAccordDTO documentAccordDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partially update DocumentAccord : {}, {}", id, documentAccordDTO);
        if (documentAccordDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, documentAccordDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!documentAccordRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<DocumentAccordDTO> result = documentAccordService.partialUpdate(documentAccordDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, documentAccordDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /document-accords} : get all the Document Accords.
     *
     * @param eagerload flag to eager load entities from relationships (This is applicable for many-to-many).
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Document Accords in body.
     */
    @GetMapping("")
    public List<DocumentAccordDTO> getAllDocumentAccords(
        @RequestParam(name = "eagerload", required = false, defaultValue = "true") boolean eagerload
    ) {
        LOG.debug("REST request to get all DocumentAccords");
        if (eagerload) {
            return documentAccordService.findAllWithEagerRelationships();
        } else {
            return documentAccordService.findAll();
        }
    }

    /**
     * {@code GET  /document-accords/:id} : get the "id" documentAccord.
     *
     * @param id the id of the documentAccordDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the documentAccordDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<DocumentAccordDTO> getDocumentAccord(@PathVariable("id") Long id) {
        LOG.debug("REST request to get DocumentAccord : {}", id);
        Optional<DocumentAccordDTO> documentAccordDTO = documentAccordService.findOne(id);
        return ResponseUtil.wrapOrNotFound(documentAccordDTO);
    }

    /**
     * {@code DELETE  /document-accords/:id} : delete the "id" documentAccord.
     *
     * @param id the id of the documentAccordDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDocumentAccord(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete DocumentAccord : {}", id);
        documentAccordService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
