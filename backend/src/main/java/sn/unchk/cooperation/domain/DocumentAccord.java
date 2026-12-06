package sn.unchk.cooperation.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import sn.unchk.cooperation.domain.enumeration.TypeDocument;

/**
 * Fichier rattaché à un accord (version scannée signée, compte rendu...).
 */
@Entity
@Table(name = "document_accord")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class DocumentAccord implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Size(max = 255)
    @Column(name = "nom_fichier", length = 255, nullable = false)
    private String nomFichier;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "type_document", nullable = false)
    private TypeDocument typeDocument;

    @Lob
    @Column(name = "fichier", nullable = false)
    private byte[] fichier;

    @NotNull
    @Column(name = "fichier_content_type", nullable = false)
    private String fichierContentType;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "documents", "activites", "accordParent", "comiteSuivi", "partenaire" }, allowSetters = true)
    private Accord accord;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public DocumentAccord id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNomFichier() {
        return this.nomFichier;
    }

    public DocumentAccord nomFichier(String nomFichier) {
        this.setNomFichier(nomFichier);
        return this;
    }

    public void setNomFichier(String nomFichier) {
        this.nomFichier = nomFichier;
    }

    public TypeDocument getTypeDocument() {
        return this.typeDocument;
    }

    public DocumentAccord typeDocument(TypeDocument typeDocument) {
        this.setTypeDocument(typeDocument);
        return this;
    }

    public void setTypeDocument(TypeDocument typeDocument) {
        this.typeDocument = typeDocument;
    }

    public byte[] getFichier() {
        return this.fichier;
    }

    public DocumentAccord fichier(byte[] fichier) {
        this.setFichier(fichier);
        return this;
    }

    public void setFichier(byte[] fichier) {
        this.fichier = fichier;
    }

    public String getFichierContentType() {
        return this.fichierContentType;
    }

    public DocumentAccord fichierContentType(String fichierContentType) {
        this.fichierContentType = fichierContentType;
        return this;
    }

    public void setFichierContentType(String fichierContentType) {
        this.fichierContentType = fichierContentType;
    }

    public Accord getAccord() {
        return this.accord;
    }

    public void setAccord(Accord accord) {
        this.accord = accord;
    }

    public DocumentAccord accord(Accord accord) {
        this.setAccord(accord);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DocumentAccord)) {
            return false;
        }
        return getId() != null && getId().equals(((DocumentAccord) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "DocumentAccord{" +
            "id=" + getId() +
            ", nomFichier='" + getNomFichier() + "'" +
            ", typeDocument='" + getTypeDocument() + "'" +
            ", fichier='" + getFichier() + "'" +
            ", fichierContentType='" + getFichierContentType() + "'" +
            "}";
    }
}
