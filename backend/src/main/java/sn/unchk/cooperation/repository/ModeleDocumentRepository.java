package sn.unchk.cooperation.repository;

import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;
import sn.unchk.cooperation.domain.ModeleDocument;

/**
 * Spring Data JPA repository for the ModeleDocument entity.
 */
@SuppressWarnings("unused")
@Repository
public interface ModeleDocumentRepository extends JpaRepository<ModeleDocument, Long> {
    /** Modèles publiés (visibles sur le site public), triés par titre. */
    List<ModeleDocument> findAllByPublieTrueOrderByTitreAsc();
}
