package sn.unchk.cooperation.service.mapper;

import static sn.unchk.cooperation.domain.ActiviteAsserts.*;
import static sn.unchk.cooperation.domain.ActiviteTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ActiviteMapperTest {

    private ActiviteMapper activiteMapper;

    @BeforeEach
    void setUp() {
        activiteMapper = new ActiviteMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getActiviteSample1();
        var actual = activiteMapper.toEntity(activiteMapper.toDto(expected));
        assertActiviteAllPropertiesEquals(expected, actual);
    }
}
