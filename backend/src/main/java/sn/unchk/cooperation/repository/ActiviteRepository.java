package sn.unchk.cooperation.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import sn.unchk.cooperation.domain.Activite;

/**
 * Spring Data JPA repository for the Activite entity.
 */
@Repository
public interface ActiviteRepository extends JpaRepository<Activite, Long> {
    /** Activités d'un accord (fiche accord). */
    List<Activite> findByAccordId(Long accordId);

    default Optional<Activite> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<Activite> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<Activite> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select activite from Activite activite left join fetch activite.accord",
        countQuery = "select count(activite) from Activite activite"
    )
    Page<Activite> findAllWithToOneRelationships(Pageable pageable);

    @Query("select activite from Activite activite left join fetch activite.accord")
    List<Activite> findAllWithToOneRelationships();

    @Query("select activite from Activite activite left join fetch activite.accord where activite.id =:id")
    Optional<Activite> findOneWithToOneRelationships(@Param("id") Long id);
}
