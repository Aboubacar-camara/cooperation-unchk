package sn.unchk.cooperation.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sn.unchk.cooperation.domain.DemandePartenariat;

/**
 * Accès aux demandes de partenariat reçues depuis le site public.
 */
@Repository
public interface DemandePartenariatRepository extends JpaRepository<DemandePartenariat, Long> {}
