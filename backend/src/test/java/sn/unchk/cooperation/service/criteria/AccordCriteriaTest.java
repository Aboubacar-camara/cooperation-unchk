package sn.unchk.cooperation.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class AccordCriteriaTest {

    @Test
    void newAccordCriteriaHasAllFiltersNullTest() {
        var accordCriteria = new AccordCriteria();
        assertThat(accordCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void accordCriteriaFluentMethodsCreatesFiltersTest() {
        var accordCriteria = new AccordCriteria();

        setAllFilters(accordCriteria);

        assertThat(accordCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void accordCriteriaCopyCreatesNullFilterTest() {
        var accordCriteria = new AccordCriteria();
        var copy = accordCriteria.copy();

        assertThat(accordCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(copyFiltersAre(copy, (a, b) -> a == null || a instanceof Boolean ? a == b : a != b && a.equals(b))),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(accordCriteria)
        );
    }

    @Test
    void accordCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var accordCriteria = new AccordCriteria();
        setAllFilters(accordCriteria);

        var copy = accordCriteria.copy();

        assertThat(accordCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(copyFiltersAre(copy, (a, b) -> a == null || a instanceof Boolean ? a == b : a != b && a.equals(b))),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(accordCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var accordCriteria = new AccordCriteria();

        assertThat(accordCriteria).hasToString("AccordCriteria{}");
    }

    private static void setAllFilters(AccordCriteria accordCriteria) {
        accordCriteria.id();
        accordCriteria.reference();
        accordCriteria.intitule();
        accordCriteria.type();
        accordCriteria.domaine();
        accordCriteria.dateSignature();
        accordCriteria.dateEntreeVigueur();
        accordCriteria.dateFin();
        accordCriteria.reconduction();
        accordCriteria.statut();
        accordCriteria.visiblePublic();
        accordCriteria.documentId();
        accordCriteria.activiteId();
        accordCriteria.accordParentId();
        accordCriteria.comiteSuiviId();
        accordCriteria.partenaireId();
        accordCriteria.distinct();
    }

    private static Condition<AccordCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getReference()) &&
                condition.apply(criteria.getIntitule()) &&
                condition.apply(criteria.getType()) &&
                condition.apply(criteria.getDomaine()) &&
                condition.apply(criteria.getDateSignature()) &&
                condition.apply(criteria.getDateEntreeVigueur()) &&
                condition.apply(criteria.getDateFin()) &&
                condition.apply(criteria.getReconduction()) &&
                condition.apply(criteria.getStatut()) &&
                condition.apply(criteria.getVisiblePublic()) &&
                condition.apply(criteria.getDocumentId()) &&
                condition.apply(criteria.getActiviteId()) &&
                condition.apply(criteria.getAccordParentId()) &&
                condition.apply(criteria.getComiteSuiviId()) &&
                condition.apply(criteria.getPartenaireId()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<AccordCriteria> copyFiltersAre(AccordCriteria copy, BiFunction<Object, Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId(), copy.getId()) &&
                condition.apply(criteria.getReference(), copy.getReference()) &&
                condition.apply(criteria.getIntitule(), copy.getIntitule()) &&
                condition.apply(criteria.getType(), copy.getType()) &&
                condition.apply(criteria.getDomaine(), copy.getDomaine()) &&
                condition.apply(criteria.getDateSignature(), copy.getDateSignature()) &&
                condition.apply(criteria.getDateEntreeVigueur(), copy.getDateEntreeVigueur()) &&
                condition.apply(criteria.getDateFin(), copy.getDateFin()) &&
                condition.apply(criteria.getReconduction(), copy.getReconduction()) &&
                condition.apply(criteria.getStatut(), copy.getStatut()) &&
                condition.apply(criteria.getVisiblePublic(), copy.getVisiblePublic()) &&
                condition.apply(criteria.getDocumentId(), copy.getDocumentId()) &&
                condition.apply(criteria.getActiviteId(), copy.getActiviteId()) &&
                condition.apply(criteria.getAccordParentId(), copy.getAccordParentId()) &&
                condition.apply(criteria.getComiteSuiviId(), copy.getComiteSuiviId()) &&
                condition.apply(criteria.getPartenaireId(), copy.getPartenaireId()) &&
                condition.apply(criteria.getDistinct(), copy.getDistinct()),
            "every filter matches"
        );
    }
}
