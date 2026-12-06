package sn.unchk.cooperation.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import sn.unchk.cooperation.web.rest.TestUtil;

class DocumentAccordDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(DocumentAccordDTO.class);
        DocumentAccordDTO documentAccordDTO1 = new DocumentAccordDTO();
        documentAccordDTO1.setId(1L);
        DocumentAccordDTO documentAccordDTO2 = new DocumentAccordDTO();
        assertThat(documentAccordDTO1).isNotEqualTo(documentAccordDTO2);
        documentAccordDTO2.setId(documentAccordDTO1.getId());
        assertThat(documentAccordDTO1).isEqualTo(documentAccordDTO2);
        documentAccordDTO2.setId(2L);
        assertThat(documentAccordDTO1).isNotEqualTo(documentAccordDTO2);
        documentAccordDTO1.setId(null);
        assertThat(documentAccordDTO1).isNotEqualTo(documentAccordDTO2);
    }
}
