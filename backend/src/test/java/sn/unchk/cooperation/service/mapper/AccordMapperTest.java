package sn.unchk.cooperation.service.mapper;

import static sn.unchk.cooperation.domain.AccordAsserts.*;
import static sn.unchk.cooperation.domain.AccordTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AccordMapperTest {

    private AccordMapper accordMapper;

    @BeforeEach
    void setUp() {
        accordMapper = new AccordMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getAccordSample1();
        var actual = accordMapper.toEntity(accordMapper.toDto(expected));
        assertAccordAllPropertiesEquals(expected, actual);
    }
}
