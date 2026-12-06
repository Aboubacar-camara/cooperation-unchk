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
import sn.unchk.cooperation.domain.Partenaire;
import sn.unchk.cooperation.repository.PartenaireRepository;
import sn.unchk.cooperation.service.criteria.PartenaireCriteria;
import sn.unchk.cooperation.service.dto.PartenaireDTO;
import sn.unchk.cooperation.service.mapper.PartenaireMapper;
import tech.jhipster.service.QueryService;

/**
 * Service for executing complex queries for {@link Partenaire} entities in the database.
 * The main input is a {@link PartenaireCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link PartenaireDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class PartenaireQueryService extends QueryService<Partenaire> {

    private static final Logger LOG = LoggerFactory.getLogger(PartenaireQueryService.class);

    private final PartenaireRepository partenaireRepository;

    private final PartenaireMapper partenaireMapper;

    public PartenaireQueryService(PartenaireRepository partenaireRepository, PartenaireMapper partenaireMapper) {
        this.partenaireRepository = partenaireRepository;
        this.partenaireMapper = partenaireMapper;
    }

    /**
     * Return a {@link Page} of {@link PartenaireDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<PartenaireDTO> findByCriteria(PartenaireCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<Partenaire> specification = createSpecification(criteria);
        return partenaireRepository.findAll(specification, page).map(partenaireMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(PartenaireCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<Partenaire> specification = createSpecification(criteria);
        return partenaireRepository.count(specification);
    }

    /**
     * Function to convert {@link PartenaireCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<Partenaire> createSpecification(PartenaireCriteria criteria) {
        Specification<Partenaire> specification = Specification.unrestricted();
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = specification.and(
                Specification.allOf(
                    Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : Specification.unrestricted(),
                    buildRangeSpecification(criteria.getId(), Partenaire_.id),
                    buildStringSpecification(criteria.getNom(), Partenaire_.nom),
                    buildStringSpecification(criteria.getSigle(), Partenaire_.sigle),
                    buildSpecification(criteria.getTypeOrganisme(), Partenaire_.typeOrganisme),
                    buildStringSpecification(criteria.getPays(), Partenaire_.pays),
                    buildStringSpecification(criteria.getVille(), Partenaire_.ville),
                    buildSpecification(criteria.getRegion(), Partenaire_.region),
                    buildRangeSpecification(criteria.getLatitude(), Partenaire_.latitude),
                    buildRangeSpecification(criteria.getLongitude(), Partenaire_.longitude),
                    buildStringSpecification(criteria.getSiteWeb(), Partenaire_.siteWeb),
                    buildStringSpecification(criteria.getEmail(), Partenaire_.email),
                    buildSpecification(criteria.getAccordId(), root -> root.join(Partenaire_.accords, JoinType.LEFT).get(Accord_.id))
                )
            );
        }
        return specification;
    }
}
