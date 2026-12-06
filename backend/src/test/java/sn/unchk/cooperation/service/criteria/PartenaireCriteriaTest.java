package sn.unchk.cooperation.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class PartenaireCriteriaTest {

    @Test
    void newPartenaireCriteriaHasAllFiltersNullTest() {
        var partenaireCriteria = new PartenaireCriteria();
        assertThat(partenaireCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void partenaireCriteriaFluentMethodsCreatesFiltersTest() {
        var partenaireCriteria = new PartenaireCriteria();

        setAllFilters(partenaireCriteria);

        assertThat(partenaireCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void partenaireCriteriaCopyCreatesNullFilterTest() {
        var partenaireCriteria = new PartenaireCriteria();
        var copy = partenaireCriteria.copy();

        assertThat(partenaireCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(copyFiltersAre(copy, (a, b) -> a == null || a instanceof Boolean ? a == b : a != b && a.equals(b))),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(partenaireCriteria)
        );
    }

    @Test
    void partenaireCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var partenaireCriteria = new PartenaireCriteria();
        setAllFilters(partenaireCriteria);

        var copy = partenaireCriteria.copy();

        assertThat(partenaireCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(copyFiltersAre(copy, (a, b) -> a == null || a instanceof Boolean ? a == b : a != b && a.equals(b))),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(partenaireCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var partenaireCriteria = new PartenaireCriteria();

        assertThat(partenaireCriteria).hasToString("PartenaireCriteria{}");
    }

    private static void setAllFilters(PartenaireCriteria partenaireCriteria) {
        partenaireCriteria.id();
        partenaireCriteria.nom();
        partenaireCriteria.sigle();
        partenaireCriteria.typeOrganisme();
        partenaireCriteria.pays();
        partenaireCriteria.ville();
        partenaireCriteria.region();
        partenaireCriteria.latitude();
        partenaireCriteria.longitude();
        partenaireCriteria.siteWeb();
        partenaireCriteria.email();
        partenaireCriteria.accordId();
        partenaireCriteria.distinct();
    }

    private static Condition<PartenaireCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getNom()) &&
                condition.apply(criteria.getSigle()) &&
                condition.apply(criteria.getTypeOrganisme()) &&
                condition.apply(criteria.getPays()) &&
                condition.apply(criteria.getVille()) &&
                condition.apply(criteria.getRegion()) &&
                condition.apply(criteria.getLatitude()) &&
                condition.apply(criteria.getLongitude()) &&
                condition.apply(criteria.getSiteWeb()) &&
                condition.apply(criteria.getEmail()) &&
                condition.apply(criteria.getAccordId()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<PartenaireCriteria> copyFiltersAre(PartenaireCriteria copy, BiFunction<Object, Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId(), copy.getId()) &&
                condition.apply(criteria.getNom(), copy.getNom()) &&
                condition.apply(criteria.getSigle(), copy.getSigle()) &&
                condition.apply(criteria.getTypeOrganisme(), copy.getTypeOrganisme()) &&
                condition.apply(criteria.getPays(), copy.getPays()) &&
                condition.apply(criteria.getVille(), copy.getVille()) &&
                condition.apply(criteria.getRegion(), copy.getRegion()) &&
                condition.apply(criteria.getLatitude(), copy.getLatitude()) &&
                condition.apply(criteria.getLongitude(), copy.getLongitude()) &&
                condition.apply(criteria.getSiteWeb(), copy.getSiteWeb()) &&
                condition.apply(criteria.getEmail(), copy.getEmail()) &&
                condition.apply(criteria.getAccordId(), copy.getAccordId()) &&
                condition.apply(criteria.getDistinct(), copy.getDistinct()),
            "every filter matches"
        );
    }
}
