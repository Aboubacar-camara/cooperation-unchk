package sn.unchk.cooperation.service;

import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sn.unchk.cooperation.domain.ComiteSuivi;
import sn.unchk.cooperation.repository.ComiteSuiviRepository;
import sn.unchk.cooperation.service.dto.ComiteSuiviDTO;
import sn.unchk.cooperation.service.mapper.ComiteSuiviMapper;

/**
 * Service Implementation for managing {@link sn.unchk.cooperation.domain.ComiteSuivi}.
 */
@Service
@Transactional
public class ComiteSuiviService {

    private static final Logger LOG = LoggerFactory.getLogger(ComiteSuiviService.class);

    private final ComiteSuiviRepository comiteSuiviRepository;

    private final ComiteSuiviMapper comiteSuiviMapper;

    public ComiteSuiviService(ComiteSuiviRepository comiteSuiviRepository, ComiteSuiviMapper comiteSuiviMapper) {
        this.comiteSuiviRepository = comiteSuiviRepository;
        this.comiteSuiviMapper = comiteSuiviMapper;
    }

    /**
     * Save a comiteSuivi.
     *
     * @param comiteSuiviDTO the entity to save.
     * @return the persisted entity.
     */
    public ComiteSuiviDTO save(ComiteSuiviDTO comiteSuiviDTO) {
        LOG.debug("Request to save ComiteSuivi : {}", comiteSuiviDTO);
        ComiteSuivi comiteSuivi = comiteSuiviMapper.toEntity(comiteSuiviDTO);
        comiteSuivi = comiteSuiviRepository.save(comiteSuivi);
        return comiteSuiviMapper.toDto(comiteSuivi);
    }

    /**
     * Update a comiteSuivi.
     *
     * @param comiteSuiviDTO the entity to save.
     * @return the persisted entity.
     */
    public ComiteSuiviDTO update(ComiteSuiviDTO comiteSuiviDTO) {
        LOG.debug("Request to update ComiteSuivi : {}", comiteSuiviDTO);
        ComiteSuivi comiteSuivi = comiteSuiviMapper.toEntity(comiteSuiviDTO);
        comiteSuivi = comiteSuiviRepository.save(comiteSuivi);
        return comiteSuiviMapper.toDto(comiteSuivi);
    }

    /**
     * Partially update a comiteSuivi.
     *
     * @param comiteSuiviDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<ComiteSuiviDTO> partialUpdate(ComiteSuiviDTO comiteSuiviDTO) {
        LOG.debug("Request to partially update ComiteSuivi : {}", comiteSuiviDTO);

        return comiteSuiviRepository
            .findById(comiteSuiviDTO.getId())
            .map(existingComiteSuivi -> {
                comiteSuiviMapper.partialUpdate(existingComiteSuivi, comiteSuiviDTO);

                return existingComiteSuivi;
            })
            .map(comiteSuiviRepository::save)
            .map(comiteSuiviMapper::toDto);
    }

    /**
     * Get all the comiteSuivis.
     *
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public List<ComiteSuiviDTO> findAll() {
        LOG.debug("Request to get all ComiteSuivis");
        return comiteSuiviRepository.findAll().stream().map(comiteSuiviMapper::toDto).collect(Collectors.toCollection(LinkedList::new));
    }

    /**
     * Get all the comiteSuivis with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    public List<ComiteSuiviDTO> findAllWithEagerRelationships() {
        return comiteSuiviRepository
            .findAllWithEagerRelationships()
            .stream()
            .map(comiteSuiviMapper::toDto)
            .collect(Collectors.toCollection(LinkedList::new));
    }

    /**
     * Get one comiteSuivi by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<ComiteSuiviDTO> findOne(Long id) {
        LOG.debug("Request to get ComiteSuivi : {}", id);
        return comiteSuiviRepository.findOneWithEagerRelationships(id).map(comiteSuiviMapper::toDto);
    }

    /**
     * Delete the comiteSuivi by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete ComiteSuivi : {}", id);
        comiteSuiviRepository.deleteById(id);
    }
}
