package sn.unchk.cooperation.service;

import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sn.unchk.cooperation.domain.Activite;
import sn.unchk.cooperation.repository.ActiviteRepository;
import sn.unchk.cooperation.service.dto.ActiviteDTO;
import sn.unchk.cooperation.service.mapper.ActiviteMapper;

/**
 * Service Implementation for managing {@link sn.unchk.cooperation.domain.Activite}.
 */
@Service
@Transactional
public class ActiviteService {

    private static final Logger LOG = LoggerFactory.getLogger(ActiviteService.class);

    private final ActiviteRepository activiteRepository;

    private final ActiviteMapper activiteMapper;

    public ActiviteService(ActiviteRepository activiteRepository, ActiviteMapper activiteMapper) {
        this.activiteRepository = activiteRepository;
        this.activiteMapper = activiteMapper;
    }

    /**
     * Save a activite.
     *
     * @param activiteDTO the entity to save.
     * @return the persisted entity.
     */
    public ActiviteDTO save(ActiviteDTO activiteDTO) {
        LOG.debug("Request to save Activite : {}", activiteDTO);
        // Règle métier : une activité réalisée a une date de réalisation
        ActiviteRegles.valider(activiteDTO.getStatut(), activiteDTO.getDateRealisation());
        Activite activite = activiteMapper.toEntity(activiteDTO);
        activite = activiteRepository.save(activite);
        return activiteMapper.toDto(activite);
    }

    /**
     * Update a activite.
     *
     * @param activiteDTO the entity to save.
     * @return the persisted entity.
     */
    public ActiviteDTO update(ActiviteDTO activiteDTO) {
        LOG.debug("Request to update Activite : {}", activiteDTO);
        // Règle métier : une activité réalisée a une date de réalisation
        ActiviteRegles.valider(activiteDTO.getStatut(), activiteDTO.getDateRealisation());
        Activite activite = activiteMapper.toEntity(activiteDTO);
        activite = activiteRepository.save(activite);
        return activiteMapper.toDto(activite);
    }

    /**
     * Partially update a activite.
     *
     * @param activiteDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<ActiviteDTO> partialUpdate(ActiviteDTO activiteDTO) {
        LOG.debug("Request to partially update Activite : {}", activiteDTO);

        return activiteRepository
            .findById(activiteDTO.getId())
            .map(existingActivite -> {
                activiteMapper.partialUpdate(existingActivite, activiteDTO);
                // Règle métier vérifiée sur l'activité complète, après fusion des champs envoyés
                ActiviteRegles.valider(existingActivite.getStatut(), existingActivite.getDateRealisation());
                return existingActivite;
            })
            .map(activiteRepository::save)
            .map(activiteMapper::toDto);
    }

    /**
     * Get all the activites.
     *
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public List<ActiviteDTO> findAll() {
        LOG.debug("Request to get all Activites");
        return activiteRepository.findAll().stream().map(activiteMapper::toDto).collect(Collectors.toCollection(LinkedList::new));
    }

    /**
     * Get all the activites with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    public List<ActiviteDTO> findAllWithEagerRelationships() {
        return activiteRepository
            .findAllWithEagerRelationships()
            .stream()
            .map(activiteMapper::toDto)
            .collect(Collectors.toCollection(LinkedList::new));
    }

    /**
     * Get one activite by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<ActiviteDTO> findOne(Long id) {
        LOG.debug("Request to get Activite : {}", id);
        return activiteRepository.findOneWithEagerRelationships(id).map(activiteMapper::toDto);
    }

    /**
     * Delete the activite by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete Activite : {}", id);
        activiteRepository.deleteById(id);
    }
}
