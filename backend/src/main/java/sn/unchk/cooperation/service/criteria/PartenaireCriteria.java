package sn.unchk.cooperation.service.criteria;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import sn.unchk.cooperation.domain.enumeration.Region;
import sn.unchk.cooperation.domain.enumeration.TypeOrganisme;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link sn.unchk.cooperation.domain.Partenaire} entity. This class is used
 * in {@link sn.unchk.cooperation.web.rest.PartenaireResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /partenaires?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class PartenaireCriteria implements Serializable, Criteria {

    /**
     * Class for filtering TypeOrganisme
     */
    public static class TypeOrganismeFilter extends Filter<TypeOrganisme> {

        public TypeOrganismeFilter() {}

        public TypeOrganismeFilter(TypeOrganismeFilter filter) {
            super(filter);
        }

        @Override
        public TypeOrganismeFilter copy() {
            return new TypeOrganismeFilter(this);
        }
    }

    /**
     * Class for filtering Region
     */
    public static class RegionFilter extends Filter<Region> {

        public RegionFilter() {}

        public RegionFilter(RegionFilter filter) {
            super(filter);
        }

        @Override
        public RegionFilter copy() {
            return new RegionFilter(this);
        }
    }

    @Serial
    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private StringFilter nom;

    private StringFilter sigle;

    private TypeOrganismeFilter typeOrganisme;

    private StringFilter pays;

    private StringFilter ville;

    private RegionFilter region;

    private DoubleFilter latitude;

    private DoubleFilter longitude;

    private StringFilter siteWeb;

    private StringFilter email;

    private LongFilter accordId;

    private Boolean distinct;

    public PartenaireCriteria() {}

    public PartenaireCriteria(PartenaireCriteria other) {
        this.id = other.optionalId().map(LongFilter::copy).orElse(null);
        this.nom = other.optionalNom().map(StringFilter::copy).orElse(null);
        this.sigle = other.optionalSigle().map(StringFilter::copy).orElse(null);
        this.typeOrganisme = other.optionalTypeOrganisme().map(TypeOrganismeFilter::copy).orElse(null);
        this.pays = other.optionalPays().map(StringFilter::copy).orElse(null);
        this.ville = other.optionalVille().map(StringFilter::copy).orElse(null);
        this.region = other.optionalRegion().map(RegionFilter::copy).orElse(null);
        this.latitude = other.optionalLatitude().map(DoubleFilter::copy).orElse(null);
        this.longitude = other.optionalLongitude().map(DoubleFilter::copy).orElse(null);
        this.siteWeb = other.optionalSiteWeb().map(StringFilter::copy).orElse(null);
        this.email = other.optionalEmail().map(StringFilter::copy).orElse(null);
        this.accordId = other.optionalAccordId().map(LongFilter::copy).orElse(null);
        this.distinct = other.distinct;
    }

    @Override
    public PartenaireCriteria copy() {
        return new PartenaireCriteria(this);
    }

    public LongFilter getId() {
        return id;
    }

    public Optional<LongFilter> optionalId() {
        return Optional.ofNullable(id);
    }

    public LongFilter id() {
        if (id == null) {
            setId(new LongFilter());
        }
        return id;
    }

    public void setId(LongFilter id) {
        this.id = id;
    }

    public StringFilter getNom() {
        return nom;
    }

    public Optional<StringFilter> optionalNom() {
        return Optional.ofNullable(nom);
    }

    public StringFilter nom() {
        if (nom == null) {
            setNom(new StringFilter());
        }
        return nom;
    }

    public void setNom(StringFilter nom) {
        this.nom = nom;
    }

    public StringFilter getSigle() {
        return sigle;
    }

    public Optional<StringFilter> optionalSigle() {
        return Optional.ofNullable(sigle);
    }

    public StringFilter sigle() {
        if (sigle == null) {
            setSigle(new StringFilter());
        }
        return sigle;
    }

    public void setSigle(StringFilter sigle) {
        this.sigle = sigle;
    }

    public TypeOrganismeFilter getTypeOrganisme() {
        return typeOrganisme;
    }

    public Optional<TypeOrganismeFilter> optionalTypeOrganisme() {
        return Optional.ofNullable(typeOrganisme);
    }

    public TypeOrganismeFilter typeOrganisme() {
        if (typeOrganisme == null) {
            setTypeOrganisme(new TypeOrganismeFilter());
        }
        return typeOrganisme;
    }

    public void setTypeOrganisme(TypeOrganismeFilter typeOrganisme) {
        this.typeOrganisme = typeOrganisme;
    }

    public StringFilter getPays() {
        return pays;
    }

    public Optional<StringFilter> optionalPays() {
        return Optional.ofNullable(pays);
    }

    public StringFilter pays() {
        if (pays == null) {
            setPays(new StringFilter());
        }
        return pays;
    }

    public void setPays(StringFilter pays) {
        this.pays = pays;
    }

    public StringFilter getVille() {
        return ville;
    }

    public Optional<StringFilter> optionalVille() {
        return Optional.ofNullable(ville);
    }

    public StringFilter ville() {
        if (ville == null) {
            setVille(new StringFilter());
        }
        return ville;
    }

    public void setVille(StringFilter ville) {
        this.ville = ville;
    }

    public RegionFilter getRegion() {
        return region;
    }

    public Optional<RegionFilter> optionalRegion() {
        return Optional.ofNullable(region);
    }

    public RegionFilter region() {
        if (region == null) {
            setRegion(new RegionFilter());
        }
        return region;
    }

    public void setRegion(RegionFilter region) {
        this.region = region;
    }

    public DoubleFilter getLatitude() {
        return latitude;
    }

    public Optional<DoubleFilter> optionalLatitude() {
        return Optional.ofNullable(latitude);
    }

    public DoubleFilter latitude() {
        if (latitude == null) {
            setLatitude(new DoubleFilter());
        }
        return latitude;
    }

    public void setLatitude(DoubleFilter latitude) {
        this.latitude = latitude;
    }

    public DoubleFilter getLongitude() {
        return longitude;
    }

    public Optional<DoubleFilter> optionalLongitude() {
        return Optional.ofNullable(longitude);
    }

    public DoubleFilter longitude() {
        if (longitude == null) {
            setLongitude(new DoubleFilter());
        }
        return longitude;
    }

    public void setLongitude(DoubleFilter longitude) {
        this.longitude = longitude;
    }

    public StringFilter getSiteWeb() {
        return siteWeb;
    }

    public Optional<StringFilter> optionalSiteWeb() {
        return Optional.ofNullable(siteWeb);
    }

    public StringFilter siteWeb() {
        if (siteWeb == null) {
            setSiteWeb(new StringFilter());
        }
        return siteWeb;
    }

    public void setSiteWeb(StringFilter siteWeb) {
        this.siteWeb = siteWeb;
    }

    public StringFilter getEmail() {
        return email;
    }

    public Optional<StringFilter> optionalEmail() {
        return Optional.ofNullable(email);
    }

    public StringFilter email() {
        if (email == null) {
            setEmail(new StringFilter());
        }
        return email;
    }

    public void setEmail(StringFilter email) {
        this.email = email;
    }

    public LongFilter getAccordId() {
        return accordId;
    }

    public Optional<LongFilter> optionalAccordId() {
        return Optional.ofNullable(accordId);
    }

    public LongFilter accordId() {
        if (accordId == null) {
            setAccordId(new LongFilter());
        }
        return accordId;
    }

    public void setAccordId(LongFilter accordId) {
        this.accordId = accordId;
    }

    public Boolean getDistinct() {
        return distinct;
    }

    public Optional<Boolean> optionalDistinct() {
        return Optional.ofNullable(distinct);
    }

    public Boolean distinct() {
        if (distinct == null) {
            setDistinct(true);
        }
        return distinct;
    }

    public void setDistinct(Boolean distinct) {
        this.distinct = distinct;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        final PartenaireCriteria that = (PartenaireCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(nom, that.nom) &&
            Objects.equals(sigle, that.sigle) &&
            Objects.equals(typeOrganisme, that.typeOrganisme) &&
            Objects.equals(pays, that.pays) &&
            Objects.equals(ville, that.ville) &&
            Objects.equals(region, that.region) &&
            Objects.equals(latitude, that.latitude) &&
            Objects.equals(longitude, that.longitude) &&
            Objects.equals(siteWeb, that.siteWeb) &&
            Objects.equals(email, that.email) &&
            Objects.equals(accordId, that.accordId) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, nom, sigle, typeOrganisme, pays, ville, region, latitude, longitude, siteWeb, email, accordId, distinct);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "PartenaireCriteria{" +
            optionalId().map(f -> "id=" + f + ", ").orElse("") +
            optionalNom().map(f -> "nom=" + f + ", ").orElse("") +
            optionalSigle().map(f -> "sigle=" + f + ", ").orElse("") +
            optionalTypeOrganisme().map(f -> "typeOrganisme=" + f + ", ").orElse("") +
            optionalPays().map(f -> "pays=" + f + ", ").orElse("") +
            optionalVille().map(f -> "ville=" + f + ", ").orElse("") +
            optionalRegion().map(f -> "region=" + f + ", ").orElse("") +
            optionalLatitude().map(f -> "latitude=" + f + ", ").orElse("") +
            optionalLongitude().map(f -> "longitude=" + f + ", ").orElse("") +
            optionalSiteWeb().map(f -> "siteWeb=" + f + ", ").orElse("") +
            optionalEmail().map(f -> "email=" + f + ", ").orElse("") +
            optionalAccordId().map(f -> "accordId=" + f + ", ").orElse("") +
            optionalDistinct().map(f -> "distinct=" + f + ", ").orElse("") +
        "}";
    }
}
