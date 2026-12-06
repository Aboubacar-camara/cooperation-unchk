package sn.unchk.cooperation.service.mapper;

import org.mapstruct.*;
import sn.unchk.cooperation.domain.ModeleDocument;
import sn.unchk.cooperation.service.dto.ModeleDocumentDTO;

/**
 * Mapper for the entity {@link ModeleDocument} and its DTO {@link ModeleDocumentDTO}.
 */
@Mapper(componentModel = "spring")
public interface ModeleDocumentMapper extends EntityMapper<ModeleDocumentDTO, ModeleDocument> {}
