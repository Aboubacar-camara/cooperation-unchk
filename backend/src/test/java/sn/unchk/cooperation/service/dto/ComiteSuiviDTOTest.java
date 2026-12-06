package sn.unchk.cooperation.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import sn.unchk.cooperation.web.rest.TestUtil;

class ComiteSuiviDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(ComiteSuiviDTO.class);
        ComiteSuiviDTO comiteSuiviDTO1 = new ComiteSuiviDTO();
        comiteSuiviDTO1.setId(1L);
        ComiteSuiviDTO comiteSuiviDTO2 = new ComiteSuiviDTO();
        assertThat(comiteSuiviDTO1).isNotEqualTo(comiteSuiviDTO2);
        comiteSuiviDTO2.setId(comiteSuiviDTO1.getId());
        assertThat(comiteSuiviDTO1).isEqualTo(comiteSuiviDTO2);
        comiteSuiviDTO2.setId(2L);
        assertThat(comiteSuiviDTO1).isNotEqualTo(comiteSuiviDTO2);
        comiteSuiviDTO1.setId(null);
        assertThat(comiteSuiviDTO1).isNotEqualTo(comiteSuiviDTO2);
    }
}
