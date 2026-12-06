package sn.unchk.cooperation.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static sn.unchk.cooperation.domain.AccordTestSamples.*;
import static sn.unchk.cooperation.domain.ComiteSuiviTestSamples.*;
import static sn.unchk.cooperation.domain.MembreComiteTestSamples.*;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;
import sn.unchk.cooperation.web.rest.TestUtil;

class ComiteSuiviTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(ComiteSuivi.class);
        ComiteSuivi comiteSuivi1 = getComiteSuiviSample1();
        ComiteSuivi comiteSuivi2 = new ComiteSuivi();
        assertThat(comiteSuivi1).isNotEqualTo(comiteSuivi2);

        comiteSuivi2.setId(comiteSuivi1.getId());
        assertThat(comiteSuivi1).isEqualTo(comiteSuivi2);

        comiteSuivi2 = getComiteSuiviSample2();
        assertThat(comiteSuivi1).isNotEqualTo(comiteSuivi2);
    }

    @Test
    void accordTest() {
        ComiteSuivi comiteSuivi = getComiteSuiviRandomSampleGenerator();
        Accord accordBack = getAccordRandomSampleGenerator();

        comiteSuivi.setAccord(accordBack);
        assertThat(comiteSuivi.getAccord()).isEqualTo(accordBack);

        comiteSuivi.accord(null);
        assertThat(comiteSuivi.getAccord()).isNull();
    }

    @Test
    void membreTest() {
        ComiteSuivi comiteSuivi = getComiteSuiviRandomSampleGenerator();
        MembreComite membreComiteBack = getMembreComiteRandomSampleGenerator();

        comiteSuivi.addMembre(membreComiteBack);
        assertThat(comiteSuivi.getMembres()).containsOnly(membreComiteBack);
        assertThat(membreComiteBack.getComite()).isEqualTo(comiteSuivi);

        comiteSuivi.removeMembre(membreComiteBack);
        assertThat(comiteSuivi.getMembres()).doesNotContain(membreComiteBack);
        assertThat(membreComiteBack.getComite()).isNull();

        comiteSuivi.membres(new HashSet<>(Set.of(membreComiteBack)));
        assertThat(comiteSuivi.getMembres()).containsOnly(membreComiteBack);
        assertThat(membreComiteBack.getComite()).isEqualTo(comiteSuivi);

        comiteSuivi.setMembres(new HashSet<>());
        assertThat(comiteSuivi.getMembres()).doesNotContain(membreComiteBack);
        assertThat(membreComiteBack.getComite()).isNull();
    }
}
