package sn.unchk.cooperation.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Lob;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.util.Objects;
import sn.unchk.cooperation.domain.enumeration.TypeModele;

/**
 * A DTO for the {@link sn.unchk.cooperation.domain.ModeleDocument} entity.
 */
@Schema(description = "Modèle de document proposé au téléchargement (site public si publié).")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ModeleDocumentDTO implements Serializable {

    private Long id;

    @NotNull
    @Size(max = 200)
    private String titre;

    @NotNull
    private TypeModele type;

    @Lob
    private byte[] fichier;

    private String fichierContentType;

    @NotNull
    private Boolean publie;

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

    public TypeModele getType() {
        return type;
    }

    public void setType(TypeModele type) {
        this.type = type;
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

    public Boolean getPublie() {
        return publie;
    }

    public void setPublie(Boolean publie) {
        this.publie = publie;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ModeleDocumentDTO)) {
            return false;
        }

        ModeleDocumentDTO modeleDocumentDTO = (ModeleDocumentDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, modeleDocumentDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ModeleDocumentDTO{" +
            "id=" + getId() +
            ", titre='" + getTitre() + "'" +
            ", type='" + getType() + "'" +
            ", fichier='" + getFichier() + "'" +
            ", publie='" + getPublie() + "'" +
            "}";
    }
}
