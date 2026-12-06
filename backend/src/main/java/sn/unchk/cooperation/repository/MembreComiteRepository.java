package sn.unchk.cooperation.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import sn.unchk.cooperation.domain.MembreComite;

/**
 * Spring Data JPA repository for the MembreComite entity.
 */
@Repository
public interface MembreComiteRepository extends JpaRepository<MembreComite, Long> {
    /** Membres d'un comité de suivi. */
    List<MembreComite> findByComiteId(Long comiteId);

    default Optional<MembreComite> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<MembreComite> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<MembreComite> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select membreComite from MembreComite membreComite left join fetch membreComite.comite",
        countQuery = "select count(membreComite) from MembreComite membreComite"
    )
    Page<MembreComite> findAllWithToOneRelationships(Pageable pageable);

    @Query("select membreComite from MembreComite membreComite left join fetch membreComite.comite")
    List<MembreComite> findAllWithToOneRelationships();

    @Query("select membreComite from MembreComite membreComite left join fetch membreComite.comite where membreComite.id =:id")
    Optional<MembreComite> findOneWithToOneRelationships(@Param("id") Long id);
}
