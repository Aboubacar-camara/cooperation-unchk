package sn.unchk.cooperation.service.mapper;

import static sn.unchk.cooperation.domain.ModeleDocumentAsserts.*;
import static sn.unchk.cooperation.domain.ModeleDocumentTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ModeleDocumentMapperTest {

    private ModeleDocumentMapper modeleDocumentMapper;

    @BeforeEach
    void setUp() {
        modeleDocumentMapper = new ModeleDocumentMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getModeleDocumentSample1();
        var actual = modeleDocumentMapper.toEntity(modeleDocumentMapper.toDto(expected));
        assertModeleDocumentAllPropertiesEquals(expected, actual);
    }
}
