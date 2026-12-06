package sn.unchk.cooperation.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import sn.unchk.cooperation.domain.Accord;

/**
 * Spring Data JPA repository for the Accord entity.
 */
@Repository
public interface AccordRepository extends JpaRepository<Accord, Long>, JpaSpecificationExecutor<Accord> {
    default Optional<Accord> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<Accord> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<Accord> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select accord from Accord accord left join fetch accord.accordParent left join fetch accord.partenaire",
        countQuery = "select count(accord) from Accord accord"
    )
    Page<Accord> findAllWithToOneRelationships(Pageable pageable);

    @Query("select accord from Accord accord left join fetch accord.accordParent left join fetch accord.partenaire")
    List<Accord> findAllWithToOneRelationships();

    @Query("select accord from Accord accord left join fetch accord.accordParent left join fetch accord.partenaire where accord.id =:id")
    Optional<Accord> findOneWithToOneRelationships(@Param("id") Long id);
}
