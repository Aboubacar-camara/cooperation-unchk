package sn.unchk.cooperation.web.rest;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import jakarta.persistence.EntityManager;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import sn.unchk.cooperation.IntegrationTest;
import sn.unchk.cooperation.domain.Accord;
import sn.unchk.cooperation.domain.Partenaire;
import sn.unchk.cooperation.domain.enumeration.DomaineCooperation;
import sn.unchk.cooperation.domain.enumeration.Reconduction;
import sn.unchk.cooperation.domain.enumeration.StatutAccord;
import sn.unchk.cooperation.domain.enumeration.TypeAccord;
import sn.unchk.cooperation.repository.DemandePartenariatRepository;
import sn.unchk.cooperation.security.AuthoritiesConstants;

/**
 * Tests d'intégration de l'API publique, du tableau de bord et des règles métier exposées par l'API.
 * (base PostgreSQL de test lancée automatiquement par Testcontainers)
 */
@IntegrationTest
@AutoConfigureMockMvc
@Transactional
class SitePublicResourceIT {

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private DemandePartenariatRepository demandePartenariatRepository;

    private Partenaire partenaire;

    @BeforeEach
    void creerDonnees() {
        partenaire = PartenaireResourceIT.createEntity();
        em.persist(partenaire);
        em.persist(accord("TEST-PUBLIC-1", "Accord visible", true));
        em.persist(accord("TEST-PRIVE-1", "Accord confidentiel", false));
        em.flush();
    }

    @Test
    void lesAccordsPublicsSontAccessiblesSansConnexion() throws Exception {
        mockMvc
            .perform(get("/api/public/accords"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.[*].reference").value(hasItem("TEST-PUBLIC-1")))
            // un accord non publié ne doit jamais apparaître sur le site public
            .andExpect(jsonPath("$.[*].reference").value(not(hasItem("TEST-PRIVE-1"))));
    }

    @Test
    void lesPartenairesStatistiquesEtModelesSontPublics() throws Exception {
        mockMvc.perform(get("/api/public/partenaires")).andExpect(status().isOk()).andExpect(jsonPath("$.[*].id").value(hasItem(partenaire.getId().intValue())));
        mockMvc
            .perform(get("/api/public/statistiques"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.nbPartenaires").isNumber())
            .andExpect(jsonPath("$.accordsParRegion.SENEGAL").isNumber());
        mockMvc.perform(get("/api/public/modeles")).andExpect(status().isOk());
    }

    @Test
    void uneDemandeDePartenariatEstEnregistreeSansConnexion() throws Exception {
        long avant = demandePartenariatRepository.count();
        String json =
            """
            {"etablissement":"Université de test","email":"contact@test.example.org","projet":"Mobilité d'étudiants en Master."}
            """;
        mockMvc.perform(post("/api/public/demandes-partenariat").contentType(MediaType.APPLICATION_JSON).content(json)).andExpect(status().isCreated());
        org.assertj.core.api.Assertions.assertThat(demandePartenariatRepository.count()).isEqualTo(avant + 1);
    }

    @Test
    void uneDemandeAvecUnEmailInvalideEstRefusee() throws Exception {
        String json =
            """
            {"etablissement":"Université de test","email":"pas-un-email","projet":"Projet"}
            """;
        mockMvc
            .perform(post("/api/public/demandes-partenariat").contentType(MediaType.APPLICATION_JSON).content(json))
            .andExpect(status().isBadRequest());
    }

    @Test
    void lApiMetierEstRefuseeSansConnexion() throws Exception {
        mockMvc.perform(get("/api/accords")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/dashboard")).andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(authorities = AuthoritiesConstants.USER)
    void lApiMetierEstRefuseeAUnSimpleUtilisateur() throws Exception {
        mockMvc.perform(get("/api/accords")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(authorities = AuthoritiesConstants.GESTIONNAIRE)
    void leGestionnaireAccedeAuTableauDeBord() throws Exception {
        mockMvc
            .perform(get("/api/dashboard"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.nbAccords").isNumber())
            .andExpect(jsonPath("$.accordsParType.ACCORD_CADRE").isNumber());
    }

    @Test
    @WithMockUser(authorities = AuthoritiesConstants.GESTIONNAIRE)
    void uneReferenceEnDoubleEstRefusee() throws Exception {
        String json =
            """
            {"reference":"TEST-PUBLIC-1","intitule":"Doublon","type":"ACCORD_CADRE","domaine":"FORMATION",
             "dateSignature":"2025-01-01","reconduction":"AUCUNE","statut":"ACTIF","visiblePublic":false,
             "partenaire":{"id":%d}}
            """.formatted(partenaire.getId());
        mockMvc
            .perform(post("/api/accords").contentType(MediaType.APPLICATION_JSON).content(json))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").value("error.referenceexiste"));
    }

    @Test
    @WithMockUser(authorities = AuthoritiesConstants.GESTIONNAIRE)
    void unAvenantSansParentEstRefuse() throws Exception {
        String json =
            """
            {"reference":"TEST-AVENANT-1","intitule":"Avenant orphelin","type":"AVENANT","domaine":"FORMATION",
             "dateSignature":"2025-01-01","dateFin":"2026-01-01","reconduction":"AUCUNE","statut":"ACTIF","visiblePublic":false,
             "partenaire":{"id":%d}}
            """.formatted(partenaire.getId());
        mockMvc
            .perform(post("/api/accords").contentType(MediaType.APPLICATION_JSON).content(json))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").value("error.avenantsansparent"));
    }

    @Test
    @WithMockUser(authorities = AuthoritiesConstants.GESTIONNAIRE)
    void leStatutEstCalculeAutomatiquement() throws Exception {
        // date de fin dans 30 jours : le statut envoyé (ACTIF) est remplacé par ECHEANCE_PROCHE
        String json =
            """
            {"reference":"TEST-ECHEANCE-1","intitule":"Bientôt terminé","type":"CONVENTION_SPECIFIQUE","domaine":"MOBILITE",
             "dateSignature":"2024-01-01","dateFin":"%s","reconduction":"AUCUNE","statut":"ACTIF","visiblePublic":false,
             "partenaire":{"id":%d}}
            """.formatted(LocalDate.now().plusDays(30), partenaire.getId());
        mockMvc
            .perform(post("/api/accords").contentType(MediaType.APPLICATION_JSON).content(json))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.statut").value(StatutAccord.ECHEANCE_PROCHE.name()));
    }

    private Accord accord(String reference, String intitule, boolean visiblePublic) {
        return new Accord()
            .reference(reference)
            .intitule(intitule)
            .type(TypeAccord.ACCORD_CADRE)
            .domaine(DomaineCooperation.FORMATION)
            .dateSignature(LocalDate.of(2024, 1, 1))
            .dateFin(LocalDate.now().plusYears(2))
            .reconduction(Reconduction.TACITE)
            .statut(StatutAccord.ACTIF)
            .visiblePublic(visiblePublic)
            .partenaire(partenaire);
    }
}
