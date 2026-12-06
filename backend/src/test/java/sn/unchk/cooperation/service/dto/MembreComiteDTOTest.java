package sn.unchk.cooperation.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import sn.unchk.cooperation.web.rest.TestUtil;

class MembreComiteDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(MembreComiteDTO.class);
        MembreComiteDTO membreComiteDTO1 = new MembreComiteDTO();
        membreComiteDTO1.setId(1L);
        MembreComiteDTO membreComiteDTO2 = new MembreComiteDTO();
        assertThat(membreComiteDTO1).isNotEqualTo(membreComiteDTO2);
        membreComiteDTO2.setId(membreComiteDTO1.getId());
        assertThat(membreComiteDTO1).isEqualTo(membreComiteDTO2);
        membreComiteDTO2.setId(2L);
        assertThat(membreComiteDTO1).isNotEqualTo(membreComiteDTO2);
        membreComiteDTO1.setId(null);
        assertThat(membreComiteDTO1).isNotEqualTo(membreComiteDTO2);
    }
}
