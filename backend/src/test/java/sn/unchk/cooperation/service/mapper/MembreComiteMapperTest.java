package sn.unchk.cooperation.service.mapper;

import static sn.unchk.cooperation.domain.MembreComiteAsserts.*;
import static sn.unchk.cooperation.domain.MembreComiteTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MembreComiteMapperTest {

    private MembreComiteMapper membreComiteMapper;

    @BeforeEach
    void setUp() {
        membreComiteMapper = new MembreComiteMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getMembreComiteSample1();
        var actual = membreComiteMapper.toEntity(membreComiteMapper.toDto(expected));
        assertMembreComiteAllPropertiesEquals(expected, actual);
    }
}
