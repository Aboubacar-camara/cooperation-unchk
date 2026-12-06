package sn.unchk.cooperation.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static sn.unchk.cooperation.domain.ComiteSuiviAsserts.*;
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
import sn.unchk.cooperation.domain.ComiteSuivi;
import sn.unchk.cooperation.security.AuthoritiesConstants;
import sn.unchk.cooperation.repository.ComiteSuiviRepository;
import sn.unchk.cooperation.service.ComiteSuiviService;
import sn.unchk.cooperation.service.dto.ComiteSuiviDTO;
import sn.unchk.cooperation.service.mapper.ComiteSuiviMapper;
import tools.jackson.databind.ObjectMapper;

/**
 * Integration tests for the {@link ComiteSuiviResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
// Les API métier sont réservées aux gestionnaires (voir SecurityConfiguration)
@WithMockUser(authorities = AuthoritiesConstants.GESTIONNAIRE)
class ComiteSuiviResourceIT {

    private static final String DEFAULT_NOM = "AAAAAAAAAA";
    private static final String UPDATED_NOM = "BBBBBBBBBB";

    private static final LocalDate DEFAULT_DATE_CREATION = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_DATE_CREATION = LocalDate.parse("2023-12-21");

    private static final String ENTITY_API_URL = "/api/comite-suivis";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);

    @Autowired
    private ObjectMapper om;

    @Autowired
    private ComiteSuiviRepository comiteSuiviRepository;

    @Mock
    private ComiteSuiviRepository comiteSuiviRepositoryMock;

    @Autowired
    private ComiteSuiviMapper comiteSuiviMapper;

    @Mock
    private ComiteSuiviService comiteSuiviServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restComiteSuiviMockMvc;

    private ComiteSuivi comiteSuivi;

    private ComiteSuivi insertedComiteSuivi;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static ComiteSuivi createEntity(EntityManager em) {
        ComiteSuivi comiteSuivi = new ComiteSuivi().nom(DEFAULT_NOM).dateCreation(DEFAULT_DATE_CREATION);
        // Add required entity
        Accord accord;
        if (TestUtil.findAll(em, Accord.class).isEmpty()) {
            accord = AccordResourceIT.createEntity(em);
            em.persist(accord);
            em.flush();
        } else {
            accord = TestUtil.findAll(em, Accord.class).getFirst();
        }
        comiteSuivi.setAccord(accord);
        return comiteSuivi;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static ComiteSuivi createUpdatedEntity(EntityManager em) {
        ComiteSuivi updatedComiteSuivi = new ComiteSuivi().nom(UPDATED_NOM).dateCreation(UPDATED_DATE_CREATION);
        // Add required entity
        Accord accord;
        if (TestUtil.findAll(em, Accord.class).isEmpty()) {
            accord = AccordResourceIT.createUpdatedEntity(em);
            em.persist(accord);
            em.flush();
        } else {
            accord = TestUtil.findAll(em, Accord.class).getFirst();
        }
        updatedComiteSuivi.setAccord(accord);
        return updatedComiteSuivi;
    }

    @BeforeEach
    void initTest() {
        comiteSuivi = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedComiteSuivi != null) {
            comiteSuiviRepository.delete(insertedComiteSuivi);
            insertedComiteSuivi = null;
        }
    }

    @Test
    @Transactional
    void createComiteSuivi() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the ComiteSuivi
        ComiteSuiviDTO comiteSuiviDTO = comiteSuiviMapper.toDto(comiteSuivi);
        var returnedComiteSuiviDTO = om.readValue(
            restComiteSuiviMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(comiteSuiviDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            ComiteSuiviDTO.class
        );

        // Validate the ComiteSuivi in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedComiteSuivi = comiteSuiviMapper.toEntity(returnedComiteSuiviDTO);
        assertComiteSuiviUpdatableFieldsEquals(returnedComiteSuivi, getPersistedComiteSuivi(returnedComiteSuivi));

        insertedComiteSuivi = returnedComiteSuivi;
    }

    @Test
    @Transactional
    void createComiteSuiviWithExistingId() throws Exception {
        // Create the ComiteSuivi with an existing ID
        comiteSuivi.setId(1L);
        ComiteSuiviDTO comiteSuiviDTO = comiteSuiviMapper.toDto(comiteSuivi);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restComiteSuiviMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(comiteSuiviDTO)))
            .andExpect(status().isBadRequest());

        // Validate the ComiteSuivi in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkNomIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        comiteSuivi.setNom(null);

        // Create the ComiteSuivi, which fails.
        ComiteSuiviDTO comiteSuiviDTO = comiteSuiviMapper.toDto(comiteSuivi);

        restComiteSuiviMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(comiteSuiviDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllComiteSuivis() throws Exception {
        // Initialize the database
        insertedComiteSuivi = comiteSuiviRepository.saveAndFlush(comiteSuivi);

        // Get all the comiteSuiviList
        restComiteSuiviMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(comiteSuivi.getId().intValue())))
            .andExpect(jsonPath("$.[*].nom").value(hasItem(DEFAULT_NOM)))
            .andExpect(jsonPath("$.[*].dateCreation").value(hasItem(DEFAULT_DATE_CREATION.toString())));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllComiteSuivisWithEagerRelationshipsIsEnabled() throws Exception {
        when(comiteSuiviServiceMock.findAllWithEagerRelationships()).thenReturn(new ArrayList<>());

        restComiteSuiviMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(comiteSuiviServiceMock, times(1)).findAllWithEagerRelationships();
    }

    @SuppressWarnings({ "unchecked" })
    void getAllComiteSuivisWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(comiteSuiviServiceMock.findAllWithEagerRelationships()).thenReturn(new ArrayList<>());

        restComiteSuiviMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(comiteSuiviRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getComiteSuivi() throws Exception {
        // Initialize the database
        insertedComiteSuivi = comiteSuiviRepository.saveAndFlush(comiteSuivi);

        // Get the comiteSuivi
        restComiteSuiviMockMvc
            .perform(get(ENTITY_API_URL_ID, comiteSuivi.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(comiteSuivi.getId().intValue()))
            .andExpect(jsonPath("$.nom").value(DEFAULT_NOM))
            .andExpect(jsonPath("$.dateCreation").value(DEFAULT_DATE_CREATION.toString()));
    }

    @Test
    @Transactional
    void getNonExistingComiteSuivi() throws Exception {
        // Get the comiteSuivi
        restComiteSuiviMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingComiteSuivi() throws Exception {
        // Initialize the database
        insertedComiteSuivi = comiteSuiviRepository.saveAndFlush(comiteSuivi);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the comiteSuivi
        ComiteSuivi updatedComiteSuivi = comiteSuiviRepository.findById(comiteSuivi.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedComiteSuivi are not directly saved in db
        em.detach(updatedComiteSuivi);
        updatedComiteSuivi.nom(UPDATED_NOM).dateCreation(UPDATED_DATE_CREATION);
        ComiteSuiviDTO comiteSuiviDTO = comiteSuiviMapper.toDto(updatedComiteSuivi);

        restComiteSuiviMockMvc
            .perform(
                put(ENTITY_API_URL_ID, comiteSuiviDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(comiteSuiviDTO))
            )
            .andExpect(status().isOk());

        // Validate the ComiteSuivi in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedComiteSuiviToMatchAllProperties(updatedComiteSuivi);
    }

    @Test
    @Transactional
    void putNonExistingComiteSuivi() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        comiteSuivi.setId(longCount.incrementAndGet());

        // Create the ComiteSuivi
        ComiteSuiviDTO comiteSuiviDTO = comiteSuiviMapper.toDto(comiteSuivi);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restComiteSuiviMockMvc
            .perform(
                put(ENTITY_API_URL_ID, comiteSuiviDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(comiteSuiviDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ComiteSuivi in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchComiteSuivi() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        comiteSuivi.setId(longCount.incrementAndGet());

        // Create the ComiteSuivi
        ComiteSuiviDTO comiteSuiviDTO = comiteSuiviMapper.toDto(comiteSuivi);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restComiteSuiviMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(comiteSuiviDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ComiteSuivi in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamComiteSuivi() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        comiteSuivi.setId(longCount.incrementAndGet());

        // Create the ComiteSuivi
        ComiteSuiviDTO comiteSuiviDTO = comiteSuiviMapper.toDto(comiteSuivi);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restComiteSuiviMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(comiteSuiviDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the ComiteSuivi in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateComiteSuiviWithPatch() throws Exception {
        // Initialize the database
        insertedComiteSuivi = comiteSuiviRepository.saveAndFlush(comiteSuivi);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the comiteSuivi using partial update
        ComiteSuivi partialUpdatedComiteSuivi = new ComiteSuivi();
        partialUpdatedComiteSuivi.setId(comiteSuivi.getId());

        partialUpdatedComiteSuivi.nom(UPDATED_NOM).dateCreation(UPDATED_DATE_CREATION);

        restComiteSuiviMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedComiteSuivi.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedComiteSuivi))
            )
            .andExpect(status().isOk());

        // Validate the ComiteSuivi in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertComiteSuiviUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedComiteSuivi, comiteSuivi),
            getPersistedComiteSuivi(comiteSuivi)
        );
    }

    @Test
    @Transactional
    void fullUpdateComiteSuiviWithPatch() throws Exception {
        // Initialize the database
        insertedComiteSuivi = comiteSuiviRepository.saveAndFlush(comiteSuivi);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the comiteSuivi using partial update
        ComiteSuivi partialUpdatedComiteSuivi = new ComiteSuivi();
        partialUpdatedComiteSuivi.setId(comiteSuivi.getId());

        partialUpdatedComiteSuivi.nom(UPDATED_NOM).dateCreation(UPDATED_DATE_CREATION);

        restComiteSuiviMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedComiteSuivi.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedComiteSuivi))
            )
            .andExpect(status().isOk());

        // Validate the ComiteSuivi in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertComiteSuiviUpdatableFieldsEquals(partialUpdatedComiteSuivi, getPersistedComiteSuivi(partialUpdatedComiteSuivi));
    }

    @Test
    @Transactional
    void patchNonExistingComiteSuivi() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        comiteSuivi.setId(longCount.incrementAndGet());

        // Create the ComiteSuivi
        ComiteSuiviDTO comiteSuiviDTO = comiteSuiviMapper.toDto(comiteSuivi);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restComiteSuiviMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, comiteSuiviDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(comiteSuiviDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ComiteSuivi in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchComiteSuivi() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        comiteSuivi.setId(longCount.incrementAndGet());

        // Create the ComiteSuivi
        ComiteSuiviDTO comiteSuiviDTO = comiteSuiviMapper.toDto(comiteSuivi);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restComiteSuiviMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(comiteSuiviDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ComiteSuivi in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamComiteSuivi() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        comiteSuivi.setId(longCount.incrementAndGet());

        // Create the ComiteSuivi
        ComiteSuiviDTO comiteSuiviDTO = comiteSuiviMapper.toDto(comiteSuivi);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restComiteSuiviMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(comiteSuiviDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the ComiteSuivi in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteComiteSuivi() throws Exception {
        // Initialize the database
        insertedComiteSuivi = comiteSuiviRepository.saveAndFlush(comiteSuivi);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the comiteSuivi
        restComiteSuiviMockMvc
            .perform(delete(ENTITY_API_URL_ID, comiteSuivi.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return comiteSuiviRepository.count();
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

    protected ComiteSuivi getPersistedComiteSuivi(ComiteSuivi comiteSuivi) {
        return comiteSuiviRepository.findById(comiteSuivi.getId()).orElseThrow();
    }

    protected void assertPersistedComiteSuiviToMatchAllProperties(ComiteSuivi expectedComiteSuivi) {
        assertComiteSuiviAllPropertiesEquals(expectedComiteSuivi, getPersistedComiteSuivi(expectedComiteSuivi));
    }

    protected void assertPersistedComiteSuiviToMatchUpdatableProperties(ComiteSuivi expectedComiteSuivi) {
        assertComiteSuiviAllUpdatablePropertiesEquals(expectedComiteSuivi, getPersistedComiteSuivi(expectedComiteSuivi));
    }
}
