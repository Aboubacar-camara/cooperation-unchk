package sn.unchk.cooperation.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import sn.unchk.cooperation.domain.enumeration.Etablissement;
import sn.unchk.cooperation.domain.enumeration.RoleComite;

/**
 * Membre d'un comité de suivi.
 */
@Entity
@Table(name = "membre_comite")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class MembreComite implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Size(max = 150)
    @Column(name = "nom_complet", length = 150, nullable = false)
    private String nomComplet;

    @Size(max = 150)
    @Column(name = "fonction", length = 150)
    private String fonction;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false)
    private RoleComite role;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "etablissement", nullable = false)
    private Etablissement etablissement;

    @Size(max = 150)
    @Column(name = "email", length = 150)
    private String email;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "accord", "membres" }, allowSetters = true)
    private ComiteSuivi comite;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public MembreComite id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNomComplet() {
        return this.nomComplet;
    }

    public MembreComite nomComplet(String nomComplet) {
        this.setNomComplet(nomComplet);
        return this;
    }

    public void setNomComplet(String nomComplet) {
        this.nomComplet = nomComplet;
    }

    public String getFonction() {
        return this.fonction;
    }

    public MembreComite fonction(String fonction) {
        this.setFonction(fonction);
        return this;
    }

    public void setFonction(String fonction) {
        this.fonction = fonction;
    }

    public RoleComite getRole() {
        return this.role;
    }

    public MembreComite role(RoleComite role) {
        this.setRole(role);
        return this;
    }

    public void setRole(RoleComite role) {
        this.role = role;
    }

    public Etablissement getEtablissement() {
        return this.etablissement;
    }

    public MembreComite etablissement(Etablissement etablissement) {
        this.setEtablissement(etablissement);
        return this;
    }

    public void setEtablissement(Etablissement etablissement) {
        this.etablissement = etablissement;
    }

    public String getEmail() {
        return this.email;
    }

    public MembreComite email(String email) {
        this.setEmail(email);
        return this;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public ComiteSuivi getComite() {
        return this.comite;
    }

    public void setComite(ComiteSuivi comiteSuivi) {
        this.comite = comiteSuivi;
    }

    public MembreComite comite(ComiteSuivi comiteSuivi) {
        this.setComite(comiteSuivi);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof MembreComite)) {
            return false;
        }
        return getId() != null && getId().equals(((MembreComite) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "MembreComite{" +
            "id=" + getId() +
            ", nomComplet='" + getNomComplet() + "'" +
            ", fonction='" + getFonction() + "'" +
            ", role='" + getRole() + "'" +
            ", etablissement='" + getEtablissement() + "'" +
            ", email='" + getEmail() + "'" +
            "}";
    }
}
