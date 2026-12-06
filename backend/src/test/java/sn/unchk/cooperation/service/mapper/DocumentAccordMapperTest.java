package sn.unchk.cooperation.service.mapper;

import static sn.unchk.cooperation.domain.DocumentAccordAsserts.*;
import static sn.unchk.cooperation.domain.DocumentAccordTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DocumentAccordMapperTest {

    private DocumentAccordMapper documentAccordMapper;

    @BeforeEach
    void setUp() {
        documentAccordMapper = new DocumentAccordMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getDocumentAccordSample1();
        var actual = documentAccordMapper.toEntity(documentAccordMapper.toDto(expected));
        assertDocumentAccordAllPropertiesEquals(expected, actual);
    }
}
