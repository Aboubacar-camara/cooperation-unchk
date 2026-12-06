package sn.unchk.cooperation.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import sn.unchk.cooperation.domain.enumeration.TypeModele;

/**
 * Modèle de document proposé au téléchargement (site public si publié).
 */
@Entity
@Table(name = "modele_document")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ModeleDocument implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Size(max = 200)
    @Column(name = "titre", length = 200, nullable = false)
    private String titre;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private TypeModele type;

    @Lob
    @Column(name = "fichier", nullable = false)
    private byte[] fichier;

    @NotNull
    @Column(name = "fichier_content_type", nullable = false)
    private String fichierContentType;

    @NotNull
    @Column(name = "publie", nullable = false)
    private Boolean publie;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public ModeleDocument id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitre() {
        return this.titre;
    }

    public ModeleDocument titre(String titre) {
        this.setTitre(titre);
        return this;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public TypeModele getType() {
        return this.type;
    }

    public ModeleDocument type(TypeModele type) {
        this.setType(type);
        return this;
    }

    public void setType(TypeModele type) {
        this.type = type;
    }

    public byte[] getFichier() {
        return this.fichier;
    }

    public ModeleDocument fichier(byte[] fichier) {
        this.setFichier(fichier);
        return this;
    }

    public void setFichier(byte[] fichier) {
        this.fichier = fichier;
    }

    public String getFichierContentType() {
        return this.fichierContentType;
    }

    public ModeleDocument fichierContentType(String fichierContentType) {
        this.fichierContentType = fichierContentType;
        return this;
    }

    public void setFichierContentType(String fichierContentType) {
        this.fichierContentType = fichierContentType;
    }

    public Boolean getPublie() {
        return this.publie;
    }

    public ModeleDocument publie(Boolean publie) {
        this.setPublie(publie);
        return this;
    }

    public void setPublie(Boolean publie) {
        this.publie = publie;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ModeleDocument)) {
            return false;
        }
        return getId() != null && getId().equals(((ModeleDocument) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ModeleDocument{" +
            "id=" + getId() +
            ", titre='" + getTitre() + "'" +
            ", type='" + getType() + "'" +
            ", fichier='" + getFichier() + "'" +
            ", fichierContentType='" + getFichierContentType() + "'" +
            ", publie='" + getPublie() + "'" +
            "}";
    }
}
