package sn.unchk.cooperation.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static sn.unchk.cooperation.domain.ModeleDocumentTestSamples.*;

import org.junit.jupiter.api.Test;
import sn.unchk.cooperation.web.rest.TestUtil;

class ModeleDocumentTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(ModeleDocument.class);
        ModeleDocument modeleDocument1 = getModeleDocumentSample1();
        ModeleDocument modeleDocument2 = new ModeleDocument();
        assertThat(modeleDocument1).isNotEqualTo(modeleDocument2);

        modeleDocument2.setId(modeleDocument1.getId());
        assertThat(modeleDocument1).isEqualTo(modeleDocument2);

        modeleDocument2 = getModeleDocumentSample2();
        assertThat(modeleDocument1).isNotEqualTo(modeleDocument2);
    }
}
