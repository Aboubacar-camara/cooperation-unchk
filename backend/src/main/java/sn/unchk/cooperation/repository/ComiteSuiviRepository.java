package sn.unchk.cooperation.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import sn.unchk.cooperation.domain.ComiteSuivi;

/**
 * Spring Data JPA repository for the ComiteSuivi entity.
 */
@Repository
public interface ComiteSuiviRepository extends JpaRepository<ComiteSuivi, Long> {
    /** Comité de suivi d'un accord (au plus un). */
    Optional<ComiteSuivi> findByAccordId(Long accordId);

    default Optional<ComiteSuivi> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<ComiteSuivi> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<ComiteSuivi> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select comiteSuivi from ComiteSuivi comiteSuivi left join fetch comiteSuivi.accord",
        countQuery = "select count(comiteSuivi) from ComiteSuivi comiteSuivi"
    )
    Page<ComiteSuivi> findAllWithToOneRelationships(Pageable pageable);

    @Query("select comiteSuivi from ComiteSuivi comiteSuivi left join fetch comiteSuivi.accord")
    List<ComiteSuivi> findAllWithToOneRelationships();

    @Query("select comiteSuivi from ComiteSuivi comiteSuivi left join fetch comiteSuivi.accord where comiteSuivi.id =:id")
    Optional<ComiteSuivi> findOneWithToOneRelationships(@Param("id") Long id);
}
