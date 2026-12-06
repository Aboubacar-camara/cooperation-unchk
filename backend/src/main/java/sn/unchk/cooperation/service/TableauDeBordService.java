package sn.unchk.cooperation.service;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sn.unchk.cooperation.domain.Accord;
import sn.unchk.cooperation.domain.Activite;
import sn.unchk.cooperation.domain.Partenaire;
import sn.unchk.cooperation.domain.enumeration.Region;
import sn.unchk.cooperation.domain.enumeration.StatutAccord;
import sn.unchk.cooperation.domain.enumeration.TypeAccord;
import sn.unchk.cooperation.repository.AccordRepository;
import sn.unchk.cooperation.repository.ActiviteRepository;
import sn.unchk.cooperation.repository.PartenaireRepository;
import sn.unchk.cooperation.service.dto.TableauDeBordDTO;

/**
 * Calcule les indicateurs du tableau de bord de l'espace gestionnaire (GET /api/dashboard).
 */
@Service
@Transactional(readOnly = true)
public class TableauDeBordService {

    /** Nombre d'activités affichées dans le bloc « Activités récentes ». */
    private static final int NB_ACTIVITES_RECENTES = 5;

    private final AccordRepository accordRepository;
    private final PartenaireRepository partenaireRepository;
    private final ActiviteRepository activiteRepository;

    public TableauDeBordService(
        AccordRepository accordRepository,
        PartenaireRepository partenaireRepository,
        ActiviteRepository activiteRepository
    ) {
        this.accordRepository = accordRepository;
        this.partenaireRepository = partenaireRepository;
        this.activiteRepository = activiteRepository;
    }

    public TableauDeBordDTO calculer() {
        List<Accord> accords = accordRepository.findAllWithEagerRelationships();
        List<Partenaire> partenaires = partenaireRepository.findAll();

        // --- Indicateurs (cartes KPI) ---
        long nbActifs = accords.stream().filter(a -> AccordRegles.estEnCours(a.getStatut())).count();
        long nbEcheanceProche = accords.stream().filter(a -> a.getStatut() == StatutAccord.ECHEANCE_PROCHE).count();
        long nbPays = partenaires.stream().map(Partenaire::getPays).distinct().count();
        long nbPaysAfrique = partenaires
            .stream()
            .filter(p -> p.getRegion() == Region.SENEGAL || p.getRegion() == Region.AFRIQUE)
            .map(Partenaire::getPays)
            .distinct()
            .count();

        // --- Répartitions (toutes les valeurs d'énumération sont présentes, même à 0) ---
        Map<String, Long> parType = new LinkedHashMap<>();
        for (TypeAccord type : TypeAccord.values()) {
            parType.put(type.name(), 0L);
        }
        Map<String, Long> parRegion = new LinkedHashMap<>();
        for (Region region : Region.values()) {
            parRegion.put(region.name(), 0L);
        }
        for (Accord accord : accords) {
            parType.merge(accord.getType().name(), 1L, Long::sum);
            parRegion.merge(accord.getPartenaire().getRegion().name(), 1L, Long::sum);
        }

        // --- Accords arrivant à échéance (moins de 90 jours), le plus urgent en premier ---
        List<TableauDeBordDTO.Echeance> echeances = accords
            .stream()
            .filter(a -> a.getStatut() == StatutAccord.ECHEANCE_PROCHE)
            .sorted(Comparator.comparing(Accord::getDateFin))
            .map(a ->
                new TableauDeBordDTO.Echeance(
                    a.getId(),
                    a.getReference(),
                    a.getIntitule(),
                    a.getPartenaire().getNom(),
                    a.getPartenaire().getPays(),
                    a.getDateFin()
                )
            )
            .toList();

        // --- Activités récentes : les plus récentes d'abord (date de réalisation, sinon date prévue) ---
        List<TableauDeBordDTO.ActiviteRecente> activites = activiteRepository
            .findAllWithEagerRelationships()
            .stream()
            .sorted(Comparator.comparing(TableauDeBordService::dateActivite).reversed())
            .limit(NB_ACTIVITES_RECENTES)
            .map(act ->
                new TableauDeBordDTO.ActiviteRecente(
                    act.getId(),
                    act.getTitre(),
                    act.getStatut(),
                    dateActivite(act),
                    act.getAccord().getId(),
                    act.getAccord().getPartenaire().getNom()
                )
            )
            .toList();

        return new TableauDeBordDTO(
            accords.size(),
            nbActifs,
            partenaires.size(),
            nbPays,
            nbPaysAfrique,
            nbEcheanceProche,
            parType,
            parRegion,
            echeances,
            activites
        );
    }

    /** Date à retenir pour une activité : sa date de réalisation si elle a eu lieu, sinon sa date prévue. */
    private static LocalDate dateActivite(Activite activite) {
        return activite.getDateRealisation() != null ? activite.getDateRealisation() : activite.getDatePrevue();
    }
}
