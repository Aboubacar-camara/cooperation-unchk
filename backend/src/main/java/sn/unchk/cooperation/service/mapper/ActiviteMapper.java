package sn.unchk.cooperation.service.mapper;

import org.mapstruct.*;
import sn.unchk.cooperation.domain.Accord;
import sn.unchk.cooperation.domain.Activite;
import sn.unchk.cooperation.service.dto.AccordDTO;
import sn.unchk.cooperation.service.dto.ActiviteDTO;

/**
 * Mapper for the entity {@link Activite} and its DTO {@link ActiviteDTO}.
 */
@Mapper(componentModel = "spring")
public interface ActiviteMapper extends EntityMapper<ActiviteDTO, Activite> {
    @Mapping(target = "accord", source = "accord", qualifiedByName = "accordReference")
    ActiviteDTO toDto(Activite s);

    @Named("accordReference")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "reference", source = "reference")
    AccordDTO toDtoAccordReference(Accord accord);
}
