package sn.unchk.cooperation.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sn.unchk.cooperation.domain.Accord;
import sn.unchk.cooperation.domain.ModeleDocument;
import sn.unchk.cooperation.domain.Partenaire;
import sn.unchk.cooperation.domain.enumeration.Region;
import sn.unchk.cooperation.repository.AccordRepository;
import sn.unchk.cooperation.repository.ModeleDocumentRepository;
import sn.unchk.cooperation.repository.PartenaireRepository;
import sn.unchk.cooperation.service.dto.AccordPublicDTO;
import sn.unchk.cooperation.service.dto.ModelePublicDTO;
import sn.unchk.cooperation.service.dto.PartenairePublicDTO;
import sn.unchk.cooperation.service.dto.StatistiquesPubliquesDTO;

/**
 * Service de lecture des données affichées sur le site public de la coopération.
 * <p>
 * Toutes les méthodes sont en lecture seule. Les volumes de données étant modestes
 * (quelques centaines d'accords au plus), les calculs sont faits simplement en Java.
 */
@Service
@Transactional(readOnly = true)
public class SitePublicService {

    private final AccordRepository accordRepository;
    private final PartenaireRepository partenaireRepository;
    private final ModeleDocumentRepository modeleDocumentRepository;

    public SitePublicService(
        AccordRepository accordRepository,
        PartenaireRepository partenaireRepository,
        ModeleDocumentRepository modeleDocumentRepository
    ) {
        this.accordRepository = accordRepository;
        this.partenaireRepository = partenaireRepository;
        this.modeleDocumentRepository = modeleDocumentRepository;
    }

    /** Liste des partenaires (triés par nom) avec le résumé de leurs accords. */
    public List<PartenairePublicDTO> listerPartenaires() {
        // On charge tous les accords une seule fois, puis on les regroupe par partenaire
        Map<Long, List<Accord>> accordsParPartenaire = accordRepository
            .findAllWithEagerRelationships()
            .stream()
            .collect(Collectors.groupingBy(accord -> accord.getPartenaire().getId()));

        List<PartenairePublicDTO> resultat = new ArrayList<>();
        for (Partenaire partenaire : partenaireRepository.findAll()) {
            List<Accord> accords = accordsParPartenaire.getOrDefault(partenaire.getId(), List.of());
            resultat.add(versPartenairePublic(partenaire, accords));
        }
        resultat.sort(Comparator.comparing(PartenairePublicDTO::nom, String.CASE_INSENSITIVE_ORDER));
        return resultat;
    }

    /** Accords marqués « visibles sur le site public », du plus récent au plus ancien. */
    public List<AccordPublicDTO> listerAccordsPublics() {
        return accordRepository.findAccordsPublics().stream().map(this::versAccordPublic).toList();
    }

    /** Chiffres clés de la page d'accueil. */
    public StatistiquesPubliquesDTO calculerStatistiques() {
        List<Accord> accords = accordRepository.findAll();
        List<Partenaire> partenaires = partenaireRepository.findAll();
        LocalDate debutAnnee = LocalDate.now().withDayOfYear(1);

        long nbAccordsActifs = accords.stream().filter(a -> AccordRegles.estEnCours(a.getStatut())).count();
        long nbNouveaux = accords.stream().filter(a -> a.getDateSignature() != null && !a.getDateSignature().isBefore(debutAnnee)).count();
        long nbPays = partenaires.stream().map(Partenaire::getPays).distinct().count();

        // Toutes les régions apparaissent, même avec 0 partenaire (plus simple pour le frontend)
        Map<String, Long> parRegion = new LinkedHashMap<>();
        for (Region region : Region.values()) {
            parRegion.put(region.name(), 0L);
        }
        for (Partenaire partenaire : partenaires) {
            parRegion.merge(partenaire.getRegion().name(), 1L, Long::sum);
        }

        return new StatistiquesPubliquesDTO(nbAccordsActifs, partenaires.size(), nbPays, nbNouveaux, parRegion);
    }

    /** Modèles de documents publiés (modèle d'accord, d'avenant, liste des conventions...). */
    public List<ModelePublicDTO> listerModeles() {
        return modeleDocumentRepository
            .findAllByPublieTrueOrderByTitreAsc()
            .stream()
            .map(m -> new ModelePublicDTO(m.getId(), m.getTitre(), m.getType(), m.getFichierContentType(), tailleFichier(m)))
            .toList();
    }

    /** Modèle publié à télécharger (vide s'il n'existe pas ou n'est pas publié). */
    public Optional<ModeleDocument> trouverModelePublie(Long id) {
        return modeleDocumentRepository.findById(id).filter(m -> Boolean.TRUE.equals(m.getPublie()));
    }

    // --- Conversions entité → DTO public ---

    private PartenairePublicDTO versPartenairePublic(Partenaire p, List<Accord> accords) {
        long nbActifs = accords.stream().filter(a -> AccordRegles.estEnCours(a.getStatut())).count();
        Integer depuis = accords
            .stream()
            .map(Accord::getDateSignature)
            .filter(d -> d != null)
            .min(Comparator.naturalOrder())
            .map(LocalDate::getYear)
            .orElse(null);
        Set<String> domaines = new TreeSet<>();
        accords.forEach(a -> domaines.add(a.getDomaine().name()));

        return new PartenairePublicDTO(
            p.getId(),
            p.getNom(),
            p.getSigle(),
            p.getTypeOrganisme(),
            p.getPays(),
            p.getVille(),
            p.getRegion(),
            p.getLatitude(),
            p.getLongitude(),
            p.getSiteWeb(),
            nbActifs,
            depuis,
            new ArrayList<>(domaines)
        );
    }

    private AccordPublicDTO versAccordPublic(Accord a) {
        Partenaire p = a.getPartenaire();
        return new AccordPublicDTO(
            a.getId(),
            a.getReference(),
            a.getIntitule(),
            a.getType(),
            a.getDomaine(),
            a.getObjet(),
            a.getDateSignature(),
            a.getDateFin(),
            a.getStatut(),
            p.getId(),
            p.getNom(),
            p.getPays(),
            p.getVille(),
            p.getRegion()
        );
    }

    private long tailleFichier(ModeleDocument modele) {
        return modele.getFichier() == null ? 0 : modele.getFichier().length;
    }
}
