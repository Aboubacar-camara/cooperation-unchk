package sn.unchk.cooperation.service.mapper;

import org.mapstruct.*;
import sn.unchk.cooperation.domain.ComiteSuivi;
import sn.unchk.cooperation.domain.MembreComite;
import sn.unchk.cooperation.service.dto.ComiteSuiviDTO;
import sn.unchk.cooperation.service.dto.MembreComiteDTO;

/**
 * Mapper for the entity {@link MembreComite} and its DTO {@link MembreComiteDTO}.
 */
@Mapper(componentModel = "spring")
public interface MembreComiteMapper extends EntityMapper<MembreComiteDTO, MembreComite> {
    @Mapping(target = "comite", source = "comite", qualifiedByName = "comiteSuiviNom")
    MembreComiteDTO toDto(MembreComite s);

    @Named("comiteSuiviNom")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "nom", source = "nom")
    ComiteSuiviDTO toDtoComiteSuiviNom(ComiteSuivi comiteSuivi);
}
