package sn.unchk.cooperation.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import jakarta.persistence.EntityManager;
import java.time.Instant;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import sn.unchk.cooperation.IntegrationTest;
import sn.unchk.cooperation.domain.Accord;
import sn.unchk.cooperation.domain.DemandePartenariat;
import sn.unchk.cooperation.domain.Partenaire;
import sn.unchk.cooperation.domain.enumeration.DomaineCooperation;
import sn.unchk.cooperation.domain.enumeration.Reconduction;
import sn.unchk.cooperation.domain.enumeration.StatutAccord;
import sn.unchk.cooperation.domain.enumeration.TypeAccord;
import sn.unchk.cooperation.repository.DemandePartenariatRepository;
import sn.unchk.cooperation.repository.PartenaireRepository;
import sn.unchk.cooperation.security.AuthoritiesConstants;

/**
 * Tests d'intégration des écrans « Partenaires » de l'espace gestionnaire :
 * suppression d'un partenaire et traitement des demandes de partenariat.
 */
@IntegrationTest
@AutoConfigureMockMvc
@Transactional
@WithMockUser(authorities = AuthoritiesConstants.GESTIONNAIRE)
class GestionPartenairesIT {

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PartenaireRepository partenaireRepository;

    @Autowired
    private DemandePartenariatRepository demandePartenariatRepository;

    @Test
    void unPartenaireAvecDesAccordsNePeutPasEtreSupprime() throws Exception {
        Partenaire partenaire = PartenaireResourceIT.createEntity();
        em.persist(partenaire);
        em.persist(
            new Accord()
                .reference("TEST-SUPPR-1")
                .intitule("Accord lié")
                .type(TypeAccord.ACCORD_CADRE)
                .domaine(DomaineCooperation.FORMATION)
                .dateSignature(LocalDate.of(2024, 1, 1))
                .reconduction(Reconduction.AUCUNE)
                .statut(StatutAccord.ACTIF)
                .visiblePublic(false)
                .partenaire(partenaire)
        );
        em.flush();

        mockMvc
            .perform(delete("/api/partenaires/{id}", partenaire.getId()))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").value("error.partenaireavecaccords"));
        assertThat(partenaireRepository.existsById(partenaire.getId())).isTrue();
    }

    @Test
    void unPartenaireSansAccordPeutEtreSupprime() throws Exception {
        Partenaire partenaire = PartenaireResourceIT.createEntity();
        em.persist(partenaire);
        em.flush();

        mockMvc.perform(delete("/api/partenaires/{id}", partenaire.getId())).andExpect(status().isNoContent());
        assertThat(partenaireRepository.existsById(partenaire.getId())).isFalse();
    }

    @Test
    void leGestionnaireConsulteEtTraiteLesDemandes() throws Exception {
        DemandePartenariat demande = new DemandePartenariat();
        demande.setEtablissement("Institut de test");
        demande.setEmail("contact@institut-test.org");
        demande.setProjet("Mobilité des étudiants");
        demande.setDateDemande(Instant.now());
        demande = demandePartenariatRepository.saveAndFlush(demande);

        mockMvc
            .perform(get("/api/demandes-partenariat"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.[*].etablissement").value(hasItem("Institut de test")));

        mockMvc
            .perform(patch("/api/demandes-partenariat/{id}", demande.getId()).param("traitee", "true"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.traitee").value(true));
        assertThat(demandePartenariatRepository.findById(demande.getId()).orElseThrow().getTraitee()).isTrue();
    }

    @Test
    @WithMockUser(authorities = AuthoritiesConstants.USER)
    void lesDemandesSontRefuseesAUnSimpleUtilisateur() throws Exception {
        mockMvc.perform(get("/api/demandes-partenariat")).andExpect(status().isForbidden());
    }
}
