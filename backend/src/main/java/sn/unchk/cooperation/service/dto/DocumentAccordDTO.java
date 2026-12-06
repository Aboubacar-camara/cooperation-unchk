package sn.unchk.cooperation.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Lob;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.util.Objects;
import sn.unchk.cooperation.domain.enumeration.TypeDocument;

/**
 * A DTO for the {@link sn.unchk.cooperation.domain.DocumentAccord} entity.
 */
@Schema(description = "Fichier rattaché à un accord (version scannée signée, compte rendu...).")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class DocumentAccordDTO implements Serializable {

    private Long id;

    @NotNull
    @Size(max = 255)
    private String nomFichier;

    @NotNull
    private TypeDocument typeDocument;

    @Lob
    private byte[] fichier;

    private String fichierContentType;

    @NotNull
    private AccordDTO accord;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNomFichier() {
        return nomFichier;
    }

    public void setNomFichier(String nomFichier) {
        this.nomFichier = nomFichier;
    }

    public TypeDocument getTypeDocument() {
        return typeDocument;
    }

    public void setTypeDocument(TypeDocument typeDocument) {
        this.typeDocument = typeDocument;
    }

    public byte[] getFichier() {
        return fichier;
    }

    public void setFichier(byte[] fichier) {
        this.fichier = fichier;
    }

    public String getFichierContentType() {
        return fichierContentType;
    }

    public void setFichierContentType(String fichierContentType) {
        this.fichierContentType = fichierContentType;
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
        if (!(o instanceof DocumentAccordDTO)) {
            return false;
        }

        DocumentAccordDTO documentAccordDTO = (DocumentAccordDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, documentAccordDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "DocumentAccordDTO{" +
            "id=" + getId() +
            ", nomFichier='" + getNomFichier() + "'" +
            ", typeDocument='" + getTypeDocument() + "'" +
            ", fichier='" + getFichier() + "'" +
            ", accord=" + getAccord() +
            "}";
    }
}
