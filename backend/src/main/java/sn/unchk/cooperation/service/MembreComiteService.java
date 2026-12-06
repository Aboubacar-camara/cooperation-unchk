package sn.unchk.cooperation.service;

import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sn.unchk.cooperation.domain.MembreComite;
import sn.unchk.cooperation.repository.MembreComiteRepository;
import sn.unchk.cooperation.service.dto.MembreComiteDTO;
import sn.unchk.cooperation.service.mapper.MembreComiteMapper;

/**
 * Service Implementation for managing {@link sn.unchk.cooperation.domain.MembreComite}.
 */
@Service
@Transactional
public class MembreComiteService {

    private static final Logger LOG = LoggerFactory.getLogger(MembreComiteService.class);

    private final MembreComiteRepository membreComiteRepository;

    private final MembreComiteMapper membreComiteMapper;

    public MembreComiteService(MembreComiteRepository membreComiteRepository, MembreComiteMapper membreComiteMapper) {
        this.membreComiteRepository = membreComiteRepository;
        this.membreComiteMapper = membreComiteMapper;
    }

    /**
     * Save a membreComite.
     *
     * @param membreComiteDTO the entity to save.
     * @return the persisted entity.
     */
    public MembreComiteDTO save(MembreComiteDTO membreComiteDTO) {
        LOG.debug("Request to save MembreComite : {}", membreComiteDTO);
        MembreComite membreComite = membreComiteMapper.toEntity(membreComiteDTO);
        membreComite = membreComiteRepository.save(membreComite);
        return membreComiteMapper.toDto(membreComite);
    }

    /**
     * Update a membreComite.
     *
     * @param membreComiteDTO the entity to save.
     * @return the persisted entity.
     */
    public MembreComiteDTO update(MembreComiteDTO membreComiteDTO) {
        LOG.debug("Request to update MembreComite : {}", membreComiteDTO);
        MembreComite membreComite = membreComiteMapper.toEntity(membreComiteDTO);
        membreComite = membreComiteRepository.save(membreComite);
        return membreComiteMapper.toDto(membreComite);
    }

    /**
     * Partially update a membreComite.
     *
     * @param membreComiteDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<MembreComiteDTO> partialUpdate(MembreComiteDTO membreComiteDTO) {
        LOG.debug("Request to partially update MembreComite : {}", membreComiteDTO);

        return membreComiteRepository
            .findById(membreComiteDTO.getId())
            .map(existingMembreComite -> {
                membreComiteMapper.partialUpdate(existingMembreComite, membreComiteDTO);

                return existingMembreComite;
            })
            .map(membreComiteRepository::save)
            .map(membreComiteMapper::toDto);
    }

    /**
     * Get all the membreComites.
     *
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public List<MembreComiteDTO> findAll() {
        LOG.debug("Request to get all MembreComites");
        return membreComiteRepository.findAll().stream().map(membreComiteMapper::toDto).collect(Collectors.toCollection(LinkedList::new));
    }

    /**
     * Get all the membreComites with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    public List<MembreComiteDTO> findAllWithEagerRelationships() {
        return membreComiteRepository
            .findAllWithEagerRelationships()
            .stream()
            .map(membreComiteMapper::toDto)
            .collect(Collectors.toCollection(LinkedList::new));
    }

    /**
     * Get one membreComite by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<MembreComiteDTO> findOne(Long id) {
        LOG.debug("Request to get MembreComite : {}", id);
        return membreComiteRepository.findOneWithEagerRelationships(id).map(membreComiteMapper::toDto);
    }

    /**
     * Delete the membreComite by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete MembreComite : {}", id);
        membreComiteRepository.deleteById(id);
    }
}
