package sn.unchk.cooperation.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static sn.unchk.cooperation.domain.ActiviteAsserts.*;
import static sn.unchk.cooperation.web.rest.TestUtil.createUpdateProxyForBean;

import jakarta.persistence.EntityManager;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import sn.unchk.cooperation.IntegrationTest;
import sn.unchk.cooperation.domain.Accord;
import sn.unchk.cooperation.domain.Activite;
import sn.unchk.cooperation.domain.enumeration.StatutActivite;
import sn.unchk.cooperation.security.AuthoritiesConstants;
import sn.unchk.cooperation.repository.ActiviteRepository;
import sn.unchk.cooperation.service.ActiviteService;
import sn.unchk.cooperation.service.dto.ActiviteDTO;
import sn.unchk.cooperation.service.mapper.ActiviteMapper;
import tools.jackson.databind.ObjectMapper;

/**
 * Integration tests for the {@link ActiviteResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
// Les API métier sont réservées aux gestionnaires (voir SecurityConfiguration)
@WithMockUser(authorities = AuthoritiesConstants.GESTIONNAIRE)
class ActiviteResourceIT {

    private static final String DEFAULT_TITRE = "AAAAAAAAAA";
    private static final String UPDATED_TITRE = "BBBBBBBBBB";

    private static final String DEFAULT_DESCRIPTION = "AAAAAAAAAA";
    private static final String UPDATED_DESCRIPTION = "BBBBBBBBBB";

    private static final LocalDate DEFAULT_DATE_PREVUE = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_DATE_PREVUE = LocalDate.parse("2023-12-21");

    private static final LocalDate DEFAULT_DATE_REALISATION = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_DATE_REALISATION = LocalDate.parse("2023-12-21");

    private static final StatutActivite DEFAULT_STATUT = StatutActivite.PROGRAMMEE;
    private static final StatutActivite UPDATED_STATUT = StatutActivite.REALISEE;

    private static final String DEFAULT_LIEU = "AAAAAAAAAA";
    private static final String UPDATED_LIEU = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/activites";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);

    @Autowired
    private ObjectMapper om;

    @Autowired
    private ActiviteRepository activiteRepository;

    @Mock
    private ActiviteRepository activiteRepositoryMock;

    @Autowired
    private ActiviteMapper activiteMapper;

    @Mock
    private ActiviteService activiteServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restActiviteMockMvc;

    private Activite activite;

    private Activite insertedActivite;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Activite createEntity(EntityManager em) {
        Activite activite = new Activite()
            .titre(DEFAULT_TITRE)
            .description(DEFAULT_DESCRIPTION)
            .datePrevue(DEFAULT_DATE_PREVUE)
            .dateRealisation(DEFAULT_DATE_REALISATION)
            .statut(DEFAULT_STATUT)
            .lieu(DEFAULT_LIEU);
        // Add required entity
        Accord accord;
        if (TestUtil.findAll(em, Accord.class).isEmpty()) {
            accord = AccordResourceIT.createEntity(em);
            em.persist(accord);
            em.flush();
        } else {
            accord = TestUtil.findAll(em, Accord.class).getFirst();
        }
        activite.setAccord(accord);
        return activite;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Activite createUpdatedEntity(EntityManager em) {
        Activite updatedActivite = new Activite()
            .titre(UPDATED_TITRE)
            .description(UPDATED_DESCRIPTION)
            .datePrevue(UPDATED_DATE_PREVUE)
            .dateRealisation(UPDATED_DATE_REALISATION)
            .statut(UPDATED_STATUT)
            .lieu(UPDATED_LIEU);
        // Add required entity
        Accord accord;
        if (TestUtil.findAll(em, Accord.class).isEmpty()) {
            accord = AccordResourceIT.createUpdatedEntity(em);
            em.persist(accord);
            em.flush();
        } else {
            accord = TestUtil.findAll(em, Accord.class).getFirst();
        }
        updatedActivite.setAccord(accord);
        return updatedActivite;
    }

    @BeforeEach
    void initTest() {
        activite = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedActivite != null) {
            activiteRepository.delete(insertedActivite);
            insertedActivite = null;
        }
    }

    @Test
    @Transactional
    void createActivite() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Activite
        ActiviteDTO activiteDTO = activiteMapper.toDto(activite);
        var returnedActiviteDTO = om.readValue(
            restActiviteMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(activiteDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            ActiviteDTO.class
        );

        // Validate the Activite in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedActivite = activiteMapper.toEntity(returnedActiviteDTO);
        assertActiviteUpdatableFieldsEquals(returnedActivite, getPersistedActivite(returnedActivite));

        insertedActivite = returnedActivite;
    }

    @Test
    @Transactional
    void createActiviteWithExistingId() throws Exception {
        // Create the Activite with an existing ID
        activite.setId(1L);
        ActiviteDTO activiteDTO = activiteMapper.toDto(activite);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restActiviteMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(activiteDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Activite in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkTitreIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        activite.setTitre(null);

        // Create the Activite, which fails.
        ActiviteDTO activiteDTO = activiteMapper.toDto(activite);

        restActiviteMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(activiteDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkDatePrevueIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        activite.setDatePrevue(null);

        // Create the Activite, which fails.
        ActiviteDTO activiteDTO = activiteMapper.toDto(activite);

        restActiviteMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(activiteDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkStatutIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        activite.setStatut(null);

        // Create the Activite, which fails.
        ActiviteDTO activiteDTO = activiteMapper.toDto(activite);

        restActiviteMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(activiteDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllActivites() throws Exception {
        // Initialize the database
        insertedActivite = activiteRepository.saveAndFlush(activite);

        // Get all the activiteList
        restActiviteMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(activite.getId().intValue())))
            .andExpect(jsonPath("$.[*].titre").value(hasItem(DEFAULT_TITRE)))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].datePrevue").value(hasItem(DEFAULT_DATE_PREVUE.toString())))
            .andExpect(jsonPath("$.[*].dateRealisation").value(hasItem(DEFAULT_DATE_REALISATION.toString())))
            .andExpect(jsonPath("$.[*].statut").value(hasItem(DEFAULT_STATUT.toString())))
            .andExpect(jsonPath("$.[*].lieu").value(hasItem(DEFAULT_LIEU)));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllActivitesWithEagerRelationshipsIsEnabled() throws Exception {
        when(activiteServiceMock.findAllWithEagerRelationships()).thenReturn(new ArrayList<>());

        restActiviteMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(activiteServiceMock, times(1)).findAllWithEagerRelationships();
    }

    @SuppressWarnings({ "unchecked" })
    void getAllActivitesWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(activiteServiceMock.findAllWithEagerRelationships()).thenReturn(new ArrayList<>());

        restActiviteMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(activiteRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getActivite() throws Exception {
        // Initialize the database
        insertedActivite = activiteRepository.saveAndFlush(activite);

        // Get the activite
        restActiviteMockMvc
            .perform(get(ENTITY_API_URL_ID, activite.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(activite.getId().intValue()))
            .andExpect(jsonPath("$.titre").value(DEFAULT_TITRE))
            .andExpect(jsonPath("$.description").value(DEFAULT_DESCRIPTION))
            .andExpect(jsonPath("$.datePrevue").value(DEFAULT_DATE_PREVUE.toString()))
            .andExpect(jsonPath("$.dateRealisation").value(DEFAULT_DATE_REALISATION.toString()))
            .andExpect(jsonPath("$.statut").value(DEFAULT_STATUT.toString()))
            .andExpect(jsonPath("$.lieu").value(DEFAULT_LIEU));
    }

    @Test
    @Transactional
    void getNonExistingActivite() throws Exception {
        // Get the activite
        restActiviteMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingActivite() throws Exception {
        // Initialize the database
        insertedActivite = activiteRepository.saveAndFlush(activite);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the activite
        Activite updatedActivite = activiteRepository.findById(activite.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedActivite are not directly saved in db
        em.detach(updatedActivite);
        updatedActivite
            .titre(UPDATED_TITRE)
            .description(UPDATED_DESCRIPTION)
            .datePrevue(UPDATED_DATE_PREVUE)
            .dateRealisation(UPDATED_DATE_REALISATION)
            .statut(UPDATED_STATUT)
            .lieu(UPDATED_LIEU);
        ActiviteDTO activiteDTO = activiteMapper.toDto(updatedActivite);

        restActiviteMockMvc
            .perform(
                put(ENTITY_API_URL_ID, activiteDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(activiteDTO))
            )
            .andExpect(status().isOk());

        // Validate the Activite in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedActiviteToMatchAllProperties(updatedActivite);
    }

    @Test
    @Transactional
    void putNonExistingActivite() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        activite.setId(longCount.incrementAndGet());

        // Create the Activite
        ActiviteDTO activiteDTO = activiteMapper.toDto(activite);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restActiviteMockMvc
            .perform(
                put(ENTITY_API_URL_ID, activiteDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(activiteDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Activite in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchActivite() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        activite.setId(longCount.incrementAndGet());

        // Create the Activite
        ActiviteDTO activiteDTO = activiteMapper.toDto(activite);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restActiviteMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(activiteDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Activite in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamActivite() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        activite.setId(longCount.incrementAndGet());

        // Create the Activite
        ActiviteDTO activiteDTO = activiteMapper.toDto(activite);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restActiviteMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(activiteDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Activite in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateActiviteWithPatch() throws Exception {
        // Initialize the database
        insertedActivite = activiteRepository.saveAndFlush(activite);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the activite using partial update
        Activite partialUpdatedActivite = new Activite();
        partialUpdatedActivite.setId(activite.getId());

        partialUpdatedActivite.titre(UPDATED_TITRE).description(UPDATED_DESCRIPTION).dateRealisation(UPDATED_DATE_REALISATION);

        restActiviteMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedActivite.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedActivite))
            )
            .andExpect(status().isOk());

        // Validate the Activite in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertActiviteUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedActivite, activite), getPersistedActivite(activite));
    }

    @Test
    @Transactional
    void fullUpdateActiviteWithPatch() throws Exception {
        // Initialize the database
        insertedActivite = activiteRepository.saveAndFlush(activite);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the activite using partial update
        Activite partialUpdatedActivite = new Activite();
        partialUpdatedActivite.setId(activite.getId());

        partialUpdatedActivite
            .titre(UPDATED_TITRE)
            .description(UPDATED_DESCRIPTION)
            .datePrevue(UPDATED_DATE_PREVUE)
            .dateRealisation(UPDATED_DATE_REALISATION)
            .statut(UPDATED_STATUT)
            .lieu(UPDATED_LIEU);

        restActiviteMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedActivite.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedActivite))
            )
            .andExpect(status().isOk());

        // Validate the Activite in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertActiviteUpdatableFieldsEquals(partialUpdatedActivite, getPersistedActivite(partialUpdatedActivite));
    }

    @Test
    @Transactional
    void patchNonExistingActivite() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        activite.setId(longCount.incrementAndGet());

        // Create the Activite
        ActiviteDTO activiteDTO = activiteMapper.toDto(activite);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restActiviteMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, activiteDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(activiteDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Activite in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchActivite() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        activite.setId(longCount.incrementAndGet());

        // Create the Activite
        ActiviteDTO activiteDTO = activiteMapper.toDto(activite);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restActiviteMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(activiteDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Activite in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamActivite() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        activite.setId(longCount.incrementAndGet());

        // Create the Activite
        ActiviteDTO activiteDTO = activiteMapper.toDto(activite);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restActiviteMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(activiteDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Activite in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteActivite() throws Exception {
        // Initialize the database
        insertedActivite = activiteRepository.saveAndFlush(activite);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the activite
        restActiviteMockMvc
            .perform(delete(ENTITY_API_URL_ID, activite.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return activiteRepository.count();
    }

    protected void assertIncrementedRepositoryCount(long countBefore) {
        assertThat(countBefore + 1).isEqualTo(getRepositoryCount());
    }

    protected void assertDecrementedRepositoryCount(long countBefore) {
        assertThat(countBefore - 1).isEqualTo(getRepositoryCount());
    }

    protected void assertSameRepositoryCount(long countBefore) {
        assertThat(countBefore).isEqualTo(getRepositoryCount());
    }

    protected Activite getPersistedActivite(Activite activite) {
        return activiteRepository.findById(activite.getId()).orElseThrow();
    }

    protected void assertPersistedActiviteToMatchAllProperties(Activite expectedActivite) {
        assertActiviteAllPropertiesEquals(expectedActivite, getPersistedActivite(expectedActivite));
    }

    protected void assertPersistedActiviteToMatchUpdatableProperties(Activite expectedActivite) {
        assertActiviteAllUpdatablePropertiesEquals(expectedActivite, getPersistedActivite(expectedActivite));
    }
}
