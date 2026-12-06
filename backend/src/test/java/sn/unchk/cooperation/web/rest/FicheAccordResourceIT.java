package sn.unchk.cooperation.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import jakarta.persistence.EntityManager;
import java.time.LocalDate;
import java.util.Base64;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import sn.unchk.cooperation.IntegrationTest;
import sn.unchk.cooperation.domain.Partenaire;
import sn.unchk.cooperation.domain.enumeration.Region;
import sn.unchk.cooperation.security.AuthoritiesConstants;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/**
 * Tests d'intégration de la fiche accord, du formulaire complet et de la recherche multicritère.
 */
@IntegrationTest
@AutoConfigureMockMvc
@Transactional
@WithMockUser(authorities = AuthoritiesConstants.GESTIONNAIRE)
class FicheAccordResourceIT {

    private static final String PDF_BASE64 = Base64.getEncoder().encodeToString("%PDF-1.4 test".getBytes());

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private Partenaire partenaire;

    @BeforeEach
    void creerPartenaire() {
        partenaire = PartenaireResourceIT.createEntity();
        partenaire.setNom("Université Test Fiche");
        partenaire.setPays("Testlande");
        partenaire.setRegion(Region.ASIE);
        em.persist(partenaire);
        em.flush();
    }

    /** Corps JSON du formulaire, avec un partenaire existant. */
    private String formulaire(String intitule, String dateFin, boolean brouillon, String membres, String scan) {
        return """
        {
          "accord": {
            "intitule": "%s", "type": "CONVENTION_SPECIFIQUE", "domaine": "MOBILITE",
            "dateSignature": "2025-01-10", "dateFin": %s, "reconduction": "TACITE", "visiblePublic": true,
            "partenaire": { "id": %d }
          },
          "membres": %s,
          "scan": %s,
          "brouillon": %s
        }
        """.formatted(intitule, dateFin == null ? "null" : "\"" + dateFin + "\"", partenaire.getId(), membres, scan, brouillon);
    }

    private static final String DEUX_MEMBRES =
        """
        [ { "nomComplet": "Awa Diop", "role": "PRESIDENT", "etablissement": "UNCHK" },
          { "nomComplet": "Jean Martin", "role": "CO_PRESIDENT", "etablissement": "PARTENAIRE" } ]
        """;

    private static final String SCAN_PDF = "{ \"nomFichier\": \"convention.pdf\", \"fichier\": \"" + PDF_BASE64 + "\", \"fichierContentType\": \"application/pdf\" }";

    private long creer(String corps) throws Exception {
        String reponse = mockMvc
            .perform(post("/api/accords/formulaire").contentType(MediaType.APPLICATION_JSON).content(corps))
            .andExpect(status().isCreated())
            .andReturn()
            .getResponse()
            .getContentAsString();
        JsonNode json = objectMapper.readTree(reponse);
        // Le test se déroule dans une seule transaction : on vide le cache JPA pour relire les données
        // comme le ferait une nouvelle requête (en production, chaque requête a sa propre transaction).
        em.flush();
        em.clear();
        return json.get("id").asLong();
    }

    @Test
    void creationCompleteAvecReferenceAutomatiqueScanEtComite() throws Exception {
        long id = creer(formulaire("Mobilité test", LocalDate.now().plusYears(2).toString(), false, DEUX_MEMBRES, SCAN_PDF));

        mockMvc
            .perform(get("/api/accords/{id}/fiche", id))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.accord.reference").value(startsWith("AC-" + LocalDate.now().getYear() + "-")))
            .andExpect(jsonPath("$.accord.statut").value("ACTIF"))
            .andExpect(jsonPath("$.partenaire.pays").value("Testlande"))
            .andExpect(jsonPath("$.documents.length()").value(1))
            .andExpect(jsonPath("$.documents[0].nomFichier").value("convention.pdf"))
            .andExpect(jsonPath("$.membres.length()").value(2))
            .andExpect(jsonPath("$.membres[0].role").value("PRESIDENT"));
    }

    @Test
    void leDocumentPeutEtreTelecharge() throws Exception {
        long id = creer(formulaire("Téléchargement", LocalDate.now().plusYears(2).toString(), false, "[]", SCAN_PDF));
        String fiche = mockMvc.perform(get("/api/accords/{id}/fiche", id)).andReturn().getResponse().getContentAsString();
        long documentId = objectMapper.readTree(fiche).get("documents").get(0).get("id").asLong();

        mockMvc
            .perform(get("/api/document-accords/{id}/fichier", documentId))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_PDF))
            .andExpect(content().bytes("%PDF-1.4 test".getBytes()));
    }

    @Test
    void unBrouillonSansDateDeFinResteEnNegociation() throws Exception {
        long id = creer(formulaire("Brouillon", null, true, "[]", "null"));
        mockMvc.perform(get("/api/accords/{id}/fiche", id)).andExpect(jsonPath("$.accord.statut").value("EN_NEGOCIATION"));
    }

    @Test
    void sansDateDeFinLAccordDefinitifEstRefuse() throws Exception {
        mockMvc
            .perform(post("/api/accords/formulaire").contentType(MediaType.APPLICATION_JSON).content(formulaire("Sans fin", null, false, "[]", "null")))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").value("error.datefinobligatoire"));
    }

    @Test
    void unComiteSansPresidentEstRefuse() throws Exception {
        String membres = "[ { \"nomComplet\": \"Awa Diop\", \"role\": \"MEMBRE\", \"etablissement\": \"UNCHK\" } ]";
        mockMvc
            .perform(
                post("/api/accords/formulaire")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(formulaire("Comité", LocalDate.now().plusYears(2).toString(), false, membres, "null"))
            )
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").value("error.comitesanspresident"));
    }

    @Test
    void unScanDansUnFormatNonAccepteEstRefuse() throws Exception {
        String scan = "{ \"nomFichier\": \"a.txt\", \"fichier\": \"" + PDF_BASE64 + "\", \"fichierContentType\": \"text/plain\" }";
        mockMvc
            .perform(
                post("/api/accords/formulaire")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(formulaire("Scan", LocalDate.now().plusYears(2).toString(), false, "[]", scan))
            )
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").value("error.scanformat"));
    }

    @Test
    void laModificationConserveLaReferenceEtRemplaceLesMembres() throws Exception {
        long id = creer(formulaire("Avant", LocalDate.now().plusYears(2).toString(), false, DEUX_MEMBRES, "null"));
        String reference = objectMapper
            .readTree(mockMvc.perform(get("/api/accords/{id}/fiche", id)).andReturn().getResponse().getContentAsString())
            .get("accord")
            .get("reference")
            .asText();

        String unSeulMembre = "[ { \"nomComplet\": \"Fatou Sow\", \"role\": \"PRESIDENT\", \"etablissement\": \"UNCHK\" } ]";
        mockMvc
            .perform(
                put("/api/accords/{id}/formulaire", id)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(formulaire("Après", LocalDate.now().plusYears(3).toString(), false, unSeulMembre, "null"))
            )
            .andExpect(status().isOk());

        mockMvc
            .perform(get("/api/accords/{id}/fiche", id))
            .andExpect(jsonPath("$.accord.intitule").value("Après"))
            .andExpect(jsonPath("$.accord.reference").value(reference))
            .andExpect(jsonPath("$.membres.length()").value(1))
            .andExpect(jsonPath("$.membres[0].nomComplet").value("Fatou Sow"));
    }

    @Test
    void creationAvecUnNouveauPartenaire() throws Exception {
        String corps =
            """
            {
              "accord": { "intitule": "Avec nouveau partenaire", "type": "MEMORANDUM", "domaine": "STAGES",
                          "dateSignature": "2025-03-01", "dateFin": "%s", "visiblePublic": false },
              "nouveauPartenaire": { "nom": "Entreprise Nouvelle", "typeOrganisme": "ENTREPRISE", "pays": "Sénégal",
                                     "ville": "Thiès", "region": "SENEGAL" },
              "membres": [],
              "brouillon": false
            }
            """.formatted(LocalDate.now().plusYears(1));
        long id = creer(corps);
        mockMvc.perform(get("/api/accords/{id}/fiche", id)).andExpect(jsonPath("$.partenaire.nom").value("Entreprise Nouvelle"));
    }

    @Test
    void laRechercheParMotCleEtParRegionFonctionne() throws Exception {
        creer(formulaire("Laboratoire quantique", LocalDate.now().plusYears(2).toString(), false, "[]", "null"));

        // le mot-clé est cherché aussi dans le nom et le pays du partenaire
        mockMvc
            .perform(get("/api/accords?recherche.contains=testlande"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.[*].intitule").value(hasItem("Laboratoire quantique")))
            .andExpect(jsonPath("$.[0].partenaire.pays").value("Testlande"));
        mockMvc.perform(get("/api/accords?region.equals=ASIE")).andExpect(jsonPath("$.[*].intitule").value(hasItem("Laboratoire quantique")));
        mockMvc
            .perform(get("/api/accords?region.equals=EUROPE"))
            .andExpect(jsonPath("$.[*].intitule").value(not(hasItem("Laboratoire quantique"))));
    }

    @Test
    void laProchaineReferenceSuitLaDerniere() throws Exception {
        String r1 = objectMapper
            .readTree(mockMvc.perform(get("/api/accords/prochaine-reference")).andReturn().getResponse().getContentAsString())
            .get("reference")
            .asText();
        creer(formulaire("Numérotation", LocalDate.now().plusYears(2).toString(), false, "[]", "null"));
        String r2 = objectMapper
            .readTree(mockMvc.perform(get("/api/accords/prochaine-reference")).andReturn().getResponse().getContentAsString())
            .get("reference")
            .asText();
        int n1 = Integer.parseInt(r1.substring(r1.lastIndexOf('-') + 1));
        int n2 = Integer.parseInt(r2.substring(r2.lastIndexOf('-') + 1));
        assertThat(n2).isEqualTo(n1 + 1);
    }
}
