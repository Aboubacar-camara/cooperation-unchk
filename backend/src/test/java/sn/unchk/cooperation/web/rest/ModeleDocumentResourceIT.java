package sn.unchk.cooperation.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static sn.unchk.cooperation.domain.ModeleDocumentAsserts.*;
import static sn.unchk.cooperation.web.rest.TestUtil.createUpdateProxyForBean;

import jakarta.persistence.EntityManager;
import java.util.Base64;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import sn.unchk.cooperation.IntegrationTest;
import sn.unchk.cooperation.domain.ModeleDocument;
import sn.unchk.cooperation.domain.enumeration.TypeModele;
import sn.unchk.cooperation.security.AuthoritiesConstants;
import sn.unchk.cooperation.repository.ModeleDocumentRepository;
import sn.unchk.cooperation.service.dto.ModeleDocumentDTO;
import sn.unchk.cooperation.service.mapper.ModeleDocumentMapper;
import tools.jackson.databind.ObjectMapper;

/**
 * Integration tests for the {@link ModeleDocumentResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
// Les API métier sont réservées aux gestionnaires (voir SecurityConfiguration)
@WithMockUser(authorities = AuthoritiesConstants.GESTIONNAIRE)
class ModeleDocumentResourceIT {

    private static final String DEFAULT_TITRE = "AAAAAAAAAA";
    private static final String UPDATED_TITRE = "BBBBBBBBBB";

    private static final TypeModele DEFAULT_TYPE = TypeModele.MODELE_ACCORD;
    private static final TypeModele UPDATED_TYPE = TypeModele.MODELE_AVENANT;

    private static final byte[] DEFAULT_FICHIER = TestUtil.createByteArray(1, "0");
    private static final byte[] UPDATED_FICHIER = TestUtil.createByteArray(1, "1");
    private static final String DEFAULT_FICHIER_CONTENT_TYPE = "image/jpg";
    private static final String UPDATED_FICHIER_CONTENT_TYPE = "image/png";

    private static final Boolean DEFAULT_PUBLIE = false;
    private static final Boolean UPDATED_PUBLIE = true;

    private static final String ENTITY_API_URL = "/api/modele-documents";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);

    @Autowired
    private ObjectMapper om;

    @Autowired
    private ModeleDocumentRepository modeleDocumentRepository;

    @Autowired
    private ModeleDocumentMapper modeleDocumentMapper;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restModeleDocumentMockMvc;

    private ModeleDocument modeleDocument;

    private ModeleDocument insertedModeleDocument;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static ModeleDocument createEntity() {
        return new ModeleDocument()
            .titre(DEFAULT_TITRE)
            .type(DEFAULT_TYPE)
            .fichier(DEFAULT_FICHIER)
            .fichierContentType(DEFAULT_FICHIER_CONTENT_TYPE)
            .publie(DEFAULT_PUBLIE);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static ModeleDocument createUpdatedEntity() {
        return new ModeleDocument()
            .titre(UPDATED_TITRE)
            .type(UPDATED_TYPE)
            .fichier(UPDATED_FICHIER)
            .fichierContentType(UPDATED_FICHIER_CONTENT_TYPE)
            .publie(UPDATED_PUBLIE);
    }

    @BeforeEach
    void initTest() {
        modeleDocument = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedModeleDocument != null) {
            modeleDocumentRepository.delete(insertedModeleDocument);
            insertedModeleDocument = null;
        }
    }

    @Test
    @Transactional
    void createModeleDocument() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the ModeleDocument
        ModeleDocumentDTO modeleDocumentDTO = modeleDocumentMapper.toDto(modeleDocument);
        var returnedModeleDocumentDTO = om.readValue(
            restModeleDocumentMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(modeleDocumentDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            ModeleDocumentDTO.class
        );

        // Validate the ModeleDocument in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedModeleDocument = modeleDocumentMapper.toEntity(returnedModeleDocumentDTO);
        assertModeleDocumentUpdatableFieldsEquals(returnedModeleDocument, getPersistedModeleDocument(returnedModeleDocument));

        insertedModeleDocument = returnedModeleDocument;
    }

    @Test
    @Transactional
    void createModeleDocumentWithExistingId() throws Exception {
        // Create the ModeleDocument with an existing ID
        modeleDocument.setId(1L);
        ModeleDocumentDTO modeleDocumentDTO = modeleDocumentMapper.toDto(modeleDocument);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restModeleDocumentMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(modeleDocumentDTO)))
            .andExpect(status().isBadRequest());

        // Validate the ModeleDocument in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkTitreIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        modeleDocument.setTitre(null);

        // Create the ModeleDocument, which fails.
        ModeleDocumentDTO modeleDocumentDTO = modeleDocumentMapper.toDto(modeleDocument);

        restModeleDocumentMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(modeleDocumentDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkTypeIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        modeleDocument.setType(null);

        // Create the ModeleDocument, which fails.
        ModeleDocumentDTO modeleDocumentDTO = modeleDocumentMapper.toDto(modeleDocument);

        restModeleDocumentMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(modeleDocumentDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkPublieIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        modeleDocument.setPublie(null);

        // Create the ModeleDocument, which fails.
        ModeleDocumentDTO modeleDocumentDTO = modeleDocumentMapper.toDto(modeleDocument);

        restModeleDocumentMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(modeleDocumentDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllModeleDocuments() throws Exception {
        // Initialize the database
        insertedModeleDocument = modeleDocumentRepository.saveAndFlush(modeleDocument);

        // Get all the modeleDocumentList
        restModeleDocumentMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(modeleDocument.getId().intValue())))
            .andExpect(jsonPath("$.[*].titre").value(hasItem(DEFAULT_TITRE)))
            .andExpect(jsonPath("$.[*].type").value(hasItem(DEFAULT_TYPE.toString())))
            .andExpect(jsonPath("$.[*].fichierContentType").value(hasItem(DEFAULT_FICHIER_CONTENT_TYPE)))
            .andExpect(jsonPath("$.[*].fichier").value(hasItem(Base64.getEncoder().encodeToString(DEFAULT_FICHIER))))
            .andExpect(jsonPath("$.[*].publie").value(hasItem(DEFAULT_PUBLIE)));
    }

    @Test
    @Transactional
    void getModeleDocument() throws Exception {
        // Initialize the database
        insertedModeleDocument = modeleDocumentRepository.saveAndFlush(modeleDocument);

        // Get the modeleDocument
        restModeleDocumentMockMvc
            .perform(get(ENTITY_API_URL_ID, modeleDocument.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(modeleDocument.getId().intValue()))
            .andExpect(jsonPath("$.titre").value(DEFAULT_TITRE))
            .andExpect(jsonPath("$.type").value(DEFAULT_TYPE.toString()))
            .andExpect(jsonPath("$.fichierContentType").value(DEFAULT_FICHIER_CONTENT_TYPE))
            .andExpect(jsonPath("$.fichier").value(Base64.getEncoder().encodeToString(DEFAULT_FICHIER)))
            .andExpect(jsonPath("$.publie").value(DEFAULT_PUBLIE));
    }

    @Test
    @Transactional
    void getNonExistingModeleDocument() throws Exception {
        // Get the modeleDocument
        restModeleDocumentMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingModeleDocument() throws Exception {
        // Initialize the database
        insertedModeleDocument = modeleDocumentRepository.saveAndFlush(modeleDocument);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the modeleDocument
        ModeleDocument updatedModeleDocument = modeleDocumentRepository.findById(modeleDocument.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedModeleDocument are not directly saved in db
        em.detach(updatedModeleDocument);
        updatedModeleDocument
            .titre(UPDATED_TITRE)
            .type(UPDATED_TYPE)
            .fichier(UPDATED_FICHIER)
            .fichierContentType(UPDATED_FICHIER_CONTENT_TYPE)
            .publie(UPDATED_PUBLIE);
        ModeleDocumentDTO modeleDocumentDTO = modeleDocumentMapper.toDto(updatedModeleDocument);

        restModeleDocumentMockMvc
            .perform(
                put(ENTITY_API_URL_ID, modeleDocumentDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(modeleDocumentDTO))
            )
            .andExpect(status().isOk());

        // Validate the ModeleDocument in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedModeleDocumentToMatchAllProperties(updatedModeleDocument);
    }

    @Test
    @Transactional
    void putNonExistingModeleDocument() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        modeleDocument.setId(longCount.incrementAndGet());

        // Create the ModeleDocument
        ModeleDocumentDTO modeleDocumentDTO = modeleDocumentMapper.toDto(modeleDocument);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restModeleDocumentMockMvc
            .perform(
                put(ENTITY_API_URL_ID, modeleDocumentDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(modeleDocumentDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ModeleDocument in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchModeleDocument() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        modeleDocument.setId(longCount.incrementAndGet());

        // Create the ModeleDocument
        ModeleDocumentDTO modeleDocumentDTO = modeleDocumentMapper.toDto(modeleDocument);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restModeleDocumentMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(modeleDocumentDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ModeleDocument in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamModeleDocument() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        modeleDocument.setId(longCount.incrementAndGet());

        // Create the ModeleDocument
        ModeleDocumentDTO modeleDocumentDTO = modeleDocumentMapper.toDto(modeleDocument);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restModeleDocumentMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(modeleDocumentDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the ModeleDocument in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateModeleDocumentWithPatch() throws Exception {
        // Initialize the database
        insertedModeleDocument = modeleDocumentRepository.saveAndFlush(modeleDocument);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the modeleDocument using partial update
        ModeleDocument partialUpdatedModeleDocument = new ModeleDocument();
        partialUpdatedModeleDocument.setId(modeleDocument.getId());

        partialUpdatedModeleDocument.titre(UPDATED_TITRE);

        restModeleDocumentMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedModeleDocument.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedModeleDocument))
            )
            .andExpect(status().isOk());

        // Validate the ModeleDocument in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertModeleDocumentUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedModeleDocument, modeleDocument),
            getPersistedModeleDocument(modeleDocument)
        );
    }

    @Test
    @Transactional
    void fullUpdateModeleDocumentWithPatch() throws Exception {
        // Initialize the database
        insertedModeleDocument = modeleDocumentRepository.saveAndFlush(modeleDocument);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the modeleDocument using partial update
        ModeleDocument partialUpdatedModeleDocument = new ModeleDocument();
        partialUpdatedModeleDocument.setId(modeleDocument.getId());

        partialUpdatedModeleDocument
            .titre(UPDATED_TITRE)
            .type(UPDATED_TYPE)
            .fichier(UPDATED_FICHIER)
            .fichierContentType(UPDATED_FICHIER_CONTENT_TYPE)
            .publie(UPDATED_PUBLIE);

        restModeleDocumentMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedModeleDocument.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedModeleDocument))
            )
            .andExpect(status().isOk());

        // Validate the ModeleDocument in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertModeleDocumentUpdatableFieldsEquals(partialUpdatedModeleDocument, getPersistedModeleDocument(partialUpdatedModeleDocument));
    }

    @Test
    @Transactional
    void patchNonExistingModeleDocument() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        modeleDocument.setId(longCount.incrementAndGet());

        // Create the ModeleDocument
        ModeleDocumentDTO modeleDocumentDTO = modeleDocumentMapper.toDto(modeleDocument);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restModeleDocumentMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, modeleDocumentDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(modeleDocumentDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ModeleDocument in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchModeleDocument() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        modeleDocument.setId(longCount.incrementAndGet());

        // Create the ModeleDocument
        ModeleDocumentDTO modeleDocumentDTO = modeleDocumentMapper.toDto(modeleDocument);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restModeleDocumentMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(modeleDocumentDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ModeleDocument in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamModeleDocument() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        modeleDocument.setId(longCount.incrementAndGet());

        // Create the ModeleDocument
        ModeleDocumentDTO modeleDocumentDTO = modeleDocumentMapper.toDto(modeleDocument);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restModeleDocumentMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(modeleDocumentDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the ModeleDocument in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteModeleDocument() throws Exception {
        // Initialize the database
        insertedModeleDocument = modeleDocumentRepository.saveAndFlush(modeleDocument);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the modeleDocument
        restModeleDocumentMockMvc
            .perform(delete(ENTITY_API_URL_ID, modeleDocument.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return modeleDocumentRepository.count();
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

    protected ModeleDocument getPersistedModeleDocument(ModeleDocument modeleDocument) {
        return modeleDocumentRepository.findById(modeleDocument.getId()).orElseThrow();
    }

    protected void assertPersistedModeleDocumentToMatchAllProperties(ModeleDocument expectedModeleDocument) {
        assertModeleDocumentAllPropertiesEquals(expectedModeleDocument, getPersistedModeleDocument(expectedModeleDocument));
    }

    protected void assertPersistedModeleDocumentToMatchUpdatableProperties(ModeleDocument expectedModeleDocument) {
        assertModeleDocumentAllUpdatablePropertiesEquals(expectedModeleDocument, getPersistedModeleDocument(expectedModeleDocument));
    }
}
