package sn.unchk.cooperation.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import sn.unchk.cooperation.domain.enumeration.StatutActivite;

/**
 * Activité réalisée ou programmée dans le cadre d'un accord.
 */
@Entity
@Table(name = "activite")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Activite implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Size(max = 255)
    @Column(name = "titre", length = 255, nullable = false)
    private String titre;

    @JdbcTypeCode(SqlTypes.LONGVARCHAR)
    @Column(name = "description")
    private String description;

    @NotNull
    @Column(name = "date_prevue", nullable = false)
    private LocalDate datePrevue;

    @Column(name = "date_realisation")
    private LocalDate dateRealisation;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false)
    private StatutActivite statut;

    @Size(max = 150)
    @Column(name = "lieu", length = 150)
    private String lieu;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "documents", "activites", "accordParent", "comiteSuivi", "partenaire" }, allowSetters = true)
    private Accord accord;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Activite id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitre() {
        return this.titre;
    }

    public Activite titre(String titre) {
        this.setTitre(titre);
        return this;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getDescription() {
        return this.description;
    }

    public Activite description(String description) {
        this.setDescription(description);
        return this;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getDatePrevue() {
        return this.datePrevue;
    }

    public Activite datePrevue(LocalDate datePrevue) {
        this.setDatePrevue(datePrevue);
        return this;
    }

    public void setDatePrevue(LocalDate datePrevue) {
        this.datePrevue = datePrevue;
    }

    public LocalDate getDateRealisation() {
        return this.dateRealisation;
    }

    public Activite dateRealisation(LocalDate dateRealisation) {
        this.setDateRealisation(dateRealisation);
        return this;
    }

    public void setDateRealisation(LocalDate dateRealisation) {
        this.dateRealisation = dateRealisation;
    }

    public StatutActivite getStatut() {
        return this.statut;
    }

    public Activite statut(StatutActivite statut) {
        this.setStatut(statut);
        return this;
    }

    public void setStatut(StatutActivite statut) {
        this.statut = statut;
    }

    public String getLieu() {
        return this.lieu;
    }

    public Activite lieu(String lieu) {
        this.setLieu(lieu);
        return this;
    }

    public void setLieu(String lieu) {
        this.lieu = lieu;
    }

    public Accord getAccord() {
        return this.accord;
    }

    public void setAccord(Accord accord) {
        this.accord = accord;
    }

    public Activite accord(Accord accord) {
        this.setAccord(accord);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Activite)) {
            return false;
        }
        return getId() != null && getId().equals(((Activite) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Activite{" +
            "id=" + getId() +
            ", titre='" + getTitre() + "'" +
            ", description='" + getDescription() + "'" +
            ", datePrevue='" + getDatePrevue() + "'" +
            ", dateRealisation='" + getDateRealisation() + "'" +
            ", statut='" + getStatut() + "'" +
            ", lieu='" + getLieu() + "'" +
            "}";
    }
}
