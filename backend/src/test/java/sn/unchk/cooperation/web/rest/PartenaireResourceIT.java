package sn.unchk.cooperation.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static sn.unchk.cooperation.domain.PartenaireAsserts.*;
import static sn.unchk.cooperation.web.rest.TestUtil.createUpdateProxyForBean;

import jakarta.persistence.EntityManager;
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
import sn.unchk.cooperation.domain.Partenaire;
import sn.unchk.cooperation.domain.enumeration.Region;
import sn.unchk.cooperation.domain.enumeration.TypeOrganisme;
import sn.unchk.cooperation.security.AuthoritiesConstants;
import sn.unchk.cooperation.repository.PartenaireRepository;
import sn.unchk.cooperation.service.dto.PartenaireDTO;
import sn.unchk.cooperation.service.mapper.PartenaireMapper;
import tools.jackson.databind.ObjectMapper;

/**
 * Integration tests for the {@link PartenaireResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
// Les API métier sont réservées aux gestionnaires (voir SecurityConfiguration)
@WithMockUser(authorities = AuthoritiesConstants.GESTIONNAIRE)
class PartenaireResourceIT {

    private static final String DEFAULT_NOM = "AAAAAAAAAA";
    private static final String UPDATED_NOM = "BBBBBBBBBB";

    private static final String DEFAULT_SIGLE = "AAAAAAAAAA";
    private static final String UPDATED_SIGLE = "BBBBBBBBBB";

    private static final TypeOrganisme DEFAULT_TYPE_ORGANISME = TypeOrganisme.UNIVERSITE;
    private static final TypeOrganisme UPDATED_TYPE_ORGANISME = TypeOrganisme.INSTITUT;

    private static final String DEFAULT_PAYS = "AAAAAAAAAA";
    private static final String UPDATED_PAYS = "BBBBBBBBBB";

    private static final String DEFAULT_VILLE = "AAAAAAAAAA";
    private static final String UPDATED_VILLE = "BBBBBBBBBB";

    private static final Region DEFAULT_REGION = Region.SENEGAL;
    private static final Region UPDATED_REGION = Region.AFRIQUE;

    private static final Double DEFAULT_LATITUDE = -90D;
    private static final Double UPDATED_LATITUDE = -89D;
    private static final Double SMALLER_LATITUDE = -90D - 1D;

    private static final Double DEFAULT_LONGITUDE = -180D;
    private static final Double UPDATED_LONGITUDE = -179D;
    private static final Double SMALLER_LONGITUDE = -180D - 1D;

    private static final String DEFAULT_SITE_WEB = "AAAAAAAAAA";
    private static final String UPDATED_SITE_WEB = "BBBBBBBBBB";

    private static final String DEFAULT_EMAIL = "AAAAAAAAAA";
    private static final String UPDATED_EMAIL = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/partenaires";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);

    @Autowired
    private ObjectMapper om;

    @Autowired
    private PartenaireRepository partenaireRepository;

    @Autowired
    private PartenaireMapper partenaireMapper;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restPartenaireMockMvc;

    private Partenaire partenaire;

    private Partenaire insertedPartenaire;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Partenaire createEntity() {
        return new Partenaire()
            .nom(DEFAULT_NOM)
            .sigle(DEFAULT_SIGLE)
            .typeOrganisme(DEFAULT_TYPE_ORGANISME)
            .pays(DEFAULT_PAYS)
            .ville(DEFAULT_VILLE)
            .region(DEFAULT_REGION)
            .latitude(DEFAULT_LATITUDE)
            .longitude(DEFAULT_LONGITUDE)
            .siteWeb(DEFAULT_SITE_WEB)
            .email(DEFAULT_EMAIL);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Partenaire createUpdatedEntity() {
        return new Partenaire()
            .nom(UPDATED_NOM)
            .sigle(UPDATED_SIGLE)
            .typeOrganisme(UPDATED_TYPE_ORGANISME)
            .pays(UPDATED_PAYS)
            .ville(UPDATED_VILLE)
            .region(UPDATED_REGION)
            .latitude(UPDATED_LATITUDE)
            .longitude(UPDATED_LONGITUDE)
            .siteWeb(UPDATED_SITE_WEB)
            .email(UPDATED_EMAIL);
    }

    @BeforeEach
    void initTest() {
        partenaire = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedPartenaire != null) {
            partenaireRepository.delete(insertedPartenaire);
            insertedPartenaire = null;
        }
    }

    @Test
    @Transactional
    void createPartenaire() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Partenaire
        PartenaireDTO partenaireDTO = partenaireMapper.toDto(partenaire);
        var returnedPartenaireDTO = om.readValue(
            restPartenaireMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(partenaireDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            PartenaireDTO.class
        );

        // Validate the Partenaire in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedPartenaire = partenaireMapper.toEntity(returnedPartenaireDTO);
        assertPartenaireUpdatableFieldsEquals(returnedPartenaire, getPersistedPartenaire(returnedPartenaire));

        insertedPartenaire = returnedPartenaire;
    }

    @Test
    @Transactional
    void createPartenaireWithExistingId() throws Exception {
        // Create the Partenaire with an existing ID
        partenaire.setId(1L);
        PartenaireDTO partenaireDTO = partenaireMapper.toDto(partenaire);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restPartenaireMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(partenaireDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Partenaire in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkNomIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        partenaire.setNom(null);

        // Create the Partenaire, which fails.
        PartenaireDTO partenaireDTO = partenaireMapper.toDto(partenaire);

        restPartenaireMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(partenaireDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkTypeOrganismeIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        partenaire.setTypeOrganisme(null);

        // Create the Partenaire, which fails.
        PartenaireDTO partenaireDTO = partenaireMapper.toDto(partenaire);

        restPartenaireMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(partenaireDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkPaysIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        partenaire.setPays(null);

        // Create the Partenaire, which fails.
        PartenaireDTO partenaireDTO = partenaireMapper.toDto(partenaire);

        restPartenaireMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(partenaireDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkRegionIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        partenaire.setRegion(null);

        // Create the Partenaire, which fails.
        PartenaireDTO partenaireDTO = partenaireMapper.toDto(partenaire);

        restPartenaireMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(partenaireDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllPartenaires() throws Exception {
        // Initialize the database
        insertedPartenaire = partenaireRepository.saveAndFlush(partenaire);

        // Get all the partenaireList
        restPartenaireMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(partenaire.getId().intValue())))
            .andExpect(jsonPath("$.[*].nom").value(hasItem(DEFAULT_NOM)))
            .andExpect(jsonPath("$.[*].sigle").value(hasItem(DEFAULT_SIGLE)))
            .andExpect(jsonPath("$.[*].typeOrganisme").value(hasItem(DEFAULT_TYPE_ORGANISME.toString())))
            .andExpect(jsonPath("$.[*].pays").value(hasItem(DEFAULT_PAYS)))
            .andExpect(jsonPath("$.[*].ville").value(hasItem(DEFAULT_VILLE)))
            .andExpect(jsonPath("$.[*].region").value(hasItem(DEFAULT_REGION.toString())))
            .andExpect(jsonPath("$.[*].latitude").value(hasItem(DEFAULT_LATITUDE)))
            .andExpect(jsonPath("$.[*].longitude").value(hasItem(DEFAULT_LONGITUDE)))
            .andExpect(jsonPath("$.[*].siteWeb").value(hasItem(DEFAULT_SITE_WEB)))
            .andExpect(jsonPath("$.[*].email").value(hasItem(DEFAULT_EMAIL)));
    }

    @Test
    @Transactional
    void getPartenaire() throws Exception {
        // Initialize the database
        insertedPartenaire = partenaireRepository.saveAndFlush(partenaire);

        // Get the partenaire
        restPartenaireMockMvc
            .perform(get(ENTITY_API_URL_ID, partenaire.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(partenaire.getId().intValue()))
            .andExpect(jsonPath("$.nom").value(DEFAULT_NOM))
            .andExpect(jsonPath("$.sigle").value(DEFAULT_SIGLE))
            .andExpect(jsonPath("$.typeOrganisme").value(DEFAULT_TYPE_ORGANISME.toString()))
            .andExpect(jsonPath("$.pays").value(DEFAULT_PAYS))
            .andExpect(jsonPath("$.ville").value(DEFAULT_VILLE))
            .andExpect(jsonPath("$.region").value(DEFAULT_REGION.toString()))
            .andExpect(jsonPath("$.latitude").value(DEFAULT_LATITUDE))
            .andExpect(jsonPath("$.longitude").value(DEFAULT_LONGITUDE))
            .andExpect(jsonPath("$.siteWeb").value(DEFAULT_SITE_WEB))
            .andExpect(jsonPath("$.email").value(DEFAULT_EMAIL));
    }

    @Test
    @Transactional
    void getPartenairesByIdFiltering() throws Exception {
        // Initialize the database
        insertedPartenaire = partenaireRepository.saveAndFlush(partenaire);

        Long id = partenaire.getId();

        defaultPartenaireFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultPartenaireFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultPartenaireFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllPartenairesByNomIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedPartenaire = partenaireRepository.saveAndFlush(partenaire);

        // Get all the partenaireList where nom equals to
        defaultPartenaireFiltering("nom.equals=" + DEFAULT_NOM, "nom.equals=" + UPDATED_NOM);
    }

    @Test
    @Transactional
    void getAllPartenairesByNomIsInShouldWork() throws Exception {
        // Initialize the database
        insertedPartenaire = partenaireRepository.saveAndFlush(partenaire);

        // Get all the partenaireList where nom in
        defaultPartenaireFiltering("nom.in=" + DEFAULT_NOM + "," + UPDATED_NOM, "nom.in=" + UPDATED_NOM);
    }

    @Test
    @Transactional
    void getAllPartenairesByNomIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedPartenaire = partenaireRepository.saveAndFlush(partenaire);

        // Get all the partenaireList where nom is not null
        defaultPartenaireFiltering("nom.specified=true", "nom.specified=false");
    }

    @Test
    @Transactional
    void getAllPartenairesByNomContainsSomething() throws Exception {
        // Initialize the database
        insertedPartenaire = partenaireRepository.saveAndFlush(partenaire);

        // Get all the partenaireList where nom contains
        defaultPartenaireFiltering("nom.contains=" + DEFAULT_NOM, "nom.contains=" + UPDATED_NOM);
    }

    @Test
    @Transactional
    void getAllPartenairesByNomNotContainsSomething() throws Exception {
        // Initialize the database
        insertedPartenaire = partenaireRepository.saveAndFlush(partenaire);

        // Get all the partenaireList where nom does not contain
        defaultPartenaireFiltering("nom.doesNotContain=" + UPDATED_NOM, "nom.doesNotContain=" + DEFAULT_NOM);
    }

    @Test
    @Transactional
    void getAllPartenairesBySigleIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedPartenaire = partenaireRepository.saveAndFlush(partenaire);

        // Get all the partenaireList where sigle equals to
        defaultPartenaireFiltering("sigle.equals=" + DEFAULT_SIGLE, "sigle.equals=" + UPDATED_SIGLE);
    }

    @Test
    @Transactional
    void getAllPartenairesBySigleIsInShouldWork() throws Exception {
        // Initialize the database
        insertedPartenaire = partenaireRepository.saveAndFlush(partenaire);

        // Get all the partenaireList where sigle in
        defaultPartenaireFiltering("sigle.in=" + DEFAULT_SIGLE + "," + UPDATED_SIGLE, "sigle.in=" + UPDATED_SIGLE);
    }

    @Test
    @Transactional
    void getAllPartenairesBySigleIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedPartenaire = partenaireRepository.saveAndFlush(partenaire);

        // Get all the partenaireList where sigle is not null
        defaultPartenaireFiltering("sigle.specified=true", "sigle.specified=false");
    }

    @Test
    @Transactional
    void getAllPartenairesBySigleContainsSomething() throws Exception {
        // Initialize the database
        insertedPartenaire = partenaireRepository.saveAndFlush(partenaire);

        // Get all the partenaireList where sigle contains
        defaultPartenaireFiltering("sigle.contains=" + DEFAULT_SIGLE, "sigle.contains=" + UPDATED_SIGLE);
    }

    @Test
    @Transactional
    void getAllPartenairesBySigleNotContainsSomething() throws Exception {
        // Initialize the database
        insertedPartenaire = partenaireRepository.saveAndFlush(partenaire);

        // Get all the partenaireList where sigle does not contain
        defaultPartenaireFiltering("sigle.doesNotContain=" + UPDATED_SIGLE, "sigle.doesNotContain=" + DEFAULT_SIGLE);
    }

    @Test
    @Transactional
    void getAllPartenairesByTypeOrganismeIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedPartenaire = partenaireRepository.saveAndFlush(partenaire);

        // Get all the partenaireList where typeOrganisme equals to
        defaultPartenaireFiltering("typeOrganisme.equals=" + DEFAULT_TYPE_ORGANISME, "typeOrganisme.equals=" + UPDATED_TYPE_ORGANISME);
    }

    @Test
    @Transactional
    void getAllPartenairesByTypeOrganismeIsInShouldWork() throws Exception {
        // Initialize the database
        insertedPartenaire = partenaireRepository.saveAndFlush(partenaire);

        // Get all the partenaireList where typeOrganisme in
        defaultPartenaireFiltering(
            "typeOrganisme.in=" + DEFAULT_TYPE_ORGANISME + "," + UPDATED_TYPE_ORGANISME,
            "typeOrganisme.in=" + UPDATED_TYPE_ORGANISME
        );
    }

    @Test
    @Transactional
    void getAllPartenairesByTypeOrganismeIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedPartenaire = partenaireRepository.saveAndFlush(partenaire);

        // Get all the partenaireList where typeOrganisme is not null
        defaultPartenaireFiltering("typeOrganisme.specified=true", "typeOrganisme.specified=false");
    }

    @Test
    @Transactional
    void getAllPartenairesByPaysIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedPartenaire = partenaireRepository.saveAndFlush(partenaire);

        // Get all the partenaireList where pays equals to
        defaultPartenaireFiltering("pays.equals=" + DEFAULT_PAYS, "pays.equals=" + UPDATED_PAYS);
    }

    @Test
    @Transactional
    void getAllPartenairesByPaysIsInShouldWork() throws Exception {
        // Initialize the database
        insertedPartenaire = partenaireRepository.saveAndFlush(partenaire);

        // Get all the partenaireList where pays in
        defaultPartenaireFiltering("pays.in=" + DEFAULT_PAYS + "," + UPDATED_PAYS, "pays.in=" + UPDATED_PAYS);
    }

    @Test
    @Transactional
    void getAllPartenairesByPaysIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedPartenaire = partenaireRepository.saveAndFlush(partenaire);

        // Get all the partenaireList where pays is not null
        defaultPartenaireFiltering("pays.specified=true", "pays.specified=false");
    }

    @Test
    @Transactional
    void getAllPartenairesByPaysContainsSomething() throws Exception {
        // Initialize the database
        insertedPartenaire = partenaireRepository.saveAndFlush(partenaire);

        // Get all the partenaireList where pays contains
        defaultPartenaireFiltering("pays.contains=" + DEFAULT_PAYS, "pays.contains=" + UPDATED_PAYS);
    }

    @Test
    @Transactional
    void getAllPartenairesByPaysNotContainsSomething() throws Exception {
        // Initialize the database
        insertedPartenaire = partenaireRepository.saveAndFlush(partenaire);

        // Get all the partenaireList where pays does not contain
        defaultPartenaireFiltering("pays.doesNotContain=" + UPDATED_PAYS, "pays.doesNotContain=" + DEFAULT_PAYS);
    }

    @Test
    @Transactional
    void getAllPartenairesByVilleIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedPartenaire = partenaireRepository.saveAndFlush(partenaire);

        // Get all the partenaireList where ville equals to
        defaultPartenaireFiltering("ville.equals=" + DEFAULT_VILLE, "ville.equals=" + UPDATED_VILLE);
    }

    @Test
    @Transactional
    void getAllPartenairesByVilleIsInShouldWork() throws Exception {
        // Initialize the database
        insertedPartenaire = partenaireRepository.saveAndFlush(partenaire);

        // Get all the partenaireList where ville in
        defaultPartenaireFiltering("ville.in=" + DEFAULT_VILLE + "," + UPDATED_VILLE, "ville.in=" + UPDATED_VILLE);
    }

    @Test
    @Transactional
    void getAllPartenairesByVilleIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedPartenaire = partenaireRepository.saveAndFlush(partenaire);

        // Get all the partenaireList where ville is not null
        defaultPartenaireFiltering("ville.specified=true", "ville.specified=false");
    }

    @Test
    @Transactional
    void getAllPartenairesByVilleContainsSomething() throws Exception {
        // Initialize the database
        insertedPartenaire = partenaireRepository.saveAndFlush(partenaire);

        // Get all the partenaireList where ville contains
        defaultPartenaireFiltering("ville.contains=" + DEFAULT_VILLE, "ville.contains=" + UPDATED_VILLE);
    }

    @Test
    @Transactional
    void getAllPartenairesByVilleNotContainsSomething() throws Exception {
        // Initialize the database
        insertedPartenaire = partenaireRepository.saveAndFlush(partenaire);

        // Get all the partenaireList where ville does not contain
        defaultPartenaireFiltering("ville.doesNotContain=" + UPDATED_VILLE, "ville.doesNotContain=" + DEFAULT_VILLE);
    }

    @Test
    @Transactional
    void getAllPartenairesByRegionIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedPartenaire = partenaireRepository.saveAndFlush(partenaire);

        // Get all the partenaireList where region equals to
        defaultPartenaireFiltering("region.equals=" + DEFAULT_REGION, "region.equals=" + UPDATED_REGION);
    }

    @Test
    @Transactional
    void getAllPartenairesByRegionIsInShouldWork() throws Exception {
        // Initialize the database
        insertedPartenaire = partenaireRepository.saveAndFlush(partenaire);

        // Get all the partenaireList where region in
        defaultPartenaireFiltering("region.in=" + DEFAULT_REGION + "," + UPDATED_REGION, "region.in=" + UPDATED_REGION);
    }

    @Test
    @Transactional
    void getAllPartenairesByRegionIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedPartenaire = partenaireRepository.saveAndFlush(partenaire);

        // Get all the partenaireList where region is not null
        defaultPartenaireFiltering("region.specified=true", "region.specified=false");
    }

    @Test
    @Transactional
    void getAllPartenairesByLatitudeIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedPartenaire = partenaireRepository.saveAndFlush(partenaire);

        // Get all the partenaireList where latitude equals to
        defaultPartenaireFiltering("latitude.equals=" + DEFAULT_LATITUDE, "latitude.equals=" + UPDATED_LATITUDE);
    }

    @Test
    @Transactional
    void getAllPartenairesByLatitudeIsInShouldWork() throws Exception {
        // Initialize the database
        insertedPartenaire = partenaireRepository.saveAndFlush(partenaire);

        // Get all the partenaireList where latitude in
        defaultPartenaireFiltering("latitude.in=" + DEFAULT_LATITUDE + "," + UPDATED_LATITUDE, "latitude.in=" + UPDATED_LATITUDE);
    }

    @Test
    @Transactional
    void getAllPartenairesByLatitudeIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedPartenaire = partenaireRepository.saveAndFlush(partenaire);

        // Get all the partenaireList where latitude is not null
        defaultPartenaireFiltering("latitude.specified=true", "latitude.specified=false");
    }

    @Test
    @Transactional
    void getAllPartenairesByLatitudeIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedPartenaire = partenaireRepository.saveAndFlush(partenaire);

        // Get all the partenaireList where latitude is greater than or equal to
        defaultPartenaireFiltering(
            "latitude.greaterThanOrEqual=" + DEFAULT_LATITUDE,
            "latitude.greaterThanOrEqual=" + (DEFAULT_LATITUDE + 1)
        );
    }

    @Test
    @Transactional
    void getAllPartenairesByLatitudeIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedPartenaire = partenaireRepository.saveAndFlush(partenaire);

        // Get all the partenaireList where latitude is less than or equal to
        defaultPartenaireFiltering("latitude.lessThanOrEqual=" + DEFAULT_LATITUDE, "latitude.lessThanOrEqual=" + SMALLER_LATITUDE);
    }

    @Test
    @Transactional
    void getAllPartenairesByLatitudeIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedPartenaire = partenaireRepository.saveAndFlush(partenaire);

        // Get all the partenaireList where latitude is less than
        defaultPartenaireFiltering("latitude.lessThan=" + (DEFAULT_LATITUDE + 1), "latitude.lessThan=" + DEFAULT_LATITUDE);
    }

    @Test
    @Transactional
    void getAllPartenairesByLatitudeIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedPartenaire = partenaireRepository.saveAndFlush(partenaire);

        // Get all the partenaireList where latitude is greater than
        defaultPartenaireFiltering("latitude.greaterThan=" + SMALLER_LATITUDE, "latitude.greaterThan=" + DEFAULT_LATITUDE);
    }

    @Test
    @Transactional
    void getAllPartenairesByLongitudeIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedPartenaire = partenaireRepository.saveAndFlush(partenaire);

        // Get all the partenaireList where longitude equals to
        defaultPartenaireFiltering("longitude.equals=" + DEFAULT_LONGITUDE, "longitude.equals=" + UPDATED_LONGITUDE);
    }

    @Test
    @Transactional
    void getAllPartenairesByLongitudeIsInShouldWork() throws Exception {
        // Initialize the database
        insertedPartenaire = partenaireRepository.saveAndFlush(partenaire);

        // Get all the partenaireList where longitude in
        defaultPartenaireFiltering("longitude.in=" + DEFAULT_LONGITUDE + "," + UPDATED_LONGITUDE, "longitude.in=" + UPDATED_LONGITUDE);
    }

    @Test
    @Transactional
    void getAllPartenairesByLongitudeIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedPartenaire = partenaireRepository.saveAndFlush(partenaire);

        // Get all the partenaireList where longitude is not null
        defaultPartenaireFiltering("longitude.specified=true", "longitude.specified=false");
    }

    @Test
    @Transactional
    void getAllPartenairesByLongitudeIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedPartenaire = partenaireRepository.saveAndFlush(partenaire);

        // Get all the partenaireList where longitude is greater than or equal to
        defaultPartenaireFiltering(
            "longitude.greaterThanOrEqual=" + DEFAULT_LONGITUDE,
            "longitude.greaterThanOrEqual=" + (DEFAULT_LONGITUDE + 1)
        );
    }

    @Test
    @Transactional
    void getAllPartenairesByLongitudeIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedPartenaire = partenaireRepository.saveAndFlush(partenaire);

        // Get all the partenaireList where longitude is less than or equal to
        defaultPartenaireFiltering("longitude.lessThanOrEqual=" + DEFAULT_LONGITUDE, "longitude.lessThanOrEqual=" + SMALLER_LONGITUDE);
    }

    @Test
    @Transactional
    void getAllPartenairesByLongitudeIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedPartenaire = partenaireRepository.saveAndFlush(partenaire);

        // Get all the partenaireList where longitude is less than
        defaultPartenaireFiltering("longitude.lessThan=" + (DEFAULT_LONGITUDE + 1), "longitude.lessThan=" + DEFAULT_LONGITUDE);
    }

    @Test
    @Transactional
    void getAllPartenairesByLongitudeIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedPartenaire = partenaireRepository.saveAndFlush(partenaire);

        // Get all the partenaireList where longitude is greater than
        defaultPartenaireFiltering("longitude.greaterThan=" + SMALLER_LONGITUDE, "longitude.greaterThan=" + DEFAULT_LONGITUDE);
    }

    @Test
    @Transactional
    void getAllPartenairesBySiteWebIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedPartenaire = partenaireRepository.saveAndFlush(partenaire);

        // Get all the partenaireList where siteWeb equals to
        defaultPartenaireFiltering("siteWeb.equals=" + DEFAULT_SITE_WEB, "siteWeb.equals=" + UPDATED_SITE_WEB);
    }

    @Test
    @Transactional
    void getAllPartenairesBySiteWebIsInShouldWork() throws Exception {
        // Initialize the database
        insertedPartenaire = partenaireRepository.saveAndFlush(partenaire);

        // Get all the partenaireList where siteWeb in
        defaultPartenaireFiltering("siteWeb.in=" + DEFAULT_SITE_WEB + "," + UPDATED_SITE_WEB, "siteWeb.in=" + UPDATED_SITE_WEB);
    }

    @Test
    @Transactional
    void getAllPartenairesBySiteWebIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedPartenaire = partenaireRepository.saveAndFlush(partenaire);

        // Get all the partenaireList where siteWeb is not null
        defaultPartenaireFiltering("siteWeb.specified=true", "siteWeb.specified=false");
    }

    @Test
    @Transactional
    void getAllPartenairesBySiteWebContainsSomething() throws Exception {
        // Initialize the database
        insertedPartenaire = partenaireRepository.saveAndFlush(partenaire);

        // Get all the partenaireList where siteWeb contains
        defaultPartenaireFiltering("siteWeb.contains=" + DEFAULT_SITE_WEB, "siteWeb.contains=" + UPDATED_SITE_WEB);
    }

    @Test
    @Transactional
    void getAllPartenairesBySiteWebNotContainsSomething() throws Exception {
        // Initialize the database
        insertedPartenaire = partenaireRepository.saveAndFlush(partenaire);

        // Get all the partenaireList where siteWeb does not contain
        defaultPartenaireFiltering("siteWeb.doesNotContain=" + UPDATED_SITE_WEB, "siteWeb.doesNotContain=" + DEFAULT_SITE_WEB);
    }

    @Test
    @Transactional
    void getAllPartenairesByEmailIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedPartenaire = partenaireRepository.saveAndFlush(partenaire);

        // Get all the partenaireList where email equals to
        defaultPartenaireFiltering("email.equals=" + DEFAULT_EMAIL, "email.equals=" + UPDATED_EMAIL);
    }

    @Test
    @Transactional
    void getAllPartenairesByEmailIsInShouldWork() throws Exception {
        // Initialize the database
        insertedPartenaire = partenaireRepository.saveAndFlush(partenaire);

        // Get all the partenaireList where email in
        defaultPartenaireFiltering("email.in=" + DEFAULT_EMAIL + "," + UPDATED_EMAIL, "email.in=" + UPDATED_EMAIL);
    }

    @Test
    @Transactional
    void getAllPartenairesByEmailIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedPartenaire = partenaireRepository.saveAndFlush(partenaire);

        // Get all the partenaireList where email is not null
        defaultPartenaireFiltering("email.specified=true", "email.specified=false");
    }

    @Test
    @Transactional
    void getAllPartenairesByEmailContainsSomething() throws Exception {
        // Initialize the database
        insertedPartenaire = partenaireRepository.saveAndFlush(partenaire);

        // Get all the partenaireList where email contains
        defaultPartenaireFiltering("email.contains=" + DEFAULT_EMAIL, "email.contains=" + UPDATED_EMAIL);
    }

    @Test
    @Transactional
    void getAllPartenairesByEmailNotContainsSomething() throws Exception {
        // Initialize the database
        insertedPartenaire = partenaireRepository.saveAndFlush(partenaire);

        // Get all the partenaireList where email does not contain
        defaultPartenaireFiltering("email.doesNotContain=" + UPDATED_EMAIL, "email.doesNotContain=" + DEFAULT_EMAIL);
    }

    private void defaultPartenaireFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultPartenaireShouldBeFound(shouldBeFound);
        defaultPartenaireShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultPartenaireShouldBeFound(String filter) throws Exception {
        restPartenaireMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(partenaire.getId().intValue())))
            .andExpect(jsonPath("$.[*].nom").value(hasItem(DEFAULT_NOM)))
            .andExpect(jsonPath("$.[*].sigle").value(hasItem(DEFAULT_SIGLE)))
            .andExpect(jsonPath("$.[*].typeOrganisme").value(hasItem(DEFAULT_TYPE_ORGANISME.toString())))
            .andExpect(jsonPath("$.[*].pays").value(hasItem(DEFAULT_PAYS)))
            .andExpect(jsonPath("$.[*].ville").value(hasItem(DEFAULT_VILLE)))
            .andExpect(jsonPath("$.[*].region").value(hasItem(DEFAULT_REGION.toString())))
            .andExpect(jsonPath("$.[*].latitude").value(hasItem(DEFAULT_LATITUDE)))
            .andExpect(jsonPath("$.[*].longitude").value(hasItem(DEFAULT_LONGITUDE)))
            .andExpect(jsonPath("$.[*].siteWeb").value(hasItem(DEFAULT_SITE_WEB)))
            .andExpect(jsonPath("$.[*].email").value(hasItem(DEFAULT_EMAIL)));

        // Check, that the count call also returns 1
        restPartenaireMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultPartenaireShouldNotBeFound(String filter) throws Exception {
        restPartenaireMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restPartenaireMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingPartenaire() throws Exception {
        // Get the partenaire
        restPartenaireMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingPartenaire() throws Exception {
        // Initialize the database
        insertedPartenaire = partenaireRepository.saveAndFlush(partenaire);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the partenaire
        Partenaire updatedPartenaire = partenaireRepository.findById(partenaire.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedPartenaire are not directly saved in db
        em.detach(updatedPartenaire);
        updatedPartenaire
            .nom(UPDATED_NOM)
            .sigle(UPDATED_SIGLE)
            .typeOrganisme(UPDATED_TYPE_ORGANISME)
            .pays(UPDATED_PAYS)
            .ville(UPDATED_VILLE)
            .region(UPDATED_REGION)
            .latitude(UPDATED_LATITUDE)
            .longitude(UPDATED_LONGITUDE)
            .siteWeb(UPDATED_SITE_WEB)
            .email(UPDATED_EMAIL);
        PartenaireDTO partenaireDTO = partenaireMapper.toDto(updatedPartenaire);

        restPartenaireMockMvc
            .perform(
                put(ENTITY_API_URL_ID, partenaireDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(partenaireDTO))
            )
            .andExpect(status().isOk());

        // Validate the Partenaire in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedPartenaireToMatchAllProperties(updatedPartenaire);
    }

    @Test
    @Transactional
    void putNonExistingPartenaire() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        partenaire.setId(longCount.incrementAndGet());

        // Create the Partenaire
        PartenaireDTO partenaireDTO = partenaireMapper.toDto(partenaire);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restPartenaireMockMvc
            .perform(
                put(ENTITY_API_URL_ID, partenaireDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(partenaireDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Partenaire in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchPartenaire() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        partenaire.setId(longCount.incrementAndGet());

        // Create the Partenaire
        PartenaireDTO partenaireDTO = partenaireMapper.toDto(partenaire);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPartenaireMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(partenaireDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Partenaire in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamPartenaire() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        partenaire.setId(longCount.incrementAndGet());

        // Create the Partenaire
        PartenaireDTO partenaireDTO = partenaireMapper.toDto(partenaire);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPartenaireMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(partenaireDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Partenaire in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdatePartenaireWithPatch() throws Exception {
        // Initialize the database
        insertedPartenaire = partenaireRepository.saveAndFlush(partenaire);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the partenaire using partial update
        Partenaire partialUpdatedPartenaire = new Partenaire();
        partialUpdatedPartenaire.setId(partenaire.getId());

        partialUpdatedPartenaire
            .typeOrganisme(UPDATED_TYPE_ORGANISME)
            .ville(UPDATED_VILLE)
            .latitude(UPDATED_LATITUDE)
            .siteWeb(UPDATED_SITE_WEB)
            .email(UPDATED_EMAIL);

        restPartenaireMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedPartenaire.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedPartenaire))
            )
            .andExpect(status().isOk());

        // Validate the Partenaire in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPartenaireUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedPartenaire, partenaire),
            getPersistedPartenaire(partenaire)
        );
    }

    @Test
    @Transactional
    void fullUpdatePartenaireWithPatch() throws Exception {
        // Initialize the database
        insertedPartenaire = partenaireRepository.saveAndFlush(partenaire);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the partenaire using partial update
        Partenaire partialUpdatedPartenaire = new Partenaire();
        partialUpdatedPartenaire.setId(partenaire.getId());

        partialUpdatedPartenaire
            .nom(UPDATED_NOM)
            .sigle(UPDATED_SIGLE)
            .typeOrganisme(UPDATED_TYPE_ORGANISME)
            .pays(UPDATED_PAYS)
            .ville(UPDATED_VILLE)
            .region(UPDATED_REGION)
            .latitude(UPDATED_LATITUDE)
            .longitude(UPDATED_LONGITUDE)
            .siteWeb(UPDATED_SITE_WEB)
            .email(UPDATED_EMAIL);

        restPartenaireMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedPartenaire.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedPartenaire))
            )
            .andExpect(status().isOk());

        // Validate the Partenaire in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPartenaireUpdatableFieldsEquals(partialUpdatedPartenaire, getPersistedPartenaire(partialUpdatedPartenaire));
    }

    @Test
    @Transactional
    void patchNonExistingPartenaire() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        partenaire.setId(longCount.incrementAndGet());

        // Create the Partenaire
        PartenaireDTO partenaireDTO = partenaireMapper.toDto(partenaire);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restPartenaireMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partenaireDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partenaireDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Partenaire in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchPartenaire() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        partenaire.setId(longCount.incrementAndGet());

        // Create the Partenaire
        PartenaireDTO partenaireDTO = partenaireMapper.toDto(partenaire);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPartenaireMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partenaireDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Partenaire in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamPartenaire() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        partenaire.setId(longCount.incrementAndGet());

        // Create the Partenaire
        PartenaireDTO partenaireDTO = partenaireMapper.toDto(partenaire);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPartenaireMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(partenaireDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Partenaire in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deletePartenaire() throws Exception {
        // Initialize the database
        insertedPartenaire = partenaireRepository.saveAndFlush(partenaire);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the partenaire
        restPartenaireMockMvc
            .perform(delete(ENTITY_API_URL_ID, partenaire.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return partenaireRepository.count();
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

    protected Partenaire getPersistedPartenaire(Partenaire partenaire) {
        return partenaireRepository.findById(partenaire.getId()).orElseThrow();
    }

    protected void assertPersistedPartenaireToMatchAllProperties(Partenaire expectedPartenaire) {
        assertPartenaireAllPropertiesEquals(expectedPartenaire, getPersistedPartenaire(expectedPartenaire));
    }

    protected void assertPersistedPartenaireToMatchUpdatableProperties(Partenaire expectedPartenaire) {
        assertPartenaireAllUpdatablePropertiesEquals(expectedPartenaire, getPersistedPartenaire(expectedPartenaire));
    }
}
