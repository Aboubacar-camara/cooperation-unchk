package sn.unchk.cooperation.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static sn.unchk.cooperation.domain.AccordTestSamples.*;
import static sn.unchk.cooperation.domain.PartenaireTestSamples.*;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;
import sn.unchk.cooperation.web.rest.TestUtil;

class PartenaireTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Partenaire.class);
        Partenaire partenaire1 = getPartenaireSample1();
        Partenaire partenaire2 = new Partenaire();
        assertThat(partenaire1).isNotEqualTo(partenaire2);

        partenaire2.setId(partenaire1.getId());
        assertThat(partenaire1).isEqualTo(partenaire2);

        partenaire2 = getPartenaireSample2();
        assertThat(partenaire1).isNotEqualTo(partenaire2);
    }

    @Test
    void accordTest() {
        Partenaire partenaire = getPartenaireRandomSampleGenerator();
        Accord accordBack = getAccordRandomSampleGenerator();

        partenaire.addAccord(accordBack);
        assertThat(partenaire.getAccords()).containsOnly(accordBack);
        assertThat(accordBack.getPartenaire()).isEqualTo(partenaire);

        partenaire.removeAccord(accordBack);
        assertThat(partenaire.getAccords()).doesNotContain(accordBack);
        assertThat(accordBack.getPartenaire()).isNull();

        partenaire.accords(new HashSet<>(Set.of(accordBack)));
        assertThat(partenaire.getAccords()).containsOnly(accordBack);
        assertThat(accordBack.getPartenaire()).isEqualTo(partenaire);

        partenaire.setAccords(new HashSet<>());
        assertThat(partenaire.getAccords()).doesNotContain(accordBack);
        assertThat(accordBack.getPartenaire()).isNull();
    }
}
