package sn.unchk.cooperation.service;

import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sn.unchk.cooperation.domain.Partenaire;
import sn.unchk.cooperation.repository.AccordRepository;
import sn.unchk.cooperation.repository.PartenaireRepository;
import sn.unchk.cooperation.service.dto.PartenaireDTO;
import sn.unchk.cooperation.service.mapper.PartenaireMapper;

/**
 * Service Implementation for managing {@link sn.unchk.cooperation.domain.Partenaire}.
 */
@Service
@Transactional
public class PartenaireService {

    private static final Logger LOG = LoggerFactory.getLogger(PartenaireService.class);

    private final PartenaireRepository partenaireRepository;

    private final PartenaireMapper partenaireMapper;

    private final AccordRepository accordRepository;

    public PartenaireService(
        PartenaireRepository partenaireRepository,
        PartenaireMapper partenaireMapper,
        AccordRepository accordRepository
    ) {
        this.partenaireRepository = partenaireRepository;
        this.partenaireMapper = partenaireMapper;
        this.accordRepository = accordRepository;
    }

    /**
     * Save a partenaire.
     *
     * @param partenaireDTO the entity to save.
     * @return the persisted entity.
     */
    public PartenaireDTO save(PartenaireDTO partenaireDTO) {
        LOG.debug("Request to save Partenaire : {}", partenaireDTO);
        Partenaire partenaire = partenaireMapper.toEntity(partenaireDTO);
        partenaire = partenaireRepository.save(partenaire);
        return partenaireMapper.toDto(partenaire);
    }

    /**
     * Update a partenaire.
     *
     * @param partenaireDTO the entity to save.
     * @return the persisted entity.
     */
    public PartenaireDTO update(PartenaireDTO partenaireDTO) {
        LOG.debug("Request to update Partenaire : {}", partenaireDTO);
        Partenaire partenaire = partenaireMapper.toEntity(partenaireDTO);
        partenaire = partenaireRepository.save(partenaire);
        return partenaireMapper.toDto(partenaire);
    }

    /**
     * Partially update a partenaire.
     *
     * @param partenaireDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<PartenaireDTO> partialUpdate(PartenaireDTO partenaireDTO) {
        LOG.debug("Request to partially update Partenaire : {}", partenaireDTO);

        return partenaireRepository
            .findById(partenaireDTO.getId())
            .map(existingPartenaire -> {
                partenaireMapper.partialUpdate(existingPartenaire, partenaireDTO);

                return existingPartenaire;
            })
            .map(partenaireRepository::save)
            .map(partenaireMapper::toDto);
    }

    /**
     * Get one partenaire by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<PartenaireDTO> findOne(Long id) {
        LOG.debug("Request to get Partenaire : {}", id);
        return partenaireRepository.findById(id).map(partenaireMapper::toDto);
    }

    /**
     * Delete the partenaire by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete Partenaire : {}", id);
        // Règle métier : un partenaire qui a signé des accords ne peut pas être supprimé
        // (sinon ses accords perdraient leur partenaire). Réponse 400 avec un message clair.
        if (accordRepository.existsByPartenaireId(id)) {
            throw new RegleMetierException(
                "Ce partenaire a des accords : il ne peut pas être supprimé.",
                "partenaireavecaccords"
            );
        }
        partenaireRepository.deleteById(id);
    }
}
