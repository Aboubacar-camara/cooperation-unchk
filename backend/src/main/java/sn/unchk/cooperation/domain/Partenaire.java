package sn.unchk.cooperation.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;
import sn.unchk.cooperation.domain.enumeration.Region;
import sn.unchk.cooperation.domain.enumeration.TypeOrganisme;

/**
 * Organisme avec lequel l'UNCHK signe des accords (université, entreprise, agence...).
 */
@Entity
@Table(name = "partenaire")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Partenaire implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Size(max = 200)
    @Column(name = "nom", length = 200, nullable = false)
    private String nom;

    @Size(max = 30)
    @Column(name = "sigle", length = 30)
    private String sigle;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "type_organisme", nullable = false)
    private TypeOrganisme typeOrganisme;

    @NotNull
    @Size(max = 100)
    @Column(name = "pays", length = 100, nullable = false)
    private String pays;

    @Size(max = 100)
    @Column(name = "ville", length = 100)
    private String ville;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "region", nullable = false)
    private Region region;

    @DecimalMin(value = "-90")
    @DecimalMax(value = "90")
    @Column(name = "latitude")
    private Double latitude;

    @DecimalMin(value = "-180")
    @DecimalMax(value = "180")
    @Column(name = "longitude")
    private Double longitude;

    @Size(max = 255)
    @Column(name = "site_web", length = 255)
    private String siteWeb;

    @Size(max = 150)
    @Column(name = "email", length = 150)
    private String email;

    /**
     * Un partenaire peut avoir plusieurs accords.
     */
    @OneToMany(fetch = FetchType.LAZY, mappedBy = "partenaire")
    @JsonIgnoreProperties(value = { "documents", "activites", "accordParent", "comiteSuivi", "partenaire" }, allowSetters = true)
    private Set<Accord> accords = new HashSet<>();

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Partenaire id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNom() {
        return this.nom;
    }

    public Partenaire nom(String nom) {
        this.setNom(nom);
        return this;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getSigle() {
        return this.sigle;
    }

    public Partenaire sigle(String sigle) {
        this.setSigle(sigle);
        return this;
    }

    public void setSigle(String sigle) {
        this.sigle = sigle;
    }

    public TypeOrganisme getTypeOrganisme() {
        return this.typeOrganisme;
    }

    public Partenaire typeOrganisme(TypeOrganisme typeOrganisme) {
        this.setTypeOrganisme(typeOrganisme);
        return this;
    }

    public void setTypeOrganisme(TypeOrganisme typeOrganisme) {
        this.typeOrganisme = typeOrganisme;
    }

    public String getPays() {
        return this.pays;
    }

    public Partenaire pays(String pays) {
        this.setPays(pays);
        return this;
    }

    public void setPays(String pays) {
        this.pays = pays;
    }

    public String getVille() {
        return this.ville;
    }

    public Partenaire ville(String ville) {
        this.setVille(ville);
        return this;
    }

    public void setVille(String ville) {
        this.ville = ville;
    }

    public Region getRegion() {
        return this.region;
    }

    public Partenaire region(Region region) {
        this.setRegion(region);
        return this;
    }

    public void setRegion(Region region) {
        this.region = region;
    }

    public Double getLatitude() {
        return this.latitude;
    }

    public Partenaire latitude(Double latitude) {
        this.setLatitude(latitude);
        return this;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return this.longitude;
    }

    public Partenaire longitude(Double longitude) {
        this.setLongitude(longitude);
        return this;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public String getSiteWeb() {
        return this.siteWeb;
    }

    public Partenaire siteWeb(String siteWeb) {
        this.setSiteWeb(siteWeb);
        return this;
    }

    public void setSiteWeb(String siteWeb) {
        this.siteWeb = siteWeb;
    }

    public String getEmail() {
        return this.email;
    }

    public Partenaire email(String email) {
        this.setEmail(email);
        return this;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Set<Accord> getAccords() {
        return this.accords;
    }

    public void setAccords(Set<Accord> accords) {
        if (this.accords != null) {
            this.accords.forEach(i -> i.setPartenaire(null));
        }
        if (accords != null) {
            accords.forEach(i -> i.setPartenaire(this));
        }
        this.accords = accords;
    }

    public Partenaire accords(Set<Accord> accords) {
        this.setAccords(accords);
        return this;
    }

    public Partenaire addAccord(Accord accord) {
        this.accords.add(accord);
        accord.setPartenaire(this);
        return this;
    }

    public Partenaire removeAccord(Accord accord) {
        this.accords.remove(accord);
        accord.setPartenaire(null);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Partenaire)) {
            return false;
        }
        return getId() != null && getId().equals(((Partenaire) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Partenaire{" +
            "id=" + getId() +
            ", nom='" + getNom() + "'" +
            ", sigle='" + getSigle() + "'" +
            ", typeOrganisme='" + getTypeOrganisme() + "'" +
            ", pays='" + getPays() + "'" +
            ", ville='" + getVille() + "'" +
            ", region='" + getRegion() + "'" +
            ", latitude=" + getLatitude() +
            ", longitude=" + getLongitude() +
            ", siteWeb='" + getSiteWeb() + "'" +
            ", email='" + getEmail() + "'" +
            "}";
    }
}
