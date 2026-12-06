package sn.unchk.cooperation.service.mapper;

import org.mapstruct.*;
import sn.unchk.cooperation.domain.Accord;
import sn.unchk.cooperation.domain.Partenaire;
import sn.unchk.cooperation.service.dto.AccordDTO;
import sn.unchk.cooperation.service.dto.PartenaireDTO;

/**
 * Mapper for the entity {@link Accord} and its DTO {@link AccordDTO}.
 */
@Mapper(componentModel = "spring")
public interface AccordMapper extends EntityMapper<AccordDTO, Accord> {
    @Mapping(target = "accordParent", source = "accordParent", qualifiedByName = "accordReference")
    @Mapping(target = "partenaire", source = "partenaire", qualifiedByName = "partenaireNom")
    AccordDTO toDto(Accord s);

    @Named("accordReference")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "reference", source = "reference")
    AccordDTO toDtoAccordReference(Accord accord);

    @Named("partenaireNom")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "nom", source = "nom")
    PartenaireDTO toDtoPartenaireNom(Partenaire partenaire);
}
