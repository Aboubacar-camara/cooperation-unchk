package sn.unchk.cooperation.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

/**
 * Comité chargé du suivi de la mise en œuvre d'un accord.
 */
@Entity
@Table(name = "comite_suivi")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ComiteSuivi implements Serializable {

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

    @Column(name = "date_creation")
    private LocalDate dateCreation;

    /**
     * Chaque accord a au plus un comité de suivi.
     */
    @JsonIgnoreProperties(value = { "documents", "activites", "accordParent", "comiteSuivi", "partenaire" }, allowSetters = true)
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @NotNull
    @JoinColumn(unique = true)
    private Accord accord;

    /**
     * Un comité de suivi compte plusieurs membres.
     */
    @OneToMany(fetch = FetchType.LAZY, mappedBy = "comite")
    @JsonIgnoreProperties(value = { "comite" }, allowSetters = true)
    private Set<MembreComite> membres = new HashSet<>();

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public ComiteSuivi id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNom() {
        return this.nom;
    }

    public ComiteSuivi nom(String nom) {
        this.setNom(nom);
        return this;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public LocalDate getDateCreation() {
        return this.dateCreation;
    }

    public ComiteSuivi dateCreation(LocalDate dateCreation) {
        this.setDateCreation(dateCreation);
        return this;
    }

    public void setDateCreation(LocalDate dateCreation) {
        this.dateCreation = dateCreation;
    }

    public Accord getAccord() {
        return this.accord;
    }

    public void setAccord(Accord accord) {
        this.accord = accord;
    }

    public ComiteSuivi accord(Accord accord) {
        this.setAccord(accord);
        return this;
    }

    public Set<MembreComite> getMembres() {
        return this.membres;
    }

    public void setMembres(Set<MembreComite> membreComites) {
        if (this.membres != null) {
            this.membres.forEach(i -> i.setComite(null));
        }
        if (membreComites != null) {
            membreComites.forEach(i -> i.setComite(this));
        }
        this.membres = membreComites;
    }

    public ComiteSuivi membres(Set<MembreComite> membreComites) {
        this.setMembres(membreComites);
        return this;
    }

    public ComiteSuivi addMembre(MembreComite membreComite) {
        this.membres.add(membreComite);
        membreComite.setComite(this);
        return this;
    }

    public ComiteSuivi removeMembre(MembreComite membreComite) {
        this.membres.remove(membreComite);
        membreComite.setComite(null);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ComiteSuivi)) {
            return false;
        }
        return getId() != null && getId().equals(((ComiteSuivi) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ComiteSuivi{" +
            "id=" + getId() +
            ", nom='" + getNom() + "'" +
            ", dateCreation='" + getDateCreation() + "'" +
            "}";
    }
}
