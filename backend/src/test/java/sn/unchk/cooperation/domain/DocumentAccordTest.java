package sn.unchk.cooperation.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static sn.unchk.cooperation.domain.AccordTestSamples.*;
import static sn.unchk.cooperation.domain.DocumentAccordTestSamples.*;

import org.junit.jupiter.api.Test;
import sn.unchk.cooperation.web.rest.TestUtil;

class DocumentAccordTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(DocumentAccord.class);
        DocumentAccord documentAccord1 = getDocumentAccordSample1();
        DocumentAccord documentAccord2 = new DocumentAccord();
        assertThat(documentAccord1).isNotEqualTo(documentAccord2);

        documentAccord2.setId(documentAccord1.getId());
        assertThat(documentAccord1).isEqualTo(documentAccord2);

        documentAccord2 = getDocumentAccordSample2();
        assertThat(documentAccord1).isNotEqualTo(documentAccord2);
    }

    @Test
    void accordTest() {
        DocumentAccord documentAccord = getDocumentAccordRandomSampleGenerator();
        Accord accordBack = getAccordRandomSampleGenerator();

        documentAccord.setAccord(accordBack);
        assertThat(documentAccord.getAccord()).isEqualTo(accordBack);

        documentAccord.accord(null);
        assertThat(documentAccord.getAccord()).isNull();
    }
}
