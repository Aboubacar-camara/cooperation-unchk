package sn.unchk.cooperation.service.mapper;

import org.mapstruct.*;
import sn.unchk.cooperation.domain.Partenaire;
import sn.unchk.cooperation.service.dto.PartenaireDTO;

/**
 * Mapper for the entity {@link Partenaire} and its DTO {@link PartenaireDTO}.
 */
@Mapper(componentModel = "spring")
public interface PartenaireMapper extends EntityMapper<PartenaireDTO, Partenaire> {}
