package sn.unchk.cooperation.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Lob;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;
import sn.unchk.cooperation.domain.enumeration.StatutActivite;

/**
 * A DTO for the {@link sn.unchk.cooperation.domain.Activite} entity.
 */
@Schema(description = "Activité réalisée ou programmée dans le cadre d'un accord.")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ActiviteDTO implements Serializable {

    private Long id;

    @NotNull
    @Size(max = 255)
    private String titre;

    @Lob
    private String description;

    @NotNull
    private LocalDate datePrevue;

    private LocalDate dateRealisation;

    @NotNull
    private StatutActivite statut;

    @Size(max = 150)
    private String lieu;

    @NotNull
    private AccordDTO accord;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getDatePrevue() {
        return datePrevue;
    }

    public void setDatePrevue(LocalDate datePrevue) {
        this.datePrevue = datePrevue;
    }

    public LocalDate getDateRealisation() {
        return dateRealisation;
    }

    public void setDateRealisation(LocalDate dateRealisation) {
        this.dateRealisation = dateRealisation;
    }

    public StatutActivite getStatut() {
        return statut;
    }

    public void setStatut(StatutActivite statut) {
        this.statut = statut;
    }

    public String getLieu() {
        return lieu;
    }

    public void setLieu(String lieu) {
        this.lieu = lieu;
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
        if (!(o instanceof ActiviteDTO)) {
            return false;
        }

        ActiviteDTO activiteDTO = (ActiviteDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, activiteDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ActiviteDTO{" +
            "id=" + getId() +
            ", titre='" + getTitre() + "'" +
            ", description='" + getDescription() + "'" +
            ", datePrevue='" + getDatePrevue() + "'" +
            ", dateRealisation='" + getDateRealisation() + "'" +
            ", statut='" + getStatut() + "'" +
            ", lieu='" + getLieu() + "'" +
            ", accord=" + getAccord() +
            "}";
    }
}
