package sn.unchk.cooperation.service;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sn.unchk.cooperation.domain.Accord;
import sn.unchk.cooperation.domain.Activite;
import sn.unchk.cooperation.domain.ComiteSuivi;
import sn.unchk.cooperation.domain.DocumentAccord;
import sn.unchk.cooperation.domain.MembreComite;
import sn.unchk.cooperation.domain.enumeration.Reconduction;
import sn.unchk.cooperation.domain.enumeration.RoleComite;
import sn.unchk.cooperation.domain.enumeration.StatutAccord;
import sn.unchk.cooperation.domain.enumeration.StatutActivite;
import sn.unchk.cooperation.domain.enumeration.TypeDocument;
import sn.unchk.cooperation.repository.AccordRepository;
import sn.unchk.cooperation.repository.ActiviteRepository;
import sn.unchk.cooperation.repository.ComiteSuiviRepository;
import sn.unchk.cooperation.repository.DocumentAccordRepository;
import sn.unchk.cooperation.repository.MembreComiteRepository;
import sn.unchk.cooperation.service.dto.AccordDTO;
import sn.unchk.cooperation.service.dto.ActiviteDTO;
import sn.unchk.cooperation.service.dto.FicheAccordDTO;
import sn.unchk.cooperation.service.dto.FormulaireAccordDTO;
import sn.unchk.cooperation.service.dto.MembreComiteDTO;
import sn.unchk.cooperation.service.dto.PartenaireDTO;
import sn.unchk.cooperation.service.mapper.AccordMapper;
import sn.unchk.cooperation.service.mapper.ActiviteMapper;
import sn.unchk.cooperation.service.mapper.ComiteSuiviMapper;
import sn.unchk.cooperation.service.mapper.MembreComiteMapper;
import sn.unchk.cooperation.service.mapper.PartenaireMapper;

/**
 * Service des écrans « fiche accord » (maquette 04) et « nouvel accord / modification » (maquette 05).
 * Il regroupe en une seule opération ce qui concerne un accord et ses éléments liés
 * (partenaire, version scannée, comité de suivi, activités, avenants).
 */
@Service
@Transactional
public class FicheAccordService {

    /** Taille maximale de la version scannée : 10 Mo (maquette 05). */
    static final long TAILLE_MAX_SCAN = 10L * 1024 * 1024;

    /** Types de fichiers acceptés pour la version scannée : PDF, JPG, PNG. */
    static final Set<String> TYPES_SCAN = Set.of("application/pdf", "image/jpeg", "image/png");

    private final AccordRepository accordRepository;
    private final ActiviteRepository activiteRepository;
    private final DocumentAccordRepository documentAccordRepository;
    private final ComiteSuiviRepository comiteSuiviRepository;
    private final MembreComiteRepository membreComiteRepository;
    private final AccordService accordService;
    private final PartenaireService partenaireService;
    private final AccordMapper accordMapper;
    private final PartenaireMapper partenaireMapper;
    private final ActiviteMapper activiteMapper;
    private final ComiteSuiviMapper comiteSuiviMapper;
    private final MembreComiteMapper membreComiteMapper;
    private final Validator validator;

    public FicheAccordService(
        AccordRepository accordRepository,
        ActiviteRepository activiteRepository,
        DocumentAccordRepository documentAccordRepository,
        ComiteSuiviRepository comiteSuiviRepository,
        MembreComiteRepository membreComiteRepository,
        AccordService accordService,
        PartenaireService partenaireService,
        AccordMapper accordMapper,
        PartenaireMapper partenaireMapper,
        ActiviteMapper activiteMapper,
        ComiteSuiviMapper comiteSuiviMapper,
        MembreComiteMapper membreComiteMapper,
        Validator validator
    ) {
        this.accordRepository = accordRepository;
        this.activiteRepository = activiteRepository;
        this.documentAccordRepository = documentAccordRepository;
        this.comiteSuiviRepository = comiteSuiviRepository;
        this.membreComiteRepository = membreComiteRepository;
        this.accordService = accordService;
        this.partenaireService = partenaireService;
        this.accordMapper = accordMapper;
        this.partenaireMapper = partenaireMapper;
        this.activiteMapper = activiteMapper;
        this.comiteSuiviMapper = comiteSuiviMapper;
        this.membreComiteMapper = membreComiteMapper;
        this.validator = validator;
    }

    // =========================================================================
    // Lecture : fiche d'un accord
    // =========================================================================

    @Transactional(readOnly = true)
    public Optional<FicheAccordDTO> fiche(Long id) {
        return accordRepository.findOneWithEagerRelationships(id).map(this::construireFiche);
    }

    private FicheAccordDTO construireFiche(Accord accord) {
        Long joursRestants = accord.getDateFin() == null ? null : ChronoUnit.DAYS.between(LocalDate.now(), accord.getDateFin());

        // Activités programmées d'abord (de la plus proche à la plus lointaine), puis les autres (plus récentes d'abord)
        List<Activite> activites = new ArrayList<>(activiteRepository.findByAccordId(accord.getId()));
        activites.sort(
            Comparator.comparing((Activite a) -> a.getStatut() != StatutActivite.PROGRAMMEE).thenComparing((a1, a2) ->
                a1.getStatut() == StatutActivite.PROGRAMMEE
                    ? a1.getDatePrevue().compareTo(a2.getDatePrevue())
                    : dateActivite(a2).compareTo(dateActivite(a1))
            )
        );
        List<ActiviteDTO> activitesDto = activites.stream().map(activiteMapper::toDto).toList();

        List<FicheAccordDTO.DocumentResume> documents = documentAccordRepository
            .findByAccordId(accord.getId())
            .stream()
            .map(d ->
                new FicheAccordDTO.DocumentResume(
                    d.getId(),
                    d.getNomFichier(),
                    d.getTypeDocument(),
                    d.getFichierContentType(),
                    d.getFichier() == null ? 0 : d.getFichier().length
                )
            )
            .toList();

        Optional<ComiteSuivi> comite = comiteSuiviRepository.findByAccordId(accord.getId());
        List<MembreComiteDTO> membres = comite
            .map(c ->
                membreComiteRepository
                    .findByComiteId(c.getId())
                    .stream()
                    .sorted(Comparator.comparing(MembreComite::getRole))
                    .map(membreComiteMapper::toDto)
                    .toList()
            )
            .orElse(List.of());

        List<FicheAccordDTO.AvenantResume> avenants = accordRepository
            .findByAccordParentIdOrderByDateSignatureAsc(accord.getId())
            .stream()
            .map(a ->
                new FicheAccordDTO.AvenantResume(
                    a.getId(),
                    a.getReference(),
                    a.getIntitule(),
                    a.getDateSignature(),
                    documentAccordRepository.existsByAccordId(a.getId())
                )
            )
            .toList();

        return new FicheAccordDTO(
            accordMapper.toDto(accord),
            partenaireMapper.toDto(accord.getPartenaire()),
            joursRestants,
            activitesDto,
            documents,
            comite.map(comiteSuiviMapper::toDto).orElse(null),
            membres,
            avenants
        );
    }

    /** Document à télécharger (contenu compris). */
    @Transactional(readOnly = true)
    public Optional<DocumentAccord> document(Long id) {
        return documentAccordRepository.findById(id);
    }

    // =========================================================================
    // Référence automatique : AC-<année>-<numéro sur 3 chiffres>
    // =========================================================================

    /** Prochaine référence libre pour l'année en cours, par exemple « AC-2026-032 ». */
    @Transactional(readOnly = true)
    public String prochaineReference() {
        String prefixe = "AC-" + LocalDate.now().getYear() + "-";
        int plusGrand = 0;
        for (String reference : accordRepository.findReferencesCommencantPar(prefixe)) {
            try {
                plusGrand = Math.max(plusGrand, Integer.parseInt(reference.substring(prefixe.length())));
            } catch (NumberFormatException e) {
                // référence saisie à la main dans un autre format : on l'ignore
            }
        }
        return prefixe + "%03d".formatted(plusGrand + 1);
    }

    // =========================================================================
    // Écriture : enregistrement du formulaire complet (tout ou rien)
    // =========================================================================

    /**
     * Crée (id null) ou modifie un accord avec son partenaire, sa version scannée et son comité de suivi.
     * Grâce à @Transactional, si une étape échoue (règle métier non respectée...), rien n'est enregistré.
     *
     * @return l'identifiant de l'accord
     */
    public Long enregistrer(Long id, FormulaireAccordDTO formulaire) {
        AccordDTO accord = formulaire.accord();
        if (accord == null) {
            throw new RegleMetierException("Les informations de l'accord sont manquantes.", "accordabsent");
        }

        // 1. Partenaire : nouveau (créé ici) ou existant (déjà choisi dans le formulaire)
        if (formulaire.nouveauPartenaire() != null) {
            PartenaireDTO nouveau = formulaire.nouveauPartenaire();
            verifierContraintes(nouveau);
            accord.setPartenaire(partenaireService.save(nouveau));
        } else if (accord.getPartenaire() == null || accord.getPartenaire().getId() == null) {
            throw new RegleMetierException("Choisissez un partenaire existant ou saisissez un nouveau partenaire.", "partenaireabsent");
        }

        // 2. Référence : générée à la création, inchangée lors d'une modification
        if (id == null) {
            accord.setId(null);
            accord.setReference(prochaineReference());
        } else {
            Accord existant = accordRepository
                .findById(id)
                .orElseThrow(() -> new RegleMetierException("Cet accord n'existe pas.", "accordintrouvable"));
            accord.setId(id);
            accord.setReference(existant.getReference());
        }

        // 3. Statut : un brouillon reste « En négociation » ; sinon il est calculé d'après la date de fin
        if (!formulaire.brouillon() && accord.getDateFin() == null) {
            throw new RegleMetierException("La date de fin est obligatoire pour enregistrer l'accord.", "datefinobligatoire");
        }
        accord.setStatut(formulaire.brouillon() ? StatutAccord.EN_NEGOCIATION : StatutAccord.ACTIF);
        if (accord.getReconduction() == null) {
            accord.setReconduction(Reconduction.AUCUNE);
        }
        if (accord.getVisiblePublic() == null) {
            accord.setVisiblePublic(false);
        }

        // 4. Enregistrement de l'accord : AccordService applique les règles métier (dates, avenant, référence unique)
        verifierContraintes(accord);
        AccordDTO enregistre = id == null ? accordService.save(accord) : accordService.update(accord);
        Accord entite = accordRepository.getReferenceById(enregistre.getId());

        // 5. Version scannée (facultative) : remplace l'ancienne version signée
        if (formulaire.scan() != null) {
            enregistrerScan(entite, formulaire.scan());
        }

        // 6. Comité de suivi
        enregistrerComite(entite, enregistre.getIntitule(), formulaire.membres() == null ? List.of() : formulaire.membres());

        return enregistre.getId();
    }

    private void enregistrerScan(Accord accord, FormulaireAccordDTO.Fichier scan) {
        if (scan.fichier() == null || scan.fichier().length == 0) {
            throw new RegleMetierException("Le fichier de la version scannée est vide.", "scanvide");
        }
        if (scan.fichier().length > TAILLE_MAX_SCAN) {
            throw new RegleMetierException("La version scannée ne doit pas dépasser 10 Mo.", "scantroplourd");
        }
        if (!TYPES_SCAN.contains(scan.fichierContentType())) {
            throw new RegleMetierException("La version scannée doit être un fichier PDF, JPG ou PNG.", "scanformat");
        }
        // On remplace l'éventuelle version signée précédente
        documentAccordRepository
            .findByAccordId(accord.getId())
            .stream()
            .filter(d -> d.getTypeDocument() == TypeDocument.VERSION_SIGNEE)
            .forEach(documentAccordRepository::delete);

        DocumentAccord document = new DocumentAccord()
            .nomFichier(scan.nomFichier() == null || scan.nomFichier().isBlank() ? "version-signee" : scan.nomFichier())
            .typeDocument(TypeDocument.VERSION_SIGNEE)
            .fichier(scan.fichier())
            .fichierContentType(scan.fichierContentType())
            .accord(accord);
        documentAccordRepository.save(document);
    }

    private void enregistrerComite(Accord accord, String intitule, List<FormulaireAccordDTO.Membre> membres) {
        // On ignore les lignes laissées vides dans le formulaire
        List<FormulaireAccordDTO.Membre> membresRemplis = membres
            .stream()
            .filter(m -> m.nomComplet() != null && !m.nomComplet().isBlank())
            .toList();

        Optional<ComiteSuivi> comiteExistant = comiteSuiviRepository.findByAccordId(accord.getId());
        if (membresRemplis.isEmpty() && comiteExistant.isEmpty()) {
            return; // pas de comité à créer
        }
        if (!membresRemplis.isEmpty() && membresRemplis.stream().noneMatch(m -> m.role() == RoleComite.PRESIDENT)) {
            throw new RegleMetierException("Le comité de suivi doit avoir au moins un président.", "comitesanspresident");
        }

        ComiteSuivi comite = comiteExistant.orElseGet(() -> {
            ComiteSuivi nouveau = new ComiteSuivi();
            nouveau.setNom(tronquer("Comité de suivi – " + intitule, 200));
            nouveau.setDateCreation(LocalDate.now());
            nouveau.setAccord(accord);
            return comiteSuiviRepository.save(nouveau);
        });

        // Synchronisation : on supprime les membres retirés, on met à jour ou on ajoute les autres
        Set<Long> idsConserves = new HashSet<>();
        for (FormulaireAccordDTO.Membre m : membresRemplis) {
            if (m.role() == null || m.etablissement() == null) {
                throw new RegleMetierException("Indiquez le rôle et l'établissement de chaque membre du comité.", "membreincomplet");
            }
            MembreComite membre = m.id() == null
                ? new MembreComite()
                : membreComiteRepository.findById(m.id()).filter(x -> x.getComite().getId().equals(comite.getId())).orElse(new MembreComite());
            membre
                .nomComplet(tronquer(m.nomComplet().trim(), 150))
                .role(m.role())
                .etablissement(m.etablissement())
                .fonction(m.fonction())
                .email(m.email())
                .comite(comite);
            idsConserves.add(membreComiteRepository.save(membre).getId());
        }
        membreComiteRepository
            .findByComiteId(comite.getId())
            .stream()
            .filter(membre -> !idsConserves.contains(membre.getId()))
            .forEach(membreComiteRepository::delete);
    }

    /** Vérifie les annotations @NotNull, @Size... d'un DTO et renvoie une erreur 400 si besoin. */
    private void verifierContraintes(Object dto) {
        Set<ConstraintViolation<Object>> erreurs = validator.validate(dto);
        if (!erreurs.isEmpty()) {
            throw new ConstraintViolationException(erreurs);
        }
    }

    private static LocalDate dateActivite(Activite activite) {
        return activite.getDateRealisation() != null ? activite.getDateRealisation() : activite.getDatePrevue();
    }

    private static String tronquer(String texte, int longueurMax) {
        return texte.length() <= longueurMax ? texte : texte.substring(0, longueurMax);
    }
}
