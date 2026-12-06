package sn.unchk.cooperation.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sn.unchk.cooperation.domain.DemandePartenariat;

/**
 * Accès aux demandes de partenariat reçues depuis le site public.
 */
@Repository
public interface DemandePartenariatRepository extends JpaRepository<DemandePartenariat, Long> {
    /** Toutes les demandes, de la plus récente à la plus ancienne. */
    List<DemandePartenariat> findAllByOrderByDateDemandeDesc();
}
