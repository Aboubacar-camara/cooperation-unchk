package sn.unchk.cooperation.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static sn.unchk.cooperation.domain.AccordTestSamples.*;
import static sn.unchk.cooperation.domain.ActiviteTestSamples.*;

import org.junit.jupiter.api.Test;
import sn.unchk.cooperation.web.rest.TestUtil;

class ActiviteTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Activite.class);
        Activite activite1 = getActiviteSample1();
        Activite activite2 = new Activite();
        assertThat(activite1).isNotEqualTo(activite2);

        activite2.setId(activite1.getId());
        assertThat(activite1).isEqualTo(activite2);

        activite2 = getActiviteSample2();
        assertThat(activite1).isNotEqualTo(activite2);
    }

    @Test
    void accordTest() {
        Activite activite = getActiviteRandomSampleGenerator();
        Accord accordBack = getAccordRandomSampleGenerator();

        activite.setAccord(accordBack);
        assertThat(activite.getAccord()).isEqualTo(accordBack);

        activite.accord(null);
        assertThat(activite.getAccord()).isNull();
    }
}
