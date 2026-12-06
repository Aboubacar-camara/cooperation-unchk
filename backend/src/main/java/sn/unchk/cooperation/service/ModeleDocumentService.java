package sn.unchk.cooperation.service;

import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sn.unchk.cooperation.domain.ModeleDocument;
import sn.unchk.cooperation.repository.ModeleDocumentRepository;
import sn.unchk.cooperation.service.dto.ModeleDocumentDTO;
import sn.unchk.cooperation.service.mapper.ModeleDocumentMapper;

/**
 * Service Implementation for managing {@link sn.unchk.cooperation.domain.ModeleDocument}.
 */
@Service
@Transactional
public class ModeleDocumentService {

    private static final Logger LOG = LoggerFactory.getLogger(ModeleDocumentService.class);

    private final ModeleDocumentRepository modeleDocumentRepository;

    private final ModeleDocumentMapper modeleDocumentMapper;

    public ModeleDocumentService(ModeleDocumentRepository modeleDocumentRepository, ModeleDocumentMapper modeleDocumentMapper) {
        this.modeleDocumentRepository = modeleDocumentRepository;
        this.modeleDocumentMapper = modeleDocumentMapper;
    }

    /**
     * Save a modeleDocument.
     *
     * @param modeleDocumentDTO the entity to save.
     * @return the persisted entity.
     */
    public ModeleDocumentDTO save(ModeleDocumentDTO modeleDocumentDTO) {
        LOG.debug("Request to save ModeleDocument : {}", modeleDocumentDTO);
        ModeleDocument modeleDocument = modeleDocumentMapper.toEntity(modeleDocumentDTO);
        modeleDocument = modeleDocumentRepository.save(modeleDocument);
        return modeleDocumentMapper.toDto(modeleDocument);
    }

    /**
     * Update a modeleDocument.
     *
     * @param modeleDocumentDTO the entity to save.
     * @return the persisted entity.
     */
    public ModeleDocumentDTO update(ModeleDocumentDTO modeleDocumentDTO) {
        LOG.debug("Request to update ModeleDocument : {}", modeleDocumentDTO);
        ModeleDocument modeleDocument = modeleDocumentMapper.toEntity(modeleDocumentDTO);
        modeleDocument = modeleDocumentRepository.save(modeleDocument);
        return modeleDocumentMapper.toDto(modeleDocument);
    }

    /**
     * Partially update a modeleDocument.
     *
     * @param modeleDocumentDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<ModeleDocumentDTO> partialUpdate(ModeleDocumentDTO modeleDocumentDTO) {
        LOG.debug("Request to partially update ModeleDocument : {}", modeleDocumentDTO);

        return modeleDocumentRepository
            .findById(modeleDocumentDTO.getId())
            .map(existingModeleDocument -> {
                modeleDocumentMapper.partialUpdate(existingModeleDocument, modeleDocumentDTO);

                return existingModeleDocument;
            })
            .map(modeleDocumentRepository::save)
            .map(modeleDocumentMapper::toDto);
    }

    /**
     * Get all the modeleDocuments.
     *
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public List<ModeleDocumentDTO> findAll() {
        LOG.debug("Request to get all ModeleDocuments");
        return modeleDocumentRepository
            .findAll()
            .stream()
            .map(modeleDocumentMapper::toDto)
            .collect(Collectors.toCollection(LinkedList::new));
    }

    /**
     * Get one modeleDocument by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<ModeleDocumentDTO> findOne(Long id) {
        LOG.debug("Request to get ModeleDocument : {}", id);
        return modeleDocumentRepository.findById(id).map(modeleDocumentMapper::toDto);
    }

    /**
     * Delete the modeleDocument by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete ModeleDocument : {}", id);
        modeleDocumentRepository.deleteById(id);
    }
}
