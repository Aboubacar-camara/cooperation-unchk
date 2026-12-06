package sn.unchk.cooperation.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import sn.unchk.cooperation.domain.enumeration.DomaineCooperation;
import sn.unchk.cooperation.domain.enumeration.Reconduction;
import sn.unchk.cooperation.domain.enumeration.StatutAccord;
import sn.unchk.cooperation.domain.enumeration.TypeAccord;

/**
 * Accord de coopération signé (ou en négociation) avec un partenaire.
 */
@Entity
@Table(name = "accord")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Accord implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Size(max = 30)
    @Column(name = "reference", length = 30, nullable = false, unique = true)
    private String reference;

    @NotNull
    @Size(max = 255)
    @Column(name = "intitule", length = 255, nullable = false)
    private String intitule;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private TypeAccord type;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "domaine", nullable = false)
    private DomaineCooperation domaine;

    @JdbcTypeCode(SqlTypes.LONGVARCHAR)
    @Column(name = "objet")
    private String objet;

    @NotNull
    @Column(name = "date_signature", nullable = false)
    private LocalDate dateSignature;

    @Column(name = "date_entree_vigueur")
    private LocalDate dateEntreeVigueur;

    @Column(name = "date_fin")
    private LocalDate dateFin;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "reconduction", nullable = false)
    private Reconduction reconduction;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false)
    private StatutAccord statut;

    @NotNull
    @Column(name = "visible_public", nullable = false)
    private Boolean visiblePublic;

    /**
     * Un accord possède plusieurs documents.
     */
    @OneToMany(fetch = FetchType.LAZY, mappedBy = "accord")
    @JsonIgnoreProperties(value = { "accord" }, allowSetters = true)
    private Set<DocumentAccord> documents = new HashSet<>();

    /**
     * Un accord donne lieu à plusieurs activités.
     */
    @OneToMany(fetch = FetchType.LAZY, mappedBy = "accord")
    @JsonIgnoreProperties(value = { "accord" }, allowSetters = true)
    private Set<Activite> activites = new HashSet<>();

    /**
     * Un avenant modifie un accord existant : l'accord parent.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "documents", "activites", "accordParent", "comiteSuivi", "partenaire" }, allowSetters = true)
    private Accord accordParent;

    @JsonIgnoreProperties(value = { "accord", "membres" }, allowSetters = true)
    @OneToOne(fetch = FetchType.LAZY, mappedBy = "accord")
    private ComiteSuivi comiteSuivi;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "accords" }, allowSetters = true)
    private Partenaire partenaire;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Accord id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getReference() {
        return this.reference;
    }

    public Accord reference(String reference) {
        this.setReference(reference);
        return this;
    }

    public void setReference(String reference) {
        this.reference = reference;
    }

    public String getIntitule() {
        return this.intitule;
    }

    public Accord intitule(String intitule) {
        this.setIntitule(intitule);
        return this;
    }

    public void setIntitule(String intitule) {
        this.intitule = intitule;
    }

    public TypeAccord getType() {
        return this.type;
    }

    public Accord type(TypeAccord type) {
        this.setType(type);
        return this;
    }

    public void setType(TypeAccord type) {
        this.type = type;
    }

    public DomaineCooperation getDomaine() {
        return this.domaine;
    }

    public Accord domaine(DomaineCooperation domaine) {
        this.setDomaine(domaine);
        return this;
    }

    public void setDomaine(DomaineCooperation domaine) {
        this.domaine = domaine;
    }

    public String getObjet() {
        return this.objet;
    }

    public Accord objet(String objet) {
        this.setObjet(objet);
        return this;
    }

    public void setObjet(String objet) {
        this.objet = objet;
    }

    public LocalDate getDateSignature() {
        return this.dateSignature;
    }

    public Accord dateSignature(LocalDate dateSignature) {
        this.setDateSignature(dateSignature);
        return this;
    }

    public void setDateSignature(LocalDate dateSignature) {
        this.dateSignature = dateSignature;
    }

    public LocalDate getDateEntreeVigueur() {
        return this.dateEntreeVigueur;
    }

    public Accord dateEntreeVigueur(LocalDate dateEntreeVigueur) {
        this.setDateEntreeVigueur(dateEntreeVigueur);
        return this;
    }

    public void setDateEntreeVigueur(LocalDate dateEntreeVigueur) {
        this.dateEntreeVigueur = dateEntreeVigueur;
    }

    public LocalDate getDateFin() {
        return this.dateFin;
    }

    public Accord dateFin(LocalDate dateFin) {
        this.setDateFin(dateFin);
        return this;
    }

    public void setDateFin(LocalDate dateFin) {
        this.dateFin = dateFin;
    }

    public Reconduction getReconduction() {
        return this.reconduction;
    }

    public Accord reconduction(Reconduction reconduction) {
        this.setReconduction(reconduction);
        return this;
    }

    public void setReconduction(Reconduction reconduction) {
        this.reconduction = reconduction;
    }

    public StatutAccord getStatut() {
        return this.statut;
    }

    public Accord statut(StatutAccord statut) {
        this.setStatut(statut);
        return this;
    }

    public void setStatut(StatutAccord statut) {
        this.statut = statut;
    }

    public Boolean getVisiblePublic() {
        return this.visiblePublic;
    }

    public Accord visiblePublic(Boolean visiblePublic) {
        this.setVisiblePublic(visiblePublic);
        return this;
    }

    public void setVisiblePublic(Boolean visiblePublic) {
        this.visiblePublic = visiblePublic;
    }

    public Set<DocumentAccord> getDocuments() {
        return this.documents;
    }

    public void setDocuments(Set<DocumentAccord> documentAccords) {
        if (this.documents != null) {
            this.documents.forEach(i -> i.setAccord(null));
        }
        if (documentAccords != null) {
            documentAccords.forEach(i -> i.setAccord(this));
        }
        this.documents = documentAccords;
    }

    public Accord documents(Set<DocumentAccord> documentAccords) {
        this.setDocuments(documentAccords);
        return this;
    }

    public Accord addDocument(DocumentAccord documentAccord) {
        this.documents.add(documentAccord);
        documentAccord.setAccord(this);
        return this;
    }

    public Accord removeDocument(DocumentAccord documentAccord) {
        this.documents.remove(documentAccord);
        documentAccord.setAccord(null);
        return this;
    }

    public Set<Activite> getActivites() {
        return this.activites;
    }

    public void setActivites(Set<Activite> activites) {
        if (this.activites != null) {
            this.activites.forEach(i -> i.setAccord(null));
        }
        if (activites != null) {
            activites.forEach(i -> i.setAccord(this));
        }
        this.activites = activites;
    }

    public Accord activites(Set<Activite> activites) {
        this.setActivites(activites);
        return this;
    }

    public Accord addActivite(Activite activite) {
        this.activites.add(activite);
        activite.setAccord(this);
        return this;
    }

    public Accord removeActivite(Activite activite) {
        this.activites.remove(activite);
        activite.setAccord(null);
        return this;
    }

    public Accord getAccordParent() {
        return this.accordParent;
    }

    public void setAccordParent(Accord accord) {
        this.accordParent = accord;
    }

    public Accord accordParent(Accord accord) {
        this.setAccordParent(accord);
        return this;
    }

    public ComiteSuivi getComiteSuivi() {
        return this.comiteSuivi;
    }

    public void setComiteSuivi(ComiteSuivi comiteSuivi) {
        if (this.comiteSuivi != null) {
            this.comiteSuivi.setAccord(null);
        }
        if (comiteSuivi != null) {
            comiteSuivi.setAccord(this);
        }
        this.comiteSuivi = comiteSuivi;
    }

    public Accord comiteSuivi(ComiteSuivi comiteSuivi) {
        this.setComiteSuivi(comiteSuivi);
        return this;
    }

    public Partenaire getPartenaire() {
        return this.partenaire;
    }

    public void setPartenaire(Partenaire partenaire) {
        this.partenaire = partenaire;
    }

    public Accord partenaire(Partenaire partenaire) {
        this.setPartenaire(partenaire);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Accord)) {
            return false;
        }
        return getId() != null && getId().equals(((Accord) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Accord{" +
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
            "}";
    }
}
