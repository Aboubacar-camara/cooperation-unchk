package sn.unchk.cooperation.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static sn.unchk.cooperation.domain.DocumentAccordAsserts.*;
import static sn.unchk.cooperation.web.rest.TestUtil.createUpdateProxyForBean;

import jakarta.persistence.EntityManager;
import java.util.ArrayList;
import java.util.Base64;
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
import sn.unchk.cooperation.domain.DocumentAccord;
import sn.unchk.cooperation.domain.enumeration.TypeDocument;
import sn.unchk.cooperation.security.AuthoritiesConstants;
import sn.unchk.cooperation.repository.DocumentAccordRepository;
import sn.unchk.cooperation.service.DocumentAccordService;
import sn.unchk.cooperation.service.dto.DocumentAccordDTO;
import sn.unchk.cooperation.service.mapper.DocumentAccordMapper;
import tools.jackson.databind.ObjectMapper;

/**
 * Integration tests for the {@link DocumentAccordResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
// Les API métier sont réservées aux gestionnaires (voir SecurityConfiguration)
@WithMockUser(authorities = AuthoritiesConstants.GESTIONNAIRE)
class DocumentAccordResourceIT {

    private static final String DEFAULT_NOM_FICHIER = "AAAAAAAAAA";
    private static final String UPDATED_NOM_FICHIER = "BBBBBBBBBB";

    private static final TypeDocument DEFAULT_TYPE_DOCUMENT = TypeDocument.VERSION_SIGNEE;
    private static final TypeDocument UPDATED_TYPE_DOCUMENT = TypeDocument.AVENANT;

    private static final byte[] DEFAULT_FICHIER = TestUtil.createByteArray(1, "0");
    private static final byte[] UPDATED_FICHIER = TestUtil.createByteArray(1, "1");
    private static final String DEFAULT_FICHIER_CONTENT_TYPE = "image/jpg";
    private static final String UPDATED_FICHIER_CONTENT_TYPE = "image/png";

    private static final String ENTITY_API_URL = "/api/document-accords";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);

    @Autowired
    private ObjectMapper om;

    @Autowired
    private DocumentAccordRepository documentAccordRepository;

    @Mock
    private DocumentAccordRepository documentAccordRepositoryMock;

    @Autowired
    private DocumentAccordMapper documentAccordMapper;

    @Mock
    private DocumentAccordService documentAccordServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restDocumentAccordMockMvc;

    private DocumentAccord documentAccord;

    private DocumentAccord insertedDocumentAccord;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static DocumentAccord createEntity(EntityManager em) {
        DocumentAccord documentAccord = new DocumentAccord()
            .nomFichier(DEFAULT_NOM_FICHIER)
            .typeDocument(DEFAULT_TYPE_DOCUMENT)
            .fichier(DEFAULT_FICHIER)
            .fichierContentType(DEFAULT_FICHIER_CONTENT_TYPE);
        // Add required entity
        Accord accord;
        if (TestUtil.findAll(em, Accord.class).isEmpty()) {
            accord = AccordResourceIT.createEntity(em);
            em.persist(accord);
            em.flush();
        } else {
            accord = TestUtil.findAll(em, Accord.class).getFirst();
        }
        documentAccord.setAccord(accord);
        return documentAccord;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static DocumentAccord createUpdatedEntity(EntityManager em) {
        DocumentAccord updatedDocumentAccord = new DocumentAccord()
            .nomFichier(UPDATED_NOM_FICHIER)
            .typeDocument(UPDATED_TYPE_DOCUMENT)
            .fichier(UPDATED_FICHIER)
            .fichierContentType(UPDATED_FICHIER_CONTENT_TYPE);
        // Add required entity
        Accord accord;
        if (TestUtil.findAll(em, Accord.class).isEmpty()) {
            accord = AccordResourceIT.createUpdatedEntity(em);
            em.persist(accord);
            em.flush();
        } else {
            accord = TestUtil.findAll(em, Accord.class).getFirst();
        }
        updatedDocumentAccord.setAccord(accord);
        return updatedDocumentAccord;
    }

    @BeforeEach
    void initTest() {
        documentAccord = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedDocumentAccord != null) {
            documentAccordRepository.delete(insertedDocumentAccord);
            insertedDocumentAccord = null;
        }
    }

    @Test
    @Transactional
    void createDocumentAccord() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the DocumentAccord
        DocumentAccordDTO documentAccordDTO = documentAccordMapper.toDto(documentAccord);
        var returnedDocumentAccordDTO = om.readValue(
            restDocumentAccordMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(documentAccordDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            DocumentAccordDTO.class
        );

        // Validate the DocumentAccord in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedDocumentAccord = documentAccordMapper.toEntity(returnedDocumentAccordDTO);
        assertDocumentAccordUpdatableFieldsEquals(returnedDocumentAccord, getPersistedDocumentAccord(returnedDocumentAccord));

        insertedDocumentAccord = returnedDocumentAccord;
    }

    @Test
    @Transactional
    void createDocumentAccordWithExistingId() throws Exception {
        // Create the DocumentAccord with an existing ID
        documentAccord.setId(1L);
        DocumentAccordDTO documentAccordDTO = documentAccordMapper.toDto(documentAccord);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restDocumentAccordMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(documentAccordDTO)))
            .andExpect(status().isBadRequest());

        // Validate the DocumentAccord in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkNomFichierIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        documentAccord.setNomFichier(null);

        // Create the DocumentAccord, which fails.
        DocumentAccordDTO documentAccordDTO = documentAccordMapper.toDto(documentAccord);

        restDocumentAccordMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(documentAccordDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkTypeDocumentIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        documentAccord.setTypeDocument(null);

        // Create the DocumentAccord, which fails.
        DocumentAccordDTO documentAccordDTO = documentAccordMapper.toDto(documentAccord);

        restDocumentAccordMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(documentAccordDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllDocumentAccords() throws Exception {
        // Initialize the database
        insertedDocumentAccord = documentAccordRepository.saveAndFlush(documentAccord);

        // Get all the documentAccordList
        restDocumentAccordMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(documentAccord.getId().intValue())))
            .andExpect(jsonPath("$.[*].nomFichier").value(hasItem(DEFAULT_NOM_FICHIER)))
            .andExpect(jsonPath("$.[*].typeDocument").value(hasItem(DEFAULT_TYPE_DOCUMENT.toString())))
            .andExpect(jsonPath("$.[*].fichierContentType").value(hasItem(DEFAULT_FICHIER_CONTENT_TYPE)))
            .andExpect(jsonPath("$.[*].fichier").value(hasItem(Base64.getEncoder().encodeToString(DEFAULT_FICHIER))));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllDocumentAccordsWithEagerRelationshipsIsEnabled() throws Exception {
        when(documentAccordServiceMock.findAllWithEagerRelationships()).thenReturn(new ArrayList<>());

        restDocumentAccordMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(documentAccordServiceMock, times(1)).findAllWithEagerRelationships();
    }

    @SuppressWarnings({ "unchecked" })
    void getAllDocumentAccordsWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(documentAccordServiceMock.findAllWithEagerRelationships()).thenReturn(new ArrayList<>());

        restDocumentAccordMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(documentAccordRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getDocumentAccord() throws Exception {
        // Initialize the database
        insertedDocumentAccord = documentAccordRepository.saveAndFlush(documentAccord);

        // Get the documentAccord
        restDocumentAccordMockMvc
            .perform(get(ENTITY_API_URL_ID, documentAccord.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(documentAccord.getId().intValue()))
            .andExpect(jsonPath("$.nomFichier").value(DEFAULT_NOM_FICHIER))
            .andExpect(jsonPath("$.typeDocument").value(DEFAULT_TYPE_DOCUMENT.toString()))
            .andExpect(jsonPath("$.fichierContentType").value(DEFAULT_FICHIER_CONTENT_TYPE))
            .andExpect(jsonPath("$.fichier").value(Base64.getEncoder().encodeToString(DEFAULT_FICHIER)));
    }

    @Test
    @Transactional
    void getNonExistingDocumentAccord() throws Exception {
        // Get the documentAccord
        restDocumentAccordMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingDocumentAccord() throws Exception {
        // Initialize the database
        insertedDocumentAccord = documentAccordRepository.saveAndFlush(documentAccord);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the documentAccord
        DocumentAccord updatedDocumentAccord = documentAccordRepository.findById(documentAccord.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedDocumentAccord are not directly saved in db
        em.detach(updatedDocumentAccord);
        updatedDocumentAccord
            .nomFichier(UPDATED_NOM_FICHIER)
            .typeDocument(UPDATED_TYPE_DOCUMENT)
            .fichier(UPDATED_FICHIER)
            .fichierContentType(UPDATED_FICHIER_CONTENT_TYPE);
        DocumentAccordDTO documentAccordDTO = documentAccordMapper.toDto(updatedDocumentAccord);

        restDocumentAccordMockMvc
            .perform(
                put(ENTITY_API_URL_ID, documentAccordDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(documentAccordDTO))
            )
            .andExpect(status().isOk());

        // Validate the DocumentAccord in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedDocumentAccordToMatchAllProperties(updatedDocumentAccord);
    }

    @Test
    @Transactional
    void putNonExistingDocumentAccord() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        documentAccord.setId(longCount.incrementAndGet());

        // Create the DocumentAccord
        DocumentAccordDTO documentAccordDTO = documentAccordMapper.toDto(documentAccord);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restDocumentAccordMockMvc
            .perform(
                put(ENTITY_API_URL_ID, documentAccordDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(documentAccordDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the DocumentAccord in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchDocumentAccord() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        documentAccord.setId(longCount.incrementAndGet());

        // Create the DocumentAccord
        DocumentAccordDTO documentAccordDTO = documentAccordMapper.toDto(documentAccord);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restDocumentAccordMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(documentAccordDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the DocumentAccord in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamDocumentAccord() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        documentAccord.setId(longCount.incrementAndGet());

        // Create the DocumentAccord
        DocumentAccordDTO documentAccordDTO = documentAccordMapper.toDto(documentAccord);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restDocumentAccordMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(documentAccordDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the DocumentAccord in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateDocumentAccordWithPatch() throws Exception {
        // Initialize the database
        insertedDocumentAccord = documentAccordRepository.saveAndFlush(documentAccord);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the documentAccord using partial update
        DocumentAccord partialUpdatedDocumentAccord = new DocumentAccord();
        partialUpdatedDocumentAccord.setId(documentAccord.getId());

        partialUpdatedDocumentAccord.nomFichier(UPDATED_NOM_FICHIER);

        restDocumentAccordMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedDocumentAccord.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedDocumentAccord))
            )
            .andExpect(status().isOk());

        // Validate the DocumentAccord in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertDocumentAccordUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedDocumentAccord, documentAccord),
            getPersistedDocumentAccord(documentAccord)
        );
    }

    @Test
    @Transactional
    void fullUpdateDocumentAccordWithPatch() throws Exception {
        // Initialize the database
        insertedDocumentAccord = documentAccordRepository.saveAndFlush(documentAccord);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the documentAccord using partial update
        DocumentAccord partialUpdatedDocumentAccord = new DocumentAccord();
        partialUpdatedDocumentAccord.setId(documentAccord.getId());

        partialUpdatedDocumentAccord
            .nomFichier(UPDATED_NOM_FICHIER)
            .typeDocument(UPDATED_TYPE_DOCUMENT)
            .fichier(UPDATED_FICHIER)
            .fichierContentType(UPDATED_FICHIER_CONTENT_TYPE);

        restDocumentAccordMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedDocumentAccord.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedDocumentAccord))
            )
            .andExpect(status().isOk());

        // Validate the DocumentAccord in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertDocumentAccordUpdatableFieldsEquals(partialUpdatedDocumentAccord, getPersistedDocumentAccord(partialUpdatedDocumentAccord));
    }

    @Test
    @Transactional
    void patchNonExistingDocumentAccord() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        documentAccord.setId(longCount.incrementAndGet());

        // Create the DocumentAccord
        DocumentAccordDTO documentAccordDTO = documentAccordMapper.toDto(documentAccord);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restDocumentAccordMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, documentAccordDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(documentAccordDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the DocumentAccord in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchDocumentAccord() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        documentAccord.setId(longCount.incrementAndGet());

        // Create the DocumentAccord
        DocumentAccordDTO documentAccordDTO = documentAccordMapper.toDto(documentAccord);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restDocumentAccordMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(documentAccordDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the DocumentAccord in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamDocumentAccord() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        documentAccord.setId(longCount.incrementAndGet());

        // Create the DocumentAccord
        DocumentAccordDTO documentAccordDTO = documentAccordMapper.toDto(documentAccord);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restDocumentAccordMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(documentAccordDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the DocumentAccord in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteDocumentAccord() throws Exception {
        // Initialize the database
        insertedDocumentAccord = documentAccordRepository.saveAndFlush(documentAccord);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the documentAccord
        restDocumentAccordMockMvc
            .perform(delete(ENTITY_API_URL_ID, documentAccord.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return documentAccordRepository.count();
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

    protected DocumentAccord getPersistedDocumentAccord(DocumentAccord documentAccord) {
        return documentAccordRepository.findById(documentAccord.getId()).orElseThrow();
    }

    protected void assertPersistedDocumentAccordToMatchAllProperties(DocumentAccord expectedDocumentAccord) {
        assertDocumentAccordAllPropertiesEquals(expectedDocumentAccord, getPersistedDocumentAccord(expectedDocumentAccord));
    }

    protected void assertPersistedDocumentAccordToMatchUpdatableProperties(DocumentAccord expectedDocumentAccord) {
        assertDocumentAccordAllUpdatablePropertiesEquals(expectedDocumentAccord, getPersistedDocumentAccord(expectedDocumentAccord));
    }
}
