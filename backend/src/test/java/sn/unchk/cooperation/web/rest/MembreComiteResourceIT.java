package sn.unchk.cooperation.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static sn.unchk.cooperation.domain.MembreComiteAsserts.*;
import static sn.unchk.cooperation.web.rest.TestUtil.createUpdateProxyForBean;

import jakarta.persistence.EntityManager;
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
import sn.unchk.cooperation.domain.ComiteSuivi;
import sn.unchk.cooperation.domain.MembreComite;
import sn.unchk.cooperation.domain.enumeration.Etablissement;
import sn.unchk.cooperation.domain.enumeration.RoleComite;
import sn.unchk.cooperation.security.AuthoritiesConstants;
import sn.unchk.cooperation.repository.MembreComiteRepository;
import sn.unchk.cooperation.service.MembreComiteService;
import sn.unchk.cooperation.service.dto.MembreComiteDTO;
import sn.unchk.cooperation.service.mapper.MembreComiteMapper;
import tools.jackson.databind.ObjectMapper;

/**
 * Integration tests for the {@link MembreComiteResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
// Les API métier sont réservées aux gestionnaires (voir SecurityConfiguration)
@WithMockUser(authorities = AuthoritiesConstants.GESTIONNAIRE)
class MembreComiteResourceIT {

    private static final String DEFAULT_NOM_COMPLET = "AAAAAAAAAA";
    private static final String UPDATED_NOM_COMPLET = "BBBBBBBBBB";

    private static final String DEFAULT_FONCTION = "AAAAAAAAAA";
    private static final String UPDATED_FONCTION = "BBBBBBBBBB";

    private static final RoleComite DEFAULT_ROLE = RoleComite.PRESIDENT;
    private static final RoleComite UPDATED_ROLE = RoleComite.CO_PRESIDENT;

    private static final Etablissement DEFAULT_ETABLISSEMENT = Etablissement.UNCHK;
    private static final Etablissement UPDATED_ETABLISSEMENT = Etablissement.PARTENAIRE;

    private static final String DEFAULT_EMAIL = "AAAAAAAAAA";
    private static final String UPDATED_EMAIL = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/membre-comites";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);

    @Autowired
    private ObjectMapper om;

    @Autowired
    private MembreComiteRepository membreComiteRepository;

    @Mock
    private MembreComiteRepository membreComiteRepositoryMock;

    @Autowired
    private MembreComiteMapper membreComiteMapper;

    @Mock
    private MembreComiteService membreComiteServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restMembreComiteMockMvc;

    private MembreComite membreComite;

    private MembreComite insertedMembreComite;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static MembreComite createEntity(EntityManager em) {
        MembreComite membreComite = new MembreComite()
            .nomComplet(DEFAULT_NOM_COMPLET)
            .fonction(DEFAULT_FONCTION)
            .role(DEFAULT_ROLE)
            .etablissement(DEFAULT_ETABLISSEMENT)
            .email(DEFAULT_EMAIL);
        // Add required entity
        ComiteSuivi comiteSuivi;
        if (TestUtil.findAll(em, ComiteSuivi.class).isEmpty()) {
            comiteSuivi = ComiteSuiviResourceIT.createEntity(em);
            em.persist(comiteSuivi);
            em.flush();
        } else {
            comiteSuivi = TestUtil.findAll(em, ComiteSuivi.class).getFirst();
        }
        membreComite.setComite(comiteSuivi);
        return membreComite;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static MembreComite createUpdatedEntity(EntityManager em) {
        MembreComite updatedMembreComite = new MembreComite()
            .nomComplet(UPDATED_NOM_COMPLET)
            .fonction(UPDATED_FONCTION)
            .role(UPDATED_ROLE)
            .etablissement(UPDATED_ETABLISSEMENT)
            .email(UPDATED_EMAIL);
        // Add required entity
        ComiteSuivi comiteSuivi;
        if (TestUtil.findAll(em, ComiteSuivi.class).isEmpty()) {
            comiteSuivi = ComiteSuiviResourceIT.createUpdatedEntity(em);
            em.persist(comiteSuivi);
            em.flush();
        } else {
            comiteSuivi = TestUtil.findAll(em, ComiteSuivi.class).getFirst();
        }
        updatedMembreComite.setComite(comiteSuivi);
        return updatedMembreComite;
    }

    @BeforeEach
    void initTest() {
        membreComite = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedMembreComite != null) {
            membreComiteRepository.delete(insertedMembreComite);
            insertedMembreComite = null;
        }
    }

    @Test
    @Transactional
    void createMembreComite() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the MembreComite
        MembreComiteDTO membreComiteDTO = membreComiteMapper.toDto(membreComite);
        var returnedMembreComiteDTO = om.readValue(
            restMembreComiteMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(membreComiteDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            MembreComiteDTO.class
        );

        // Validate the MembreComite in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedMembreComite = membreComiteMapper.toEntity(returnedMembreComiteDTO);
        assertMembreComiteUpdatableFieldsEquals(returnedMembreComite, getPersistedMembreComite(returnedMembreComite));

        insertedMembreComite = returnedMembreComite;
    }

    @Test
    @Transactional
    void createMembreComiteWithExistingId() throws Exception {
        // Create the MembreComite with an existing ID
        membreComite.setId(1L);
        MembreComiteDTO membreComiteDTO = membreComiteMapper.toDto(membreComite);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restMembreComiteMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(membreComiteDTO)))
            .andExpect(status().isBadRequest());

        // Validate the MembreComite in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkNomCompletIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        membreComite.setNomComplet(null);

        // Create the MembreComite, which fails.
        MembreComiteDTO membreComiteDTO = membreComiteMapper.toDto(membreComite);

        restMembreComiteMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(membreComiteDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkRoleIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        membreComite.setRole(null);

        // Create the MembreComite, which fails.
        MembreComiteDTO membreComiteDTO = membreComiteMapper.toDto(membreComite);

        restMembreComiteMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(membreComiteDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkEtablissementIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        membreComite.setEtablissement(null);

        // Create the MembreComite, which fails.
        MembreComiteDTO membreComiteDTO = membreComiteMapper.toDto(membreComite);

        restMembreComiteMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(membreComiteDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllMembreComites() throws Exception {
        // Initialize the database
        insertedMembreComite = membreComiteRepository.saveAndFlush(membreComite);

        // Get all the membreComiteList
        restMembreComiteMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(membreComite.getId().intValue())))
            .andExpect(jsonPath("$.[*].nomComplet").value(hasItem(DEFAULT_NOM_COMPLET)))
            .andExpect(jsonPath("$.[*].fonction").value(hasItem(DEFAULT_FONCTION)))
            .andExpect(jsonPath("$.[*].role").value(hasItem(DEFAULT_ROLE.toString())))
            .andExpect(jsonPath("$.[*].etablissement").value(hasItem(DEFAULT_ETABLISSEMENT.toString())))
            .andExpect(jsonPath("$.[*].email").value(hasItem(DEFAULT_EMAIL)));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllMembreComitesWithEagerRelationshipsIsEnabled() throws Exception {
        when(membreComiteServiceMock.findAllWithEagerRelationships()).thenReturn(new ArrayList<>());

        restMembreComiteMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(membreComiteServiceMock, times(1)).findAllWithEagerRelationships();
    }

    @SuppressWarnings({ "unchecked" })
    void getAllMembreComitesWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(membreComiteServiceMock.findAllWithEagerRelationships()).thenReturn(new ArrayList<>());

        restMembreComiteMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(membreComiteRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getMembreComite() throws Exception {
        // Initialize the database
        insertedMembreComite = membreComiteRepository.saveAndFlush(membreComite);

        // Get the membreComite
        restMembreComiteMockMvc
            .perform(get(ENTITY_API_URL_ID, membreComite.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(membreComite.getId().intValue()))
            .andExpect(jsonPath("$.nomComplet").value(DEFAULT_NOM_COMPLET))
            .andExpect(jsonPath("$.fonction").value(DEFAULT_FONCTION))
            .andExpect(jsonPath("$.role").value(DEFAULT_ROLE.toString()))
            .andExpect(jsonPath("$.etablissement").value(DEFAULT_ETABLISSEMENT.toString()))
            .andExpect(jsonPath("$.email").value(DEFAULT_EMAIL));
    }

    @Test
    @Transactional
    void getNonExistingMembreComite() throws Exception {
        // Get the membreComite
        restMembreComiteMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingMembreComite() throws Exception {
        // Initialize the database
        insertedMembreComite = membreComiteRepository.saveAndFlush(membreComite);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the membreComite
        MembreComite updatedMembreComite = membreComiteRepository.findById(membreComite.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedMembreComite are not directly saved in db
        em.detach(updatedMembreComite);
        updatedMembreComite
            .nomComplet(UPDATED_NOM_COMPLET)
            .fonction(UPDATED_FONCTION)
            .role(UPDATED_ROLE)
            .etablissement(UPDATED_ETABLISSEMENT)
            .email(UPDATED_EMAIL);
        MembreComiteDTO membreComiteDTO = membreComiteMapper.toDto(updatedMembreComite);

        restMembreComiteMockMvc
            .perform(
                put(ENTITY_API_URL_ID, membreComiteDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(membreComiteDTO))
            )
            .andExpect(status().isOk());

        // Validate the MembreComite in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedMembreComiteToMatchAllProperties(updatedMembreComite);
    }

    @Test
    @Transactional
    void putNonExistingMembreComite() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        membreComite.setId(longCount.incrementAndGet());

        // Create the MembreComite
        MembreComiteDTO membreComiteDTO = membreComiteMapper.toDto(membreComite);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restMembreComiteMockMvc
            .perform(
                put(ENTITY_API_URL_ID, membreComiteDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(membreComiteDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the MembreComite in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchMembreComite() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        membreComite.setId(longCount.incrementAndGet());

        // Create the MembreComite
        MembreComiteDTO membreComiteDTO = membreComiteMapper.toDto(membreComite);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restMembreComiteMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(membreComiteDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the MembreComite in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamMembreComite() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        membreComite.setId(longCount.incrementAndGet());

        // Create the MembreComite
        MembreComiteDTO membreComiteDTO = membreComiteMapper.toDto(membreComite);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restMembreComiteMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(membreComiteDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the MembreComite in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateMembreComiteWithPatch() throws Exception {
        // Initialize the database
        insertedMembreComite = membreComiteRepository.saveAndFlush(membreComite);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the membreComite using partial update
        MembreComite partialUpdatedMembreComite = new MembreComite();
        partialUpdatedMembreComite.setId(membreComite.getId());

        partialUpdatedMembreComite.fonction(UPDATED_FONCTION);

        restMembreComiteMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedMembreComite.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedMembreComite))
            )
            .andExpect(status().isOk());

        // Validate the MembreComite in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertMembreComiteUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedMembreComite, membreComite),
            getPersistedMembreComite(membreComite)
        );
    }

    @Test
    @Transactional
    void fullUpdateMembreComiteWithPatch() throws Exception {
        // Initialize the database
        insertedMembreComite = membreComiteRepository.saveAndFlush(membreComite);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the membreComite using partial update
        MembreComite partialUpdatedMembreComite = new MembreComite();
        partialUpdatedMembreComite.setId(membreComite.getId());

        partialUpdatedMembreComite
            .nomComplet(UPDATED_NOM_COMPLET)
            .fonction(UPDATED_FONCTION)
            .role(UPDATED_ROLE)
            .etablissement(UPDATED_ETABLISSEMENT)
            .email(UPDATED_EMAIL);

        restMembreComiteMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedMembreComite.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedMembreComite))
            )
            .andExpect(status().isOk());

        // Validate the MembreComite in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertMembreComiteUpdatableFieldsEquals(partialUpdatedMembreComite, getPersistedMembreComite(partialUpdatedMembreComite));
    }

    @Test
    @Transactional
    void patchNonExistingMembreComite() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        membreComite.setId(longCount.incrementAndGet());

        // Create the MembreComite
        MembreComiteDTO membreComiteDTO = membreComiteMapper.toDto(membreComite);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restMembreComiteMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, membreComiteDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(membreComiteDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the MembreComite in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchMembreComite() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        membreComite.setId(longCount.incrementAndGet());

        // Create the MembreComite
        MembreComiteDTO membreComiteDTO = membreComiteMapper.toDto(membreComite);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restMembreComiteMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(membreComiteDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the MembreComite in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamMembreComite() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        membreComite.setId(longCount.incrementAndGet());

        // Create the MembreComite
        MembreComiteDTO membreComiteDTO = membreComiteMapper.toDto(membreComite);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restMembreComiteMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(membreComiteDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the MembreComite in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteMembreComite() throws Exception {
        // Initialize the database
        insertedMembreComite = membreComiteRepository.saveAndFlush(membreComite);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the membreComite
        restMembreComiteMockMvc
            .perform(delete(ENTITY_API_URL_ID, membreComite.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return membreComiteRepository.count();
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

    protected MembreComite getPersistedMembreComite(MembreComite membreComite) {
        return membreComiteRepository.findById(membreComite.getId()).orElseThrow();
    }

    protected void assertPersistedMembreComiteToMatchAllProperties(MembreComite expectedMembreComite) {
        assertMembreComiteAllPropertiesEquals(expectedMembreComite, getPersistedMembreComite(expectedMembreComite));
    }

    protected void assertPersistedMembreComiteToMatchUpdatableProperties(MembreComite expectedMembreComite) {
        assertMembreComiteAllUpdatablePropertiesEquals(expectedMembreComite, getPersistedMembreComite(expectedMembreComite));
    }
}
