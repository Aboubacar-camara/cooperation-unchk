package sn.unchk.cooperation.service.mapper;

import org.mapstruct.*;
import sn.unchk.cooperation.domain.Accord;
import sn.unchk.cooperation.domain.DocumentAccord;
import sn.unchk.cooperation.service.dto.AccordDTO;
import sn.unchk.cooperation.service.dto.DocumentAccordDTO;

/**
 * Mapper for the entity {@link DocumentAccord} and its DTO {@link DocumentAccordDTO}.
 */
@Mapper(componentModel = "spring")
public interface DocumentAccordMapper extends EntityMapper<DocumentAccordDTO, DocumentAccord> {
    @Mapping(target = "accord", source = "accord", qualifiedByName = "accordReference")
    DocumentAccordDTO toDto(DocumentAccord s);

    @Named("accordReference")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "reference", source = "reference")
    AccordDTO toDtoAccordReference(Accord accord);
}
