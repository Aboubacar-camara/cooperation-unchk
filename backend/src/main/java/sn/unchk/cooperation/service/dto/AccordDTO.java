package sn.unchk.cooperation.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Lob;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;
import sn.unchk.cooperation.domain.enumeration.DomaineCooperation;
import sn.unchk.cooperation.domain.enumeration.Reconduction;
import sn.unchk.cooperation.domain.enumeration.StatutAccord;
import sn.unchk.cooperation.domain.enumeration.TypeAccord;

/**
 * A DTO for the {@link sn.unchk.cooperation.domain.Accord} entity.
 */
@Schema(description = "Accord de coopération signé (ou en négociation) avec un partenaire.")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class AccordDTO implements Serializable {

    private Long id;

    @NotNull
    @Size(max = 30)
    private String reference;

    @NotNull
    @Size(max = 255)
    private String intitule;

    @NotNull
    private TypeAccord type;

    @NotNull
    private DomaineCooperation domaine;

    @Lob
    private String objet;

    @NotNull
    private LocalDate dateSignature;

    private LocalDate dateEntreeVigueur;

    private LocalDate dateFin;

    @NotNull
    private Reconduction reconduction;

    @NotNull
    private StatutAccord statut;

    @NotNull
    private Boolean visiblePublic;

    @Schema(description = "Un avenant modifie un accord existant : l'accord parent.")
    private AccordDTO accordParent;

    @NotNull
    private PartenaireDTO partenaire;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getReference() {
        return reference;
    }

    public void setReference(String reference) {
        this.reference = reference;
    }

    public String getIntitule() {
        return intitule;
    }

    public void setIntitule(String intitule) {
        this.intitule = intitule;
    }

    public TypeAccord getType() {
        return type;
    }

    public void setType(TypeAccord type) {
        this.type = type;
    }

    public DomaineCooperation getDomaine() {
        return domaine;
    }

    public void setDomaine(DomaineCooperation domaine) {
        this.domaine = domaine;
    }

    public String getObjet() {
        return objet;
    }

    public void setObjet(String objet) {
        this.objet = objet;
    }

    public LocalDate getDateSignature() {
        return dateSignature;
    }

    public void setDateSignature(LocalDate dateSignature) {
        this.dateSignature = dateSignature;
    }

    public LocalDate getDateEntreeVigueur() {
        return dateEntreeVigueur;
    }

    public void setDateEntreeVigueur(LocalDate dateEntreeVigueur) {
        this.dateEntreeVigueur = dateEntreeVigueur;
    }

    public LocalDate getDateFin() {
        return dateFin;
    }

    public void setDateFin(LocalDate dateFin) {
        this.dateFin = dateFin;
    }

    public Reconduction getReconduction() {
        return reconduction;
    }

    public void setReconduction(Reconduction reconduction) {
        this.reconduction = reconduction;
    }

    public StatutAccord getStatut() {
        return statut;
    }

    public void setStatut(StatutAccord statut) {
        this.statut = statut;
    }

    public Boolean getVisiblePublic() {
        return visiblePublic;
    }

    public void setVisiblePublic(Boolean visiblePublic) {
        this.visiblePublic = visiblePublic;
    }

    public AccordDTO getAccordParent() {
        return accordParent;
    }

    public void setAccordParent(AccordDTO accordParent) {
        this.accordParent = accordParent;
    }

    public PartenaireDTO getPartenaire() {
        return partenaire;
    }

    public void setPartenaire(PartenaireDTO partenaire) {
        this.partenaire = partenaire;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof AccordDTO)) {
            return false;
        }

        AccordDTO accordDTO = (AccordDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, accordDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "AccordDTO{" +
            "id=" + getId() +
            ", reference='" + getReference() + "'" +
            ", intitule='" + getIntitule() + "'" +
            ", type='" + getType() + "'" +
            ", domaine='" + getDomaine() + "'" +
            ", objet='" + getObjet() + "'" +
            ", dateSignature='" + getDateSignature() + "'" +
            ", dateEntreeVigueur='" + getDateEntreeVigueur() + "'" +
            ", dateFin='" + getDateFin() + "'" +
            ", reconduction='" + getReconduction() + "'" +
            ", statut='" + getStatut() + "'" +
            ", visiblePublic='" + getVisiblePublic() + "'" +
            ", accordParent=" + getAccordParent() +
            ", partenaire=" + getPartenaire() +
            "}";
    }
}
