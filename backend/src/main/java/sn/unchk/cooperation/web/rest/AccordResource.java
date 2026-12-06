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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import sn.unchk.cooperation.repository.AccordRepository;
import sn.unchk.cooperation.service.AccordQueryService;
import sn.unchk.cooperation.service.AccordService;
import sn.unchk.cooperation.service.criteria.AccordCriteria;
import sn.unchk.cooperation.service.dto.AccordDTO;
import sn.unchk.cooperation.web.rest.errors.BadRequestAlertException;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.PaginationUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link sn.unchk.cooperation.domain.Accord}.
 */
@RestController
@RequestMapping("/api/accords")
public class AccordResource {

    private static final Logger LOG = LoggerFactory.getLogger(AccordResource.class);

    private static final String ENTITY_NAME = "accord";

    @Value("${jhipster.clientApp.name:cooperation}")
    private String applicationName;

    private final AccordService accordService;

    private final AccordRepository accordRepository;

    private final AccordQueryService accordQueryService;

    public AccordResource(AccordService accordService, AccordRepository accordRepository, AccordQueryService accordQueryService) {
        this.accordService = accordService;
        this.accordRepository = accordRepository;
        this.accordQueryService = accordQueryService;
    }

    /**
     * {@code POST  /accords} : Create a new accord.
     *
     * @param accordDTO the accordDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new accordDTO, or with status {@code 400 (Bad Request)} if the accord already has an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<AccordDTO> createAccord(@Valid @RequestBody AccordDTO accordDTO) throws URISyntaxException {
        LOG.debug("REST request to save Accord : {}", accordDTO);
        if (accordDTO.getId() != null) {
            throw new BadRequestAlertException("A new accord cannot already have an ID", ENTITY_NAME, "idexists");
        }
        accordDTO = accordService.save(accordDTO);
        return ResponseEntity.created(new URI("/api/accords/" + accordDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, accordDTO.getId().toString()))
            .body(accordDTO);
    }

    /**
     * {@code PUT  /accords/:id} : Updates an existing accord.
     *
     * @param id the id of the accordDTO to save.
     * @param accordDTO the accordDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated accordDTO,
     * or with status {@code 400 (Bad Request)} if the accordDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the accordDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<AccordDTO> updateAccord(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody AccordDTO accordDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update Accord : {}, {}", id, accordDTO);
        if (accordDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, accordDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!accordRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        accordDTO = accordService.update(accordDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, accordDTO.getId().toString()))
            .body(accordDTO);
    }

    /**
     * {@code PATCH  /accords/:id} : Partial updates given fields of an existing accord, field will ignore if it is null
     *
     * @param id the id of the accordDTO to save.
     * @param accordDTO the accordDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated accordDTO,
     * or with status {@code 400 (Bad Request)} if the accordDTO is not valid,
     * or with status {@code 404 (Not Found)} if the accordDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the accordDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<AccordDTO> partialUpdateAccord(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody AccordDTO accordDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partially update Accord : {}, {}", id, accordDTO);
        if (accordDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, accordDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!accordRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<AccordDTO> result = accordService.partialUpdate(accordDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, accordDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /accords} : get all the Accords.
     *
     * @param pageable the pagination information.
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Accords in body.
     */
    @GetMapping("")
    public ResponseEntity<List<AccordDTO>> getAllAccords(
        AccordCriteria criteria,
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        LOG.debug("REST request to get Accords by criteria: {}", criteria);

        Page<AccordDTO> page = accordQueryService.findByCriteria(criteria, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /accords/count} : count all the accords.
     *
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the count in body.
     */
    @GetMapping("/count")
    public ResponseEntity<Long> countAccords(AccordCriteria criteria) {
        LOG.debug("REST request to count Accords by criteria: {}", criteria);
        return ResponseEntity.ok().body(accordQueryService.countByCriteria(criteria));
    }

    /**
     * {@code GET  /accords/:id} : get the "id" accord.
     *
     * @param id the id of the accordDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the accordDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<AccordDTO> getAccord(@PathVariable("id") Long id) {
        LOG.debug("REST request to get Accord : {}", id);
        Optional<AccordDTO> accordDTO = accordService.findOne(id);
        return ResponseUtil.wrapOrNotFound(accordDTO);
    }

    /**
     * {@code DELETE  /accords/:id} : delete the "id" accord.
     *
     * @param id the id of the accordDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAccord(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete Accord : {}", id);
        accordService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
