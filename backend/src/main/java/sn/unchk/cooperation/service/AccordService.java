package sn.unchk.cooperation.service;

import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sn.unchk.cooperation.domain.Accord;
import sn.unchk.cooperation.repository.AccordRepository;
import sn.unchk.cooperation.service.dto.AccordDTO;
import sn.unchk.cooperation.service.mapper.AccordMapper;

/**
 * Service Implementation for managing {@link sn.unchk.cooperation.domain.Accord}.
 */
@Service
@Transactional
public class AccordService {

    private static final Logger LOG = LoggerFactory.getLogger(AccordService.class);

    private final AccordRepository accordRepository;

    private final AccordMapper accordMapper;

    public AccordService(AccordRepository accordRepository, AccordMapper accordMapper) {
        this.accordRepository = accordRepository;
        this.accordMapper = accordMapper;
    }

    /**
     * Save a accord.
     *
     * @param accordDTO the entity to save.
     * @return the persisted entity.
     */
    public AccordDTO save(AccordDTO accordDTO) {
        LOG.debug("Request to save Accord : {}", accordDTO);
        Accord accord = accordMapper.toEntity(accordDTO);
        accord = accordRepository.save(accord);
        return accordMapper.toDto(accord);
    }

    /**
     * Update a accord.
     *
     * @param accordDTO the entity to save.
     * @return the persisted entity.
     */
    public AccordDTO update(AccordDTO accordDTO) {
        LOG.debug("Request to update Accord : {}", accordDTO);
        Accord accord = accordMapper.toEntity(accordDTO);
        accord = accordRepository.save(accord);
        return accordMapper.toDto(accord);
    }

    /**
     * Partially update a accord.
     *
     * @param accordDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<AccordDTO> partialUpdate(AccordDTO accordDTO) {
        LOG.debug("Request to partially update Accord : {}", accordDTO);

        return accordRepository
            .findById(accordDTO.getId())
            .map(existingAccord -> {
                accordMapper.partialUpdate(existingAccord, accordDTO);

                return existingAccord;
            })
            .map(accordRepository::save)
            .map(accordMapper::toDto);
    }

    /**
     * Get all the accords with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    public Page<AccordDTO> findAllWithEagerRelationships(Pageable pageable) {
        return accordRepository.findAllWithEagerRelationships(pageable).map(accordMapper::toDto);
    }

    /**
     *  Get all the accords where ComiteSuivi is {@code null}.
     *  @return the list of entities.
     */
    @Transactional(readOnly = true)
    public List<AccordDTO> findAllWhereComiteSuiviIsNull() {
        LOG.debug("Request to get all accords where ComiteSuivi is null");
        return StreamSupport.stream(accordRepository.findAll().spliterator(), false)
            .filter(accord -> accord.getComiteSuivi() == null)
            .map(accordMapper::toDto)
            .collect(Collectors.toCollection(LinkedList::new));
    }

    /**
     * Get one accord by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<AccordDTO> findOne(Long id) {
        LOG.debug("Request to get Accord : {}", id);
        return accordRepository.findOneWithEagerRelationships(id).map(accordMapper::toDto);
    }

    /**
     * Delete the accord by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete Accord : {}", id);
        accordRepository.deleteById(id);
    }
}
