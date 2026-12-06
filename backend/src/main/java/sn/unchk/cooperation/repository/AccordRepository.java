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
    // --- Requêtes ajoutées pour les règles métier et le site public ---

    /** Vrai si un accord porte déjà cette référence (création). */
    boolean existsByReferenceIgnoreCase(String reference);

    /** Vrai si un AUTRE accord (id différent) porte déjà cette référence (modification). */
    boolean existsByReferenceIgnoreCaseAndIdNot(String reference, Long id);

    /** Vrai si le partenaire a au moins un accord (on ne peut alors pas le supprimer). */
    boolean existsByPartenaireId(Long partenaireId);

    /** Accords publiés sur le site public, du plus récent au plus ancien (partenaire chargé en même temps). */
    @Query(
        "select accord from Accord accord left join fetch accord.partenaire where accord.visiblePublic = true order by accord.dateSignature desc"
    )
    List<Accord> findAccordsPublics();

    /** Avenants d'un accord, du plus ancien au plus récent. */
    List<Accord> findByAccordParentIdOrderByDateSignatureAsc(Long accordParentId);

    /** Références qui commencent par un préfixe (ex. « AC-2026- »), pour générer la suivante. */
    @Query("select accord.reference from Accord accord where accord.reference like concat(:prefixe, '%')")
    List<String> findReferencesCommencantPar(@Param("prefixe") String prefixe);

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
