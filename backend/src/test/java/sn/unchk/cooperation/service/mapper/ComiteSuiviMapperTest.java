package sn.unchk.cooperation.service.mapper;

import static sn.unchk.cooperation.domain.ComiteSuiviAsserts.*;
import static sn.unchk.cooperation.domain.ComiteSuiviTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ComiteSuiviMapperTest {

    private ComiteSuiviMapper comiteSuiviMapper;

    @BeforeEach
    void setUp() {
        comiteSuiviMapper = new ComiteSuiviMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getComiteSuiviSample1();
        var actual = comiteSuiviMapper.toEntity(comiteSuiviMapper.toDto(expected));
        assertComiteSuiviAllPropertiesEquals(expected, actual);
    }
}
