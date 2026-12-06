package sn.unchk.cooperation.service.mapper;

import org.mapstruct.*;
import sn.unchk.cooperation.domain.Accord;
import sn.unchk.cooperation.domain.ComiteSuivi;
import sn.unchk.cooperation.service.dto.AccordDTO;
import sn.unchk.cooperation.service.dto.ComiteSuiviDTO;

/**
 * Mapper for the entity {@link ComiteSuivi} and its DTO {@link ComiteSuiviDTO}.
 */
@Mapper(componentModel = "spring")
public interface ComiteSuiviMapper extends EntityMapper<ComiteSuiviDTO, ComiteSuivi> {
    @Mapping(target = "accord", source = "accord", qualifiedByName = "accordReference")
    ComiteSuiviDTO toDto(ComiteSuivi s);

    @Named("accordReference")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "reference", source = "reference")
    AccordDTO toDtoAccordReference(Accord accord);
}
