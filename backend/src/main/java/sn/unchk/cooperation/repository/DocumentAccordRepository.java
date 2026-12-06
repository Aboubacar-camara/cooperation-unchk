package sn.unchk.cooperation.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import sn.unchk.cooperation.domain.DocumentAccord;

/**
 * Spring Data JPA repository for the DocumentAccord entity.
 */
@Repository
public interface DocumentAccordRepository extends JpaRepository<DocumentAccord, Long> {
    /** Documents d'un accord (fiche accord, remplacement de la version signée). */
    List<DocumentAccord> findByAccordId(Long accordId);

    /** Vrai si l'accord a au moins un document joint (liste des avenants). */
    boolean existsByAccordId(Long accordId);

    default Optional<DocumentAccord> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<DocumentAccord> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<DocumentAccord> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select documentAccord from DocumentAccord documentAccord left join fetch documentAccord.accord",
        countQuery = "select count(documentAccord) from DocumentAccord documentAccord"
    )
    Page<DocumentAccord> findAllWithToOneRelationships(Pageable pageable);

    @Query("select documentAccord from DocumentAccord documentAccord left join fetch documentAccord.accord")
    List<DocumentAccord> findAllWithToOneRelationships();

    @Query("select documentAccord from DocumentAccord documentAccord left join fetch documentAccord.accord where documentAccord.id =:id")
    Optional<DocumentAccord> findOneWithToOneRelationships(@Param("id") Long id);
}
