package sn.unchk.cooperation.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import sn.unchk.cooperation.web.rest.TestUtil;

class AccordDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(AccordDTO.class);
        AccordDTO accordDTO1 = new AccordDTO();
        accordDTO1.setId(1L);
        AccordDTO accordDTO2 = new AccordDTO();
        assertThat(accordDTO1).isNotEqualTo(accordDTO2);
        accordDTO2.setId(accordDTO1.getId());
        assertThat(accordDTO1).isEqualTo(accordDTO2);
        accordDTO2.setId(2L);
        assertThat(accordDTO1).isNotEqualTo(accordDTO2);
        accordDTO1.setId(null);
        assertThat(accordDTO1).isNotEqualTo(accordDTO2);
    }
}
