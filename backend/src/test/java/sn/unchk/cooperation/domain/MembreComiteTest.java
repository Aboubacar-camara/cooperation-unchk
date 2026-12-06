package sn.unchk.cooperation.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static sn.unchk.cooperation.domain.ComiteSuiviTestSamples.*;
import static sn.unchk.cooperation.domain.MembreComiteTestSamples.*;

import org.junit.jupiter.api.Test;
import sn.unchk.cooperation.web.rest.TestUtil;

class MembreComiteTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(MembreComite.class);
        MembreComite membreComite1 = getMembreComiteSample1();
        MembreComite membreComite2 = new MembreComite();
        assertThat(membreComite1).isNotEqualTo(membreComite2);

        membreComite2.setId(membreComite1.getId());
        assertThat(membreComite1).isEqualTo(membreComite2);

        membreComite2 = getMembreComiteSample2();
        assertThat(membreComite1).isNotEqualTo(membreComite2);
    }

    @Test
    void comiteTest() {
        MembreComite membreComite = getMembreComiteRandomSampleGenerator();
        ComiteSuivi comiteSuiviBack = getComiteSuiviRandomSampleGenerator();

        membreComite.setComite(comiteSuiviBack);
        assertThat(membreComite.getComite()).isEqualTo(comiteSuiviBack);

        membreComite.comite(null);
        assertThat(membreComite.getComite()).isNull();
    }
}
