package sn.unchk.cooperation.service;

import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sn.unchk.cooperation.domain.DocumentAccord;
import sn.unchk.cooperation.repository.DocumentAccordRepository;
import sn.unchk.cooperation.service.dto.DocumentAccordDTO;
import sn.unchk.cooperation.service.mapper.DocumentAccordMapper;

/**
 * Service Implementation for managing {@link sn.unchk.cooperation.domain.DocumentAccord}.
 */
@Service
@Transactional
public class DocumentAccordService {

    private static final Logger LOG = LoggerFactory.getLogger(DocumentAccordService.class);

    private final DocumentAccordRepository documentAccordRepository;

    private final DocumentAccordMapper documentAccordMapper;

    public DocumentAccordService(DocumentAccordRepository documentAccordRepository, DocumentAccordMapper documentAccordMapper) {
        this.documentAccordRepository = documentAccordRepository;
        this.documentAccordMapper = documentAccordMapper;
    }

    /**
     * Save a documentAccord.
     *
     * @param documentAccordDTO the entity to save.
     * @return the persisted entity.
     */
    public DocumentAccordDTO save(DocumentAccordDTO documentAccordDTO) {
        LOG.debug("Request to save DocumentAccord : {}", documentAccordDTO);
        DocumentAccord documentAccord = documentAccordMapper.toEntity(documentAccordDTO);
        documentAccord = documentAccordRepository.save(documentAccord);
        return documentAccordMapper.toDto(documentAccord);
    }

    /**
     * Update a documentAccord.
     *
     * @param documentAccordDTO the entity to save.
     * @return the persisted entity.
     */
    public DocumentAccordDTO update(DocumentAccordDTO documentAccordDTO) {
        LOG.debug("Request to update DocumentAccord : {}", documentAccordDTO);
        DocumentAccord documentAccord = documentAccordMapper.toEntity(documentAccordDTO);
        documentAccord = documentAccordRepository.save(documentAccord);
        return documentAccordMapper.toDto(documentAccord);
    }

    /**
     * Partially update a documentAccord.
     *
     * @param documentAccordDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<DocumentAccordDTO> partialUpdate(DocumentAccordDTO documentAccordDTO) {
        LOG.debug("Request to partially update DocumentAccord : {}", documentAccordDTO);

        return documentAccordRepository
            .findById(documentAccordDTO.getId())
            .map(existingDocumentAccord -> {
                documentAccordMapper.partialUpdate(existingDocumentAccord, documentAccordDTO);

                return existingDocumentAccord;
            })
            .map(documentAccordRepository::save)
            .map(documentAccordMapper::toDto);
    }

    /**
     * Get all the documentAccords.
     *
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public List<DocumentAccordDTO> findAll() {
        LOG.debug("Request to get all DocumentAccords");
        return documentAccordRepository
            .findAll()
            .stream()
            .map(documentAccordMapper::toDto)
            .collect(Collectors.toCollection(LinkedList::new));
    }

    /**
     * Get all the documentAccords with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    public List<DocumentAccordDTO> findAllWithEagerRelationships() {
        return documentAccordRepository
            .findAllWithEagerRelationships()
            .stream()
            .map(documentAccordMapper::toDto)
            .collect(Collectors.toCollection(LinkedList::new));
    }

    /**
     * Get one documentAccord by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<DocumentAccordDTO> findOne(Long id) {
        LOG.debug("Request to get DocumentAccord : {}", id);
        return documentAccordRepository.findOneWithEagerRelationships(id).map(documentAccordMapper::toDto);
    }

    /**
     * Delete the documentAccord by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete DocumentAccord : {}", id);
        documentAccordRepository.deleteById(id);
    }
}
