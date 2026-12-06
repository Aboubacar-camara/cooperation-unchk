package sn.unchk.cooperation.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.util.Objects;
import sn.unchk.cooperation.domain.enumeration.Region;
import sn.unchk.cooperation.domain.enumeration.TypeOrganisme;

/**
 * A DTO for the {@link sn.unchk.cooperation.domain.Partenaire} entity.
 */
@Schema(description = "Organisme avec lequel l'UNCHK signe des accords (université, entreprise, agence...).")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class PartenaireDTO implements Serializable {

    private Long id;

    @NotNull
    @Size(max = 200)
    private String nom;

    @Size(max = 30)
    private String sigle;

    @NotNull
    private TypeOrganisme typeOrganisme;

    @NotNull
    @Size(max = 100)
    private String pays;

    @Size(max = 100)
    private String ville;

    @NotNull
    private Region region;

    @DecimalMin(value = "-90")
    @DecimalMax(value = "90")
    private Double latitude;

    @DecimalMin(value = "-180")
    @DecimalMax(value = "180")
    private Double longitude;

    @Size(max = 255)
    private String siteWeb;

    @Size(max = 150)
    private String email;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getSigle() {
        return sigle;
    }

    public void setSigle(String sigle) {
        this.sigle = sigle;
    }

    public TypeOrganisme getTypeOrganisme() {
        return typeOrganisme;
    }

    public void setTypeOrganisme(TypeOrganisme typeOrganisme) {
        this.typeOrganisme = typeOrganisme;
    }

    public String getPays() {
        return pays;
    }

    public void setPays(String pays) {
        this.pays = pays;
    }

    public String getVille() {
        return ville;
    }

    public void setVille(String ville) {
        this.ville = ville;
    }

    public Region getRegion() {
        return region;
    }

    public void setRegion(Region region) {
        this.region = region;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public String getSiteWeb() {
        return siteWeb;
    }

    public void setSiteWeb(String siteWeb) {
        this.siteWeb = siteWeb;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof PartenaireDTO)) {
            return false;
        }

        PartenaireDTO partenaireDTO = (PartenaireDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, partenaireDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "PartenaireDTO{" +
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
