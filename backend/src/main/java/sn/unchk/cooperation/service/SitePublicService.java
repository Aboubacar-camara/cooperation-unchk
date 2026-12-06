package sn.unchk.cooperation.service;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sn.unchk.cooperation.domain.Accord;
import sn.unchk.cooperation.domain.DemandePartenariat;
import sn.unchk.cooperation.domain.ModeleDocument;
import sn.unchk.cooperation.domain.Partenaire;
import sn.unchk.cooperation.domain.enumeration.Region;
import sn.unchk.cooperation.repository.AccordRepository;
import sn.unchk.cooperation.repository.DemandePartenariatRepository;
import sn.unchk.cooperation.repository.ModeleDocumentRepository;
import sn.unchk.cooperation.repository.PartenaireRepository;
import sn.unchk.cooperation.service.dto.AccordPublicDTO;
import sn.unchk.cooperation.service.dto.DemandePartenariatDTO;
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
    private final DemandePartenariatRepository demandePartenariatRepository;

    public SitePublicService(
        AccordRepository accordRepository,
        PartenaireRepository partenaireRepository,
        ModeleDocumentRepository modeleDocumentRepository,
        DemandePartenariatRepository demandePartenariatRepository
    ) {
        this.accordRepository = accordRepository;
        this.partenaireRepository = partenaireRepository;
        this.modeleDocumentRepository = modeleDocumentRepository;
        this.demandePartenariatRepository = demandePartenariatRepository;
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
        List<Accord> accords = accordRepository.findAllWithEagerRelationships();
        List<Partenaire> partenaires = partenaireRepository.findAll();
        LocalDate debutAnnee = LocalDate.now().withDayOfYear(1);

        long nbAccordsActifs = accords.stream().filter(a -> AccordRegles.estEnCours(a.getStatut())).count();
        long nbNouveaux = accords.stream().filter(a -> a.getDateSignature() != null && !a.getDateSignature().isBefore(debutAnnee)).count();
        long nbPays = partenaires.stream().map(Partenaire::getPays).distinct().count();

        // Toutes les régions apparaissent, même à 0 (plus simple pour le frontend)
        Map<String, Long> partenairesParRegion = compteurParRegion();
        for (Partenaire partenaire : partenaires) {
            partenairesParRegion.merge(partenaire.getRegion().name(), 1L, Long::sum);
        }
        Map<String, Long> accordsParRegion = compteurParRegion();
        for (Accord accord : accords) {
            if (AccordRegles.estEnCours(accord.getStatut())) {
                accordsParRegion.merge(accord.getPartenaire().getRegion().name(), 1L, Long::sum);
            }
        }

        return new StatistiquesPubliquesDTO(nbAccordsActifs, partenaires.size(), nbPays, nbNouveaux, partenairesParRegion, accordsParRegion);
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
        // Domaines triés du plus fréquent au moins fréquent (le premier est le « domaine principal »)
        Map<String, Long> nbParDomaine = accords.stream().collect(Collectors.groupingBy(a -> a.getDomaine().name(), TreeMap::new, Collectors.counting()));
        List<String> domaines = nbParDomaine
            .entrySet()
            .stream()
            .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
            .map(Map.Entry::getKey)
            .toList();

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
            domaines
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

    /** Compteur initialisé à 0 pour chaque région, dans l'ordre de l'énumération. */
    private static Map<String, Long> compteurParRegion() {
        Map<String, Long> compteur = new LinkedHashMap<>();
        for (Region region : Region.values()) {
            compteur.put(region.name(), 0L);
        }
        return compteur;
    }

    /**
     * Enregistre une demande reçue depuis le formulaire « Devenir partenaire ».
     * Méthode en écriture : on remplace le mode « lecture seule » de la classe.
     */
    @Transactional
    public void enregistrerDemande(DemandePartenariatDTO demande) {
        DemandePartenariat entite = new DemandePartenariat();
        entite.setEtablissement(demande.etablissement().trim());
        entite.setEmail(demande.email().trim());
        entite.setProjet(demande.projet().trim());
        entite.setDateDemande(Instant.now());
        entite.setTraitee(false);
        demandePartenariatRepository.save(entite);
    }

    private long tailleFichier(ModeleDocument modele) {
        return modele.getFichier() == null ? 0 : modele.getFichier().length;
    }
}
