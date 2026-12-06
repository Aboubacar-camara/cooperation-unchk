package sn.unchk.cooperation.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import sn.unchk.cooperation.web.rest.TestUtil;

class ModeleDocumentDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(ModeleDocumentDTO.class);
        ModeleDocumentDTO modeleDocumentDTO1 = new ModeleDocumentDTO();
        modeleDocumentDTO1.setId(1L);
        ModeleDocumentDTO modeleDocumentDTO2 = new ModeleDocumentDTO();
        assertThat(modeleDocumentDTO1).isNotEqualTo(modeleDocumentDTO2);
        modeleDocumentDTO2.setId(modeleDocumentDTO1.getId());
        assertThat(modeleDocumentDTO1).isEqualTo(modeleDocumentDTO2);
        modeleDocumentDTO2.setId(2L);
        assertThat(modeleDocumentDTO1).isNotEqualTo(modeleDocumentDTO2);
        modeleDocumentDTO1.setId(null);
        assertThat(modeleDocumentDTO1).isNotEqualTo(modeleDocumentDTO2);
    }
}
