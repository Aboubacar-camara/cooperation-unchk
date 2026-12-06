package sn.unchk.cooperation.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static sn.unchk.cooperation.domain.AccordAsserts.*;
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
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import sn.unchk.cooperation.IntegrationTest;
import sn.unchk.cooperation.domain.Accord;
import sn.unchk.cooperation.domain.Accord;
import sn.unchk.cooperation.domain.Partenaire;
import sn.unchk.cooperation.domain.enumeration.DomaineCooperation;
import sn.unchk.cooperation.domain.enumeration.Reconduction;
import sn.unchk.cooperation.domain.enumeration.StatutAccord;
import sn.unchk.cooperation.domain.enumeration.TypeAccord;
import sn.unchk.cooperation.security.AuthoritiesConstants;
import sn.unchk.cooperation.repository.AccordRepository;
import sn.unchk.cooperation.service.AccordService;
import sn.unchk.cooperation.service.dto.AccordDTO;
import sn.unchk.cooperation.service.mapper.AccordMapper;
import tools.jackson.databind.ObjectMapper;

/**
 * Integration tests for the {@link AccordResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
// Les API métier sont réservées aux gestionnaires (voir SecurityConfiguration)
@WithMockUser(authorities = AuthoritiesConstants.GESTIONNAIRE)
class AccordResourceIT {

    private static final String DEFAULT_REFERENCE = "AAAAAAAAAA";
    private static final String UPDATED_REFERENCE = "BBBBBBBBBB";

    private static final String DEFAULT_INTITULE = "AAAAAAAAAA";
    private static final String UPDATED_INTITULE = "BBBBBBBBBB";

    private static final TypeAccord DEFAULT_TYPE = TypeAccord.ACCORD_CADRE;
    private static final TypeAccord UPDATED_TYPE = TypeAccord.CONVENTION_SPECIFIQUE;

    private static final DomaineCooperation DEFAULT_DOMAINE = DomaineCooperation.FORMATION;
    private static final DomaineCooperation UPDATED_DOMAINE = DomaineCooperation.RECHERCHE;

    private static final String DEFAULT_OBJET = "AAAAAAAAAA";
    private static final String UPDATED_OBJET = "BBBBBBBBBB";

    private static final LocalDate DEFAULT_DATE_SIGNATURE = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_DATE_SIGNATURE = LocalDate.parse("2023-12-21");
    private static final LocalDate SMALLER_DATE_SIGNATURE = LocalDate.ofEpochDay(-1L);

    private static final LocalDate DEFAULT_DATE_ENTREE_VIGUEUR = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_DATE_ENTREE_VIGUEUR = LocalDate.parse("2023-12-21");
    private static final LocalDate SMALLER_DATE_ENTREE_VIGUEUR = LocalDate.ofEpochDay(-1L);

    // Règle métier : la date de fin doit être postérieure à la date de signature.
    // Dates de fin lointaines pour que le statut recalculé reste celui attendu (pas d'« échéance proche »).
    private static final LocalDate DEFAULT_DATE_FIN = LocalDate.now().plusYears(3);
    private static final LocalDate UPDATED_DATE_FIN = LocalDate.now().plusYears(5);
    private static final LocalDate SMALLER_DATE_FIN = LocalDate.ofEpochDay(-1L);

    private static final Reconduction DEFAULT_RECONDUCTION = Reconduction.AUCUNE;
    private static final Reconduction UPDATED_RECONDUCTION = Reconduction.TACITE;

    private static final StatutAccord DEFAULT_STATUT = StatutAccord.EN_NEGOCIATION;
    private static final StatutAccord UPDATED_STATUT = StatutAccord.ACTIF;

    private static final Boolean DEFAULT_VISIBLE_PUBLIC = false;
    private static final Boolean UPDATED_VISIBLE_PUBLIC = true;

    private static final String ENTITY_API_URL = "/api/accords";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);

    @Autowired
    private ObjectMapper om;

    @Autowired
    private AccordRepository accordRepository;

    @Mock
    private AccordRepository accordRepositoryMock;

    @Autowired
    private AccordMapper accordMapper;

    @Mock
    private AccordService accordServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restAccordMockMvc;

    private Accord accord;

    private Accord insertedAccord;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Accord createEntity(EntityManager em) {
        Accord accord = new Accord()
            .reference(DEFAULT_REFERENCE)
            .intitule(DEFAULT_INTITULE)
            .type(DEFAULT_TYPE)
            .domaine(DEFAULT_DOMAINE)
            .objet(DEFAULT_OBJET)
            .dateSignature(DEFAULT_DATE_SIGNATURE)
            .dateEntreeVigueur(DEFAULT_DATE_ENTREE_VIGUEUR)
            .dateFin(DEFAULT_DATE_FIN)
            .reconduction(DEFAULT_RECONDUCTION)
            .statut(DEFAULT_STATUT)
            .visiblePublic(DEFAULT_VISIBLE_PUBLIC);
        // Add required entity
        Partenaire partenaire;
        if (TestUtil.findAll(em, Partenaire.class).isEmpty()) {
            partenaire = PartenaireResourceIT.createEntity();
            em.persist(partenaire);
            em.flush();
        } else {
            partenaire = TestUtil.findAll(em, Partenaire.class).getFirst();
        }
        accord.setPartenaire(partenaire);
        return accord;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Accord createUpdatedEntity(EntityManager em) {
        Accord updatedAccord = new Accord()
            .reference(UPDATED_REFERENCE)
            .intitule(UPDATED_INTITULE)
            .type(UPDATED_TYPE)
            .domaine(UPDATED_DOMAINE)
            .objet(UPDATED_OBJET)
            .dateSignature(UPDATED_DATE_SIGNATURE)
            .dateEntreeVigueur(UPDATED_DATE_ENTREE_VIGUEUR)
            .dateFin(UPDATED_DATE_FIN)
            .reconduction(UPDATED_RECONDUCTION)
            .statut(UPDATED_STATUT)
            .visiblePublic(UPDATED_VISIBLE_PUBLIC);
        // Add required entity
        Partenaire partenaire;
        if (TestUtil.findAll(em, Partenaire.class).isEmpty()) {
            partenaire = PartenaireResourceIT.createUpdatedEntity();
            em.persist(partenaire);
            em.flush();
        } else {
            partenaire = TestUtil.findAll(em, Partenaire.class).getFirst();
        }
        updatedAccord.setPartenaire(partenaire);
        return updatedAccord;
    }

    @BeforeEach
    void initTest() {
        accord = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedAccord != null) {
            accordRepository.delete(insertedAccord);
            insertedAccord = null;
        }
    }

    @Test
    @Transactional
    void createAccord() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Accord
        AccordDTO accordDTO = accordMapper.toDto(accord);
        var returnedAccordDTO = om.readValue(
            restAccordMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(accordDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            AccordDTO.class
        );

        // Validate the Accord in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedAccord = accordMapper.toEntity(returnedAccordDTO);
        assertAccordUpdatableFieldsEquals(returnedAccord, getPersistedAccord(returnedAccord));

        insertedAccord = returnedAccord;
    }

    @Test
    @Transactional
    void createAccordWithExistingId() throws Exception {
        // Create the Accord with an existing ID
        accord.setId(1L);
        AccordDTO accordDTO = accordMapper.toDto(accord);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restAccordMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(accordDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Accord in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkReferenceIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        accord.setReference(null);

        // Create the Accord, which fails.
        AccordDTO accordDTO = accordMapper.toDto(accord);

        restAccordMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(accordDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkIntituleIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        accord.setIntitule(null);

        // Create the Accord, which fails.
        AccordDTO accordDTO = accordMapper.toDto(accord);

        restAccordMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(accordDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkTypeIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        accord.setType(null);

        // Create the Accord, which fails.
        AccordDTO accordDTO = accordMapper.toDto(accord);

        restAccordMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(accordDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkDomaineIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        accord.setDomaine(null);

        // Create the Accord, which fails.
        AccordDTO accordDTO = accordMapper.toDto(accord);

        restAccordMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(accordDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkDateSignatureIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        accord.setDateSignature(null);

        // Create the Accord, which fails.
        AccordDTO accordDTO = accordMapper.toDto(accord);

        restAccordMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(accordDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkReconductionIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        accord.setReconduction(null);

        // Create the Accord, which fails.
        AccordDTO accordDTO = accordMapper.toDto(accord);

        restAccordMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(accordDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkStatutIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        accord.setStatut(null);

        // Create the Accord, which fails.
        AccordDTO accordDTO = accordMapper.toDto(accord);

        restAccordMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(accordDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkVisiblePublicIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        accord.setVisiblePublic(null);

        // Create the Accord, which fails.
        AccordDTO accordDTO = accordMapper.toDto(accord);

        restAccordMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(accordDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllAccords() throws Exception {
        // Initialize the database
        insertedAccord = accordRepository.saveAndFlush(accord);

        // Get all the accordList
        restAccordMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(accord.getId().intValue())))
            .andExpect(jsonPath("$.[*].reference").value(hasItem(DEFAULT_REFERENCE)))
            .andExpect(jsonPath("$.[*].intitule").value(hasItem(DEFAULT_INTITULE)))
            .andExpect(jsonPath("$.[*].type").value(hasItem(DEFAULT_TYPE.toString())))
            .andExpect(jsonPath("$.[*].domaine").value(hasItem(DEFAULT_DOMAINE.toString())))
            .andExpect(jsonPath("$.[*].objet").value(hasItem(DEFAULT_OBJET)))
            .andExpect(jsonPath("$.[*].dateSignature").value(hasItem(DEFAULT_DATE_SIGNATURE.toString())))
            .andExpect(jsonPath("$.[*].dateEntreeVigueur").value(hasItem(DEFAULT_DATE_ENTREE_VIGUEUR.toString())))
            .andExpect(jsonPath("$.[*].dateFin").value(hasItem(DEFAULT_DATE_FIN.toString())))
            .andExpect(jsonPath("$.[*].reconduction").value(hasItem(DEFAULT_RECONDUCTION.toString())))
            .andExpect(jsonPath("$.[*].statut").value(hasItem(DEFAULT_STATUT.toString())))
            .andExpect(jsonPath("$.[*].visiblePublic").value(hasItem(DEFAULT_VISIBLE_PUBLIC)));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllAccordsWithEagerRelationshipsIsEnabled() throws Exception {
        when(accordServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restAccordMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(accordServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllAccordsWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(accordServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restAccordMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(accordRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getAccord() throws Exception {
        // Initialize the database
        insertedAccord = accordRepository.saveAndFlush(accord);

        // Get the accord
        restAccordMockMvc
            .perform(get(ENTITY_API_URL_ID, accord.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(accord.getId().intValue()))
            .andExpect(jsonPath("$.reference").value(DEFAULT_REFERENCE))
            .andExpect(jsonPath("$.intitule").value(DEFAULT_INTITULE))
            .andExpect(jsonPath("$.type").value(DEFAULT_TYPE.toString()))
            .andExpect(jsonPath("$.domaine").value(DEFAULT_DOMAINE.toString()))
            .andExpect(jsonPath("$.objet").value(DEFAULT_OBJET))
            .andExpect(jsonPath("$.dateSignature").value(DEFAULT_DATE_SIGNATURE.toString()))
            .andExpect(jsonPath("$.dateEntreeVigueur").value(DEFAULT_DATE_ENTREE_VIGUEUR.toString()))
            .andExpect(jsonPath("$.dateFin").value(DEFAULT_DATE_FIN.toString()))
            .andExpect(jsonPath("$.reconduction").value(DEFAULT_RECONDUCTION.toString()))
            .andExpect(jsonPath("$.statut").value(DEFAULT_STATUT.toString()))
            .andExpect(jsonPath("$.visiblePublic").value(DEFAULT_VISIBLE_PUBLIC));
    }

    @Test
    @Transactional
    void getAccordsByIdFiltering() throws Exception {
        // Initialize the database
        insertedAccord = accordRepository.saveAndFlush(accord);

        Long id = accord.getId();

        defaultAccordFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultAccordFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultAccordFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllAccordsByReferenceIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedAccord = accordRepository.saveAndFlush(accord);

        // Get all the accordList where reference equals to
        defaultAccordFiltering("reference.equals=" + DEFAULT_REFERENCE, "reference.equals=" + UPDATED_REFERENCE);
    }

    @Test
    @Transactional
    void getAllAccordsByReferenceIsInShouldWork() throws Exception {
        // Initialize the database
        insertedAccord = accordRepository.saveAndFlush(accord);

        // Get all the accordList where reference in
        defaultAccordFiltering("reference.in=" + DEFAULT_REFERENCE + "," + UPDATED_REFERENCE, "reference.in=" + UPDATED_REFERENCE);
    }

    @Test
    @Transactional
    void getAllAccordsByReferenceIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedAccord = accordRepository.saveAndFlush(accord);

        // Get all the accordList where reference is not null
        defaultAccordFiltering("reference.specified=true", "reference.specified=false");
    }

    @Test
    @Transactional
    void getAllAccordsByReferenceContainsSomething() throws Exception {
        // Initialize the database
        insertedAccord = accordRepository.saveAndFlush(accord);

        // Get all the accordList where reference contains
        defaultAccordFiltering("reference.contains=" + DEFAULT_REFERENCE, "reference.contains=" + UPDATED_REFERENCE);
    }

    @Test
    @Transactional
    void getAllAccordsByReferenceNotContainsSomething() throws Exception {
        // Initialize the database
        insertedAccord = accordRepository.saveAndFlush(accord);

        // Get all the accordList where reference does not contain
        defaultAccordFiltering("reference.doesNotContain=" + UPDATED_REFERENCE, "reference.doesNotContain=" + DEFAULT_REFERENCE);
    }

    @Test
    @Transactional
    void getAllAccordsByIntituleIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedAccord = accordRepository.saveAndFlush(accord);

        // Get all the accordList where intitule equals to
        defaultAccordFiltering("intitule.equals=" + DEFAULT_INTITULE, "intitule.equals=" + UPDATED_INTITULE);
    }

    @Test
    @Transactional
    void getAllAccordsByIntituleIsInShouldWork() throws Exception {
        // Initialize the database
        insertedAccord = accordRepository.saveAndFlush(accord);

        // Get all the accordList where intitule in
        defaultAccordFiltering("intitule.in=" + DEFAULT_INTITULE + "," + UPDATED_INTITULE, "intitule.in=" + UPDATED_INTITULE);
    }

    @Test
    @Transactional
    void getAllAccordsByIntituleIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedAccord = accordRepository.saveAndFlush(accord);

        // Get all the accordList where intitule is not null
        defaultAccordFiltering("intitule.specified=true", "intitule.specified=false");
    }

    @Test
    @Transactional
    void getAllAccordsByIntituleContainsSomething() throws Exception {
        // Initialize the database
        insertedAccord = accordRepository.saveAndFlush(accord);

        // Get all the accordList where intitule contains
        defaultAccordFiltering("intitule.contains=" + DEFAULT_INTITULE, "intitule.contains=" + UPDATED_INTITULE);
    }

    @Test
    @Transactional
    void getAllAccordsByIntituleNotContainsSomething() throws Exception {
        // Initialize the database
        insertedAccord = accordRepository.saveAndFlush(accord);

        // Get all the accordList where intitule does not contain
        defaultAccordFiltering("intitule.doesNotContain=" + UPDATED_INTITULE, "intitule.doesNotContain=" + DEFAULT_INTITULE);
    }

    @Test
    @Transactional
    void getAllAccordsByTypeIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedAccord = accordRepository.saveAndFlush(accord);

        // Get all the accordList where type equals to
        defaultAccordFiltering("type.equals=" + DEFAULT_TYPE, "type.equals=" + UPDATED_TYPE);
    }

    @Test
    @Transactional
    void getAllAccordsByTypeIsInShouldWork() throws Exception {
        // Initialize the database
        insertedAccord = accordRepository.saveAndFlush(accord);

        // Get all the accordList where type in
        defaultAccordFiltering("type.in=" + DEFAULT_TYPE + "," + UPDATED_TYPE, "type.in=" + UPDATED_TYPE);
    }

    @Test
    @Transactional
    void getAllAccordsByTypeIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedAccord = accordRepository.saveAndFlush(accord);

        // Get all the accordList where type is not null
        defaultAccordFiltering("type.specified=true", "type.specified=false");
    }

    @Test
    @Transactional
    void getAllAccordsByDomaineIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedAccord = accordRepository.saveAndFlush(accord);

        // Get all the accordList where domaine equals to
        defaultAccordFiltering("domaine.equals=" + DEFAULT_DOMAINE, "domaine.equals=" + UPDATED_DOMAINE);
    }

    @Test
    @Transactional
    void getAllAccordsByDomaineIsInShouldWork() throws Exception {
        // Initialize the database
        insertedAccord = accordRepository.saveAndFlush(accord);

        // Get all the accordList where domaine in
        defaultAccordFiltering("domaine.in=" + DEFAULT_DOMAINE + "," + UPDATED_DOMAINE, "domaine.in=" + UPDATED_DOMAINE);
    }

    @Test
    @Transactional
    void getAllAccordsByDomaineIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedAccord = accordRepository.saveAndFlush(accord);

        // Get all the accordList where domaine is not null
        defaultAccordFiltering("domaine.specified=true", "domaine.specified=false");
    }

    @Test
    @Transactional
    void getAllAccordsByDateSignatureIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedAccord = accordRepository.saveAndFlush(accord);

        // Get all the accordList where dateSignature equals to
        defaultAccordFiltering("dateSignature.equals=" + DEFAULT_DATE_SIGNATURE, "dateSignature.equals=" + UPDATED_DATE_SIGNATURE);
    }

    @Test
    @Transactional
    void getAllAccordsByDateSignatureIsInShouldWork() throws Exception {
        // Initialize the database
        insertedAccord = accordRepository.saveAndFlush(accord);

        // Get all the accordList where dateSignature in
        defaultAccordFiltering(
            "dateSignature.in=" + DEFAULT_DATE_SIGNATURE + "," + UPDATED_DATE_SIGNATURE,
            "dateSignature.in=" + UPDATED_DATE_SIGNATURE
        );
    }

    @Test
    @Transactional
    void getAllAccordsByDateSignatureIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedAccord = accordRepository.saveAndFlush(accord);

        // Get all the accordList where dateSignature is not null
        defaultAccordFiltering("dateSignature.specified=true", "dateSignature.specified=false");
    }

    @Test
    @Transactional
    void getAllAccordsByDateSignatureIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedAccord = accordRepository.saveAndFlush(accord);

        // Get all the accordList where dateSignature is greater than or equal to
        defaultAccordFiltering(
            "dateSignature.greaterThanOrEqual=" + DEFAULT_DATE_SIGNATURE,
            "dateSignature.greaterThanOrEqual=" + UPDATED_DATE_SIGNATURE
        );
    }

    @Test
    @Transactional
    void getAllAccordsByDateSignatureIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedAccord = accordRepository.saveAndFlush(accord);

        // Get all the accordList where dateSignature is less than or equal to
        defaultAccordFiltering(
            "dateSignature.lessThanOrEqual=" + DEFAULT_DATE_SIGNATURE,
            "dateSignature.lessThanOrEqual=" + SMALLER_DATE_SIGNATURE
        );
    }

    @Test
    @Transactional
    void getAllAccordsByDateSignatureIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedAccord = accordRepository.saveAndFlush(accord);

        // Get all the accordList where dateSignature is less than
        defaultAccordFiltering("dateSignature.lessThan=" + UPDATED_DATE_SIGNATURE, "dateSignature.lessThan=" + DEFAULT_DATE_SIGNATURE);
    }

    @Test
    @Transactional
    void getAllAccordsByDateSignatureIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedAccord = accordRepository.saveAndFlush(accord);

        // Get all the accordList where dateSignature is greater than
        defaultAccordFiltering(
            "dateSignature.greaterThan=" + SMALLER_DATE_SIGNATURE,
            "dateSignature.greaterThan=" + DEFAULT_DATE_SIGNATURE
        );
    }

    @Test
    @Transactional
    void getAllAccordsByDateEntreeVigueurIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedAccord = accordRepository.saveAndFlush(accord);

        // Get all the accordList where dateEntreeVigueur equals to
        defaultAccordFiltering(
            "dateEntreeVigueur.equals=" + DEFAULT_DATE_ENTREE_VIGUEUR,
            "dateEntreeVigueur.equals=" + UPDATED_DATE_ENTREE_VIGUEUR
        );
    }

    @Test
    @Transactional
    void getAllAccordsByDateEntreeVigueurIsInShouldWork() throws Exception {
        // Initialize the database
        insertedAccord = accordRepository.saveAndFlush(accord);

        // Get all the accordList where dateEntreeVigueur in
        defaultAccordFiltering(
            "dateEntreeVigueur.in=" + DEFAULT_DATE_ENTREE_VIGUEUR + "," + UPDATED_DATE_ENTREE_VIGUEUR,
            "dateEntreeVigueur.in=" + UPDATED_DATE_ENTREE_VIGUEUR
        );
    }

    @Test
    @Transactional
    void getAllAccordsByDateEntreeVigueurIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedAccord = accordRepository.saveAndFlush(accord);

        // Get all the accordList where dateEntreeVigueur is not null
        defaultAccordFiltering("dateEntreeVigueur.specified=true", "dateEntreeVigueur.specified=false");
    }

    @Test
    @Transactional
    void getAllAccordsByDateEntreeVigueurIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedAccord = accordRepository.saveAndFlush(accord);

        // Get all the accordList where dateEntreeVigueur is greater than or equal to
        defaultAccordFiltering(
            "dateEntreeVigueur.greaterThanOrEqual=" + DEFAULT_DATE_ENTREE_VIGUEUR,
            "dateEntreeVigueur.greaterThanOrEqual=" + UPDATED_DATE_ENTREE_VIGUEUR
        );
    }

    @Test
    @Transactional
    void getAllAccordsByDateEntreeVigueurIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedAccord = accordRepository.saveAndFlush(accord);

        // Get all the accordList where dateEntreeVigueur is less than or equal to
        defaultAccordFiltering(
            "dateEntreeVigueur.lessThanOrEqual=" + DEFAULT_DATE_ENTREE_VIGUEUR,
            "dateEntreeVigueur.lessThanOrEqual=" + SMALLER_DATE_ENTREE_VIGUEUR
        );
    }

    @Test
    @Transactional
    void getAllAccordsByDateEntreeVigueurIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedAccord = accordRepository.saveAndFlush(accord);

        // Get all the accordList where dateEntreeVigueur is less than
        defaultAccordFiltering(
            "dateEntreeVigueur.lessThan=" + UPDATED_DATE_ENTREE_VIGUEUR,
            "dateEntreeVigueur.lessThan=" + DEFAULT_DATE_ENTREE_VIGUEUR
        );
    }

    @Test
    @Transactional
    void getAllAccordsByDateEntreeVigueurIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedAccord = accordRepository.saveAndFlush(accord);

        // Get all the accordList where dateEntreeVigueur is greater than
        defaultAccordFiltering(
            "dateEntreeVigueur.greaterThan=" + SMALLER_DATE_ENTREE_VIGUEUR,
            "dateEntreeVigueur.greaterThan=" + DEFAULT_DATE_ENTREE_VIGUEUR
        );
    }

    @Test
    @Transactional
    void getAllAccordsByDateFinIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedAccord = accordRepository.saveAndFlush(accord);

        // Get all the accordList where dateFin equals to
        defaultAccordFiltering("dateFin.equals=" + DEFAULT_DATE_FIN, "dateFin.equals=" + UPDATED_DATE_FIN);
    }

    @Test
    @Transactional
    void getAllAccordsByDateFinIsInShouldWork() throws Exception {
        // Initialize the database
        insertedAccord = accordRepository.saveAndFlush(accord);

        // Get all the accordList where dateFin in
        defaultAccordFiltering("dateFin.in=" + DEFAULT_DATE_FIN + "," + UPDATED_DATE_FIN, "dateFin.in=" + UPDATED_DATE_FIN);
    }

    @Test
    @Transactional
    void getAllAccordsByDateFinIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedAccord = accordRepository.saveAndFlush(accord);

        // Get all the accordList where dateFin is not null
        defaultAccordFiltering("dateFin.specified=true", "dateFin.specified=false");
    }

    @Test
    @Transactional
    void getAllAccordsByDateFinIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedAccord = accordRepository.saveAndFlush(accord);

        // Get all the accordList where dateFin is greater than or equal to
        defaultAccordFiltering("dateFin.greaterThanOrEqual=" + DEFAULT_DATE_FIN, "dateFin.greaterThanOrEqual=" + UPDATED_DATE_FIN);
    }

    @Test
    @Transactional
    void getAllAccordsByDateFinIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedAccord = accordRepository.saveAndFlush(accord);

        // Get all the accordList where dateFin is less than or equal to
        defaultAccordFiltering("dateFin.lessThanOrEqual=" + DEFAULT_DATE_FIN, "dateFin.lessThanOrEqual=" + SMALLER_DATE_FIN);
    }

    @Test
    @Transactional
    void getAllAccordsByDateFinIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedAccord = accordRepository.saveAndFlush(accord);

        // Get all the accordList where dateFin is less than
        defaultAccordFiltering("dateFin.lessThan=" + UPDATED_DATE_FIN, "dateFin.lessThan=" + DEFAULT_DATE_FIN);
    }

    @Test
    @Transactional
    void getAllAccordsByDateFinIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedAccord = accordRepository.saveAndFlush(accord);

        // Get all the accordList where dateFin is greater than
        defaultAccordFiltering("dateFin.greaterThan=" + SMALLER_DATE_FIN, "dateFin.greaterThan=" + DEFAULT_DATE_FIN);
    }

    @Test
    @Transactional
    void getAllAccordsByReconductionIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedAccord = accordRepository.saveAndFlush(accord);

        // Get all the accordList where reconduction equals to
        defaultAccordFiltering("reconduction.equals=" + DEFAULT_RECONDUCTION, "reconduction.equals=" + UPDATED_RECONDUCTION);
    }

    @Test
    @Transactional
    void getAllAccordsByReconductionIsInShouldWork() throws Exception {
        // Initialize the database
        insertedAccord = accordRepository.saveAndFlush(accord);

        // Get all the accordList where reconduction in
        defaultAccordFiltering(
            "reconduction.in=" + DEFAULT_RECONDUCTION + "," + UPDATED_RECONDUCTION,
            "reconduction.in=" + UPDATED_RECONDUCTION
        );
    }

    @Test
    @Transactional
    void getAllAccordsByReconductionIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedAccord = accordRepository.saveAndFlush(accord);

        // Get all the accordList where reconduction is not null
        defaultAccordFiltering("reconduction.specified=true", "reconduction.specified=false");
    }

    @Test
    @Transactional
    void getAllAccordsByStatutIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedAccord = accordRepository.saveAndFlush(accord);

        // Get all the accordList where statut equals to
        defaultAccordFiltering("statut.equals=" + DEFAULT_STATUT, "statut.equals=" + UPDATED_STATUT);
    }

    @Test
    @Transactional
    void getAllAccordsByStatutIsInShouldWork() throws Exception {
        // Initialize the database
        insertedAccord = accordRepository.saveAndFlush(accord);

        // Get all the accordList where statut in
        defaultAccordFiltering("statut.in=" + DEFAULT_STATUT + "," + UPDATED_STATUT, "statut.in=" + UPDATED_STATUT);
    }

    @Test
    @Transactional
    void getAllAccordsByStatutIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedAccord = accordRepository.saveAndFlush(accord);

        // Get all the accordList where statut is not null
        defaultAccordFiltering("statut.specified=true", "statut.specified=false");
    }

    @Test
    @Transactional
    void getAllAccordsByVisiblePublicIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedAccord = accordRepository.saveAndFlush(accord);

        // Get all the accordList where visiblePublic equals to
        defaultAccordFiltering("visiblePublic.equals=" + DEFAULT_VISIBLE_PUBLIC, "visiblePublic.equals=" + UPDATED_VISIBLE_PUBLIC);
    }

    @Test
    @Transactional
    void getAllAccordsByVisiblePublicIsInShouldWork() throws Exception {
        // Initialize the database
        insertedAccord = accordRepository.saveAndFlush(accord);

        // Get all the accordList where visiblePublic in
        defaultAccordFiltering(
            "visiblePublic.in=" + DEFAULT_VISIBLE_PUBLIC + "," + UPDATED_VISIBLE_PUBLIC,
            "visiblePublic.in=" + UPDATED_VISIBLE_PUBLIC
        );
    }

    @Test
    @Transactional
    void getAllAccordsByVisiblePublicIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedAccord = accordRepository.saveAndFlush(accord);

        // Get all the accordList where visiblePublic is not null
        defaultAccordFiltering("visiblePublic.specified=true", "visiblePublic.specified=false");
    }

    @Test
    @Transactional
    void getAllAccordsByAccordParentIsEqualToSomething() throws Exception {
        Accord accordParent;
        if (TestUtil.findAll(em, Accord.class).isEmpty()) {
            accordRepository.saveAndFlush(accord);
            accordParent = AccordResourceIT.createEntity(em);
            // La référence d'un accord est unique : l'accord parent a sa propre référence
            accordParent.setReference("PARENT-" + DEFAULT_REFERENCE);
        } else {
            accordParent = TestUtil.findAll(em, Accord.class).getFirst();
        }
        em.persist(accordParent);
        em.flush();
        accord.setAccordParent(accordParent);
        accordRepository.saveAndFlush(accord);
        Long accordParentId = accordParent.getId();
        // Get all the accordList where accordParent equals to accordParentId
        defaultAccordShouldBeFound("accordParentId.equals=" + accordParentId);

        // Get all the accordList where accordParent equals to (accordParentId + 1)
        defaultAccordShouldNotBeFound("accordParentId.equals=" + (accordParentId + 1));
    }

    @Test
    @Transactional
    void getAllAccordsByPartenaireIsEqualToSomething() throws Exception {
        Partenaire partenaire;
        if (TestUtil.findAll(em, Partenaire.class).isEmpty()) {
            accordRepository.saveAndFlush(accord);
            partenaire = PartenaireResourceIT.createEntity();
        } else {
            partenaire = TestUtil.findAll(em, Partenaire.class).getFirst();
        }
        em.persist(partenaire);
        em.flush();
        accord.setPartenaire(partenaire);
        accordRepository.saveAndFlush(accord);
        Long partenaireId = partenaire.getId();
        // Get all the accordList where partenaire equals to partenaireId
        defaultAccordShouldBeFound("partenaireId.equals=" + partenaireId);

        // Get all the accordList where partenaire equals to (partenaireId + 1)
        defaultAccordShouldNotBeFound("partenaireId.equals=" + (partenaireId + 1));
    }

    private void defaultAccordFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultAccordShouldBeFound(shouldBeFound);
        defaultAccordShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultAccordShouldBeFound(String filter) throws Exception {
        restAccordMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(accord.getId().intValue())))
            .andExpect(jsonPath("$.[*].reference").value(hasItem(DEFAULT_REFERENCE)))
            .andExpect(jsonPath("$.[*].intitule").value(hasItem(DEFAULT_INTITULE)))
            .andExpect(jsonPath("$.[*].type").value(hasItem(DEFAULT_TYPE.toString())))
            .andExpect(jsonPath("$.[*].domaine").value(hasItem(DEFAULT_DOMAINE.toString())))
            .andExpect(jsonPath("$.[*].objet").value(hasItem(DEFAULT_OBJET)))
            .andExpect(jsonPath("$.[*].dateSignature").value(hasItem(DEFAULT_DATE_SIGNATURE.toString())))
            .andExpect(jsonPath("$.[*].dateEntreeVigueur").value(hasItem(DEFAULT_DATE_ENTREE_VIGUEUR.toString())))
            .andExpect(jsonPath("$.[*].dateFin").value(hasItem(DEFAULT_DATE_FIN.toString())))
            .andExpect(jsonPath("$.[*].reconduction").value(hasItem(DEFAULT_RECONDUCTION.toString())))
            .andExpect(jsonPath("$.[*].statut").value(hasItem(DEFAULT_STATUT.toString())))
            .andExpect(jsonPath("$.[*].visiblePublic").value(hasItem(DEFAULT_VISIBLE_PUBLIC)));

        // Check, that the count call also returns 1
        restAccordMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultAccordShouldNotBeFound(String filter) throws Exception {
        restAccordMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restAccordMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingAccord() throws Exception {
        // Get the accord
        restAccordMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingAccord() throws Exception {
        // Initialize the database
        insertedAccord = accordRepository.saveAndFlush(accord);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the accord
        Accord updatedAccord = accordRepository.findById(accord.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedAccord are not directly saved in db
        em.detach(updatedAccord);
        updatedAccord
            .reference(UPDATED_REFERENCE)
            .intitule(UPDATED_INTITULE)
            .type(UPDATED_TYPE)
            .domaine(UPDATED_DOMAINE)
            .objet(UPDATED_OBJET)
            .dateSignature(UPDATED_DATE_SIGNATURE)
            .dateEntreeVigueur(UPDATED_DATE_ENTREE_VIGUEUR)
            .dateFin(UPDATED_DATE_FIN)
            .reconduction(UPDATED_RECONDUCTION)
            .statut(UPDATED_STATUT)
            .visiblePublic(UPDATED_VISIBLE_PUBLIC);
        AccordDTO accordDTO = accordMapper.toDto(updatedAccord);

        restAccordMockMvc
            .perform(
                put(ENTITY_API_URL_ID, accordDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(accordDTO))
            )
            .andExpect(status().isOk());

        // Validate the Accord in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedAccordToMatchAllProperties(updatedAccord);
    }

    @Test
    @Transactional
    void putNonExistingAccord() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        accord.setId(longCount.incrementAndGet());

        // Create the Accord
        AccordDTO accordDTO = accordMapper.toDto(accord);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restAccordMockMvc
            .perform(
                put(ENTITY_API_URL_ID, accordDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(accordDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Accord in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchAccord() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        accord.setId(longCount.incrementAndGet());

        // Create the Accord
        AccordDTO accordDTO = accordMapper.toDto(accord);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAccordMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(accordDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Accord in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamAccord() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        accord.setId(longCount.incrementAndGet());

        // Create the Accord
        AccordDTO accordDTO = accordMapper.toDto(accord);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAccordMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(accordDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Accord in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateAccordWithPatch() throws Exception {
        // Initialize the database
        insertedAccord = accordRepository.saveAndFlush(accord);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the accord using partial update
        Accord partialUpdatedAccord = new Accord();
        partialUpdatedAccord.setId(accord.getId());

        partialUpdatedAccord
            .intitule(UPDATED_INTITULE)
            .type(UPDATED_TYPE)
            .domaine(UPDATED_DOMAINE)
            .dateSignature(UPDATED_DATE_SIGNATURE)
            .dateFin(UPDATED_DATE_FIN)
            .statut(UPDATED_STATUT)
            .visiblePublic(UPDATED_VISIBLE_PUBLIC);

        restAccordMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedAccord.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedAccord))
            )
            .andExpect(status().isOk());

        // Validate the Accord in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertAccordUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedAccord, accord), getPersistedAccord(accord));
    }

    @Test
    @Transactional
    void fullUpdateAccordWithPatch() throws Exception {
        // Initialize the database
        insertedAccord = accordRepository.saveAndFlush(accord);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the accord using partial update
        Accord partialUpdatedAccord = new Accord();
        partialUpdatedAccord.setId(accord.getId());

        partialUpdatedAccord
            .reference(UPDATED_REFERENCE)
            .intitule(UPDATED_INTITULE)
            .type(UPDATED_TYPE)
            .domaine(UPDATED_DOMAINE)
            .objet(UPDATED_OBJET)
            .dateSignature(UPDATED_DATE_SIGNATURE)
            .dateEntreeVigueur(UPDATED_DATE_ENTREE_VIGUEUR)
            .dateFin(UPDATED_DATE_FIN)
            .reconduction(UPDATED_RECONDUCTION)
            .statut(UPDATED_STATUT)
            .visiblePublic(UPDATED_VISIBLE_PUBLIC);

        restAccordMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedAccord.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedAccord))
            )
            .andExpect(status().isOk());

        // Validate the Accord in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertAccordUpdatableFieldsEquals(partialUpdatedAccord, getPersistedAccord(partialUpdatedAccord));
    }

    @Test
    @Transactional
    void patchNonExistingAccord() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        accord.setId(longCount.incrementAndGet());

        // Create the Accord
        AccordDTO accordDTO = accordMapper.toDto(accord);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restAccordMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, accordDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(accordDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Accord in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchAccord() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        accord.setId(longCount.incrementAndGet());

        // Create the Accord
        AccordDTO accordDTO = accordMapper.toDto(accord);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAccordMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(accordDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Accord in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamAccord() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        accord.setId(longCount.incrementAndGet());

        // Create the Accord
        AccordDTO accordDTO = accordMapper.toDto(accord);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAccordMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(accordDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Accord in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteAccord() throws Exception {
        // Initialize the database
        insertedAccord = accordRepository.saveAndFlush(accord);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the accord
        restAccordMockMvc
            .perform(delete(ENTITY_API_URL_ID, accord.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return accordRepository.count();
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

    protected Accord getPersistedAccord(Accord accord) {
        return accordRepository.findById(accord.getId()).orElseThrow();
    }

    protected void assertPersistedAccordToMatchAllProperties(Accord expectedAccord) {
        assertAccordAllPropertiesEquals(expectedAccord, getPersistedAccord(expectedAccord));
    }

    protected void assertPersistedAccordToMatchUpdatableProperties(Accord expectedAccord) {
        assertAccordAllUpdatablePropertiesEquals(expectedAccord, getPersistedAccord(expectedAccord));
    }
}
