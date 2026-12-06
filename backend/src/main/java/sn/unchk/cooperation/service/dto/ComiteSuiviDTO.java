package sn.unchk.cooperation.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

/**
 * A DTO for the {@link sn.unchk.cooperation.domain.ComiteSuivi} entity.
 */
@Schema(description = "Comité chargé du suivi de la mise en œuvre d'un accord.")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ComiteSuiviDTO implements Serializable {

    private Long id;

    @NotNull
    @Size(max = 200)
    private String nom;

    private LocalDate dateCreation;

    @NotNull
    @Schema(description = "Chaque accord a au plus un comité de suivi.")
    private AccordDTO accord;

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

    public LocalDate getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDate dateCreation) {
        this.dateCreation = dateCreation;
    }

    public AccordDTO getAccord() {
        return accord;
    }

    public void setAccord(AccordDTO accord) {
        this.accord = accord;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ComiteSuiviDTO)) {
            return false;
        }

        ComiteSuiviDTO comiteSuiviDTO = (ComiteSuiviDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, comiteSuiviDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ComiteSuiviDTO{" +
            "id=" + getId() +
            ", nom='" + getNom() + "'" +
            ", dateCreation='" + getDateCreation() + "'" +
            ", accord=" + getAccord() +
            "}";
    }
}
