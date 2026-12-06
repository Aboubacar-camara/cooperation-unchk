package sn.unchk.cooperation.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sn.unchk.cooperation.domain.DemandePartenariat;
import sn.unchk.cooperation.repository.DemandePartenariatRepository;
import sn.unchk.cooperation.service.dto.DemandeRecueDTO;

/**
 * Consultation et traitement des demandes de partenariat reçues depuis le site public.
 * (L'enregistrement d'une nouvelle demande est fait par SitePublicService.)
 */
@Service
@Transactional
public class DemandePartenariatService {

    private final DemandePartenariatRepository demandePartenariatRepository;

    public DemandePartenariatService(DemandePartenariatRepository demandePartenariatRepository) {
        this.demandePartenariatRepository = demandePartenariatRepository;
    }

    /** Toutes les demandes, les plus récentes d'abord. */
    @Transactional(readOnly = true)
    public List<DemandeRecueDTO> lister() {
        return demandePartenariatRepository.findAllByOrderByDateDemandeDesc().stream().map(DemandePartenariatService::versDTO).toList();
    }

    /**
     * Marque une demande comme traitée (ou la remet « à traiter »).
     *
     * @return la demande modifiée, ou une exception si elle n'existe pas.
     */
    public DemandeRecueDTO marquerTraitee(Long id, boolean traitee) {
        DemandePartenariat demande = demandePartenariatRepository
            .findById(id)
            .orElseThrow(() -> new RegleMetierException("Cette demande n'existe pas.", "demandeintrouvable"));
        demande.setTraitee(traitee);
        return versDTO(demandePartenariatRepository.save(demande));
    }

    private static DemandeRecueDTO versDTO(DemandePartenariat d) {
        return new DemandeRecueDTO(d.getId(), d.getEtablissement(), d.getEmail(), d.getProjet(), d.getDateDemande(), d.getTraitee());
    }
}
