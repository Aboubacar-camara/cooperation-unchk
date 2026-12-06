package sn.unchk.cooperation.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.util.Objects;
import sn.unchk.cooperation.domain.enumeration.Etablissement;
import sn.unchk.cooperation.domain.enumeration.RoleComite;

/**
 * A DTO for the {@link sn.unchk.cooperation.domain.MembreComite} entity.
 */
@Schema(description = "Membre d'un comité de suivi.")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class MembreComiteDTO implements Serializable {

    private Long id;

    @NotNull
    @Size(max = 150)
    private String nomComplet;

    @Size(max = 150)
    private String fonction;

    @NotNull
    private RoleComite role;

    @NotNull
    private Etablissement etablissement;

    @Size(max = 150)
    private String email;

    @NotNull
    private ComiteSuiviDTO comite;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNomComplet() {
        return nomComplet;
    }

    public void setNomComplet(String nomComplet) {
        this.nomComplet = nomComplet;
    }

    public String getFonction() {
        return fonction;
    }

    public void setFonction(String fonction) {
        this.fonction = fonction;
    }

    public RoleComite getRole() {
        return role;
    }

    public void setRole(RoleComite role) {
        this.role = role;
    }

    public Etablissement getEtablissement() {
        return etablissement;
    }

    public void setEtablissement(Etablissement etablissement) {
        this.etablissement = etablissement;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public ComiteSuiviDTO getComite() {
        return comite;
    }

    public void setComite(ComiteSuiviDTO comite) {
        this.comite = comite;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof MembreComiteDTO)) {
            return false;
        }

        MembreComiteDTO membreComiteDTO = (MembreComiteDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, membreComiteDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "MembreComiteDTO{" +
            "id=" + getId() +
            ", nomComplet='" + getNomComplet() + "'" +
            ", fonction='" + getFonction() + "'" +
            ", role='" + getRole() + "'" +
            ", etablissement='" + getEtablissement() + "'" +
            ", email='" + getEmail() + "'" +
            ", comite=" + getComite() +
            "}";
    }
}
