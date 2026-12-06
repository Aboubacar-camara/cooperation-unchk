package sn.unchk.cooperation.service;

import jakarta.persistence.criteria.JoinType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sn.unchk.cooperation.domain.*; // for static metamodels
import sn.unchk.cooperation.domain.Accord;
import sn.unchk.cooperation.repository.AccordRepository;
import sn.unchk.cooperation.service.criteria.AccordCriteria;
import sn.unchk.cooperation.service.dto.AccordDTO;
import sn.unchk.cooperation.service.mapper.AccordMapper;
import tech.jhipster.service.QueryService;
import tech.jhipster.service.filter.StringFilter;

/**
 * Service for executing complex queries for {@link Accord} entities in the database.
 * The main input is a {@link AccordCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link AccordDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class AccordQueryService extends QueryService<Accord> {

    private static final Logger LOG = LoggerFactory.getLogger(AccordQueryService.class);

    private final AccordRepository accordRepository;

    private final AccordMapper accordMapper;

    public AccordQueryService(AccordRepository accordRepository, AccordMapper accordMapper) {
        this.accordRepository = accordRepository;
        this.accordMapper = accordMapper;
    }

    /**
     * Return a {@link Page} of {@link AccordDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<AccordDTO> findByCriteria(AccordCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<Accord> specification = createSpecification(criteria);
        return accordRepository.findAll(specification, page).map(accordMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(AccordCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<Accord> specification = createSpecification(criteria);
        return accordRepository.count(specification);
    }

    /**
     * Function to convert {@link AccordCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<Accord> createSpecification(AccordCriteria criteria) {
        Specification<Accord> specification = Specification.unrestricted();
        specification = specification.and((root, query, builder) -> {
            if (Long.class != query.getResultType()) {
                root.fetch(Accord_.accordParent, JoinType.LEFT);
                root.fetch(Accord_.partenaire, JoinType.LEFT);
            }
            return null;
        });
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = specification.and(
                Specification.allOf(
                    Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : Specification.unrestricted(),
                    buildRangeSpecification(criteria.getId(), Accord_.id),
                    buildStringSpecification(criteria.getReference(), Accord_.reference),
                    buildStringSpecification(criteria.getIntitule(), Accord_.intitule),
                    buildSpecification(criteria.getType(), Accord_.type),
                    buildSpecification(criteria.getDomaine(), Accord_.domaine),
                    buildRangeSpecification(criteria.getDateSignature(), Accord_.dateSignature),
                    buildRangeSpecification(criteria.getDateEntreeVigueur(), Accord_.dateEntreeVigueur),
                    buildRangeSpecification(criteria.getDateFin(), Accord_.dateFin),
                    buildSpecification(criteria.getReconduction(), Accord_.reconduction),
                    buildSpecification(criteria.getStatut(), Accord_.statut),
                    buildSpecification(criteria.getVisiblePublic(), Accord_.visiblePublic),
                    buildSpecification(criteria.getDocumentId(), root ->
                        root.join(Accord_.documents, JoinType.LEFT).get(DocumentAccord_.id)
                    ),
                    buildSpecification(criteria.getActiviteId(), root -> root.join(Accord_.activites, JoinType.LEFT).get(Activite_.id)),
                    buildSpecification(criteria.getAccordParentId(), root ->
                        root.join(Accord_.accordParent, JoinType.LEFT).get(Accord_.id)
                    ),
                    buildSpecification(criteria.getComiteSuiviId(), root ->
                        root.join(Accord_.comiteSuivi, JoinType.LEFT).get(ComiteSuivi_.id)
                    ),
                    buildSpecification(criteria.getPartenaireId(), root -> root.join(Accord_.partenaire, JoinType.LEFT).get(Partenaire_.id)),
                    // --- Filtres ajoutés (recherche multicritère) ---
                    buildSpecification(criteria.getRegion(), root -> root.join(Accord_.partenaire, JoinType.LEFT).get(Partenaire_.region)),
                    rechercheParMotCle(criteria.getRecherche())
                )
            );
        }
        return specification;
    }

    /**
     * Filtre « mot-clé » : l'accord est retenu si le texte apparaît (sans tenir compte des majuscules)
     * dans son intitulé, sa référence, le nom ou le pays de son partenaire.
     * Les filtres JHipster se combinent avec « ET » ; ici on a besoin d'un « OU » entre plusieurs champs.
     */
    private Specification<Accord> rechercheParMotCle(StringFilter recherche) {
        if (recherche == null || recherche.getContains() == null || recherche.getContains().isBlank()) {
            return Specification.unrestricted();
        }
        String motif = "%" + recherche.getContains().trim().toLowerCase() + "%";
        return (root, query, builder) -> {
            var partenaire = root.join(Accord_.partenaire, JoinType.LEFT);
            return builder.or(
                builder.like(builder.lower(root.get(Accord_.intitule)), motif),
                builder.like(builder.lower(root.get(Accord_.reference)), motif),
                builder.like(builder.lower(partenaire.get(Partenaire_.nom)), motif),
                builder.like(builder.lower(partenaire.get(Partenaire_.pays)), motif),
                builder.like(builder.lower(partenaire.get(Partenaire_.ville)), motif)
            );
        };
    }
}
