package sn.unchk.cooperation.service;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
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
        appliquerReglesMetier(accordDTO);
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
        appliquerReglesMetier(accordDTO);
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
                // Les règles métier s'appliquent à l'accord complet obtenu après la mise à jour partielle
                AccordDTO accordComplet = accordMapper.toDto(existingAccord);
                appliquerReglesMetier(accordComplet);
                existingAccord.setStatut(accordComplet.getStatut());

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

    // -------------------------------------------------------------------------
    // Logique métier ajoutée (règles de gestion des accords)
    // -------------------------------------------------------------------------

    /**
     * Applique les règles métier avant tout enregistrement d'un accord :
     * validations (dates, avenant, référence unique) puis calcul automatique du statut.
     *
     * @param accordDTO l'accord à enregistrer (son statut est mis à jour)
     * @throws RegleMetierException si une règle n'est pas respectée
     */
    private void appliquerReglesMetier(AccordDTO accordDTO) {
        AccordRegles.valider(accordDTO);
        verifierReferenceUnique(accordDTO);
        accordDTO.setStatut(AccordRegles.calculerStatut(accordDTO.getStatut(), accordDTO.getDateFin(), LocalDate.now()));
    }

    /** Deux accords ne peuvent pas avoir la même référence (ex. : AC-2024-017). */
    private void verifierReferenceUnique(AccordDTO accordDTO) {
        String reference = accordDTO.getReference();
        if (reference == null) {
            return;
        }
        boolean dejaUtilisee = accordDTO.getId() == null
            ? accordRepository.existsByReferenceIgnoreCase(reference)
            : accordRepository.existsByReferenceIgnoreCaseAndIdNot(reference, accordDTO.getId());
        if (dejaUtilisee) {
            throw new RegleMetierException("La référence « " + reference + " » est déjà utilisée par un autre accord.", "referenceexiste");
        }
    }

    /**
     * Recalcule le statut de tous les accords (le temps passe : un accord ACTIF peut devenir
     * « échéance proche » puis « expiré » sans être modifié).
     * <p>
     * Exécuté au démarrage de l'application, puis chaque nuit à 1 h du matin.
     *
     * @return le nombre d'accords dont le statut a changé
     */
    @EventListener(ApplicationReadyEvent.class)
    @Scheduled(cron = "0 0 1 * * *")
    public int mettreAJourStatuts() {
        LocalDate aujourdhui = LocalDate.now();
        int nbModifies = 0;
        for (Accord accord : accordRepository.findAll()) {
            var nouveauStatut = AccordRegles.calculerStatut(accord.getStatut(), accord.getDateFin(), aujourdhui);
            if (nouveauStatut != accord.getStatut()) {
                accord.setStatut(nouveauStatut);
                nbModifies++;
            }
        }
        // Les entités modifiées sont enregistrées automatiquement à la fin de la transaction
        LOG.info("Statuts des accords recalculés : {} modification(s)", nbModifies);
        return nbModifies;
    }
}
