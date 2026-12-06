package sn.unchk.cooperation.service.criteria;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import sn.unchk.cooperation.domain.enumeration.DomaineCooperation;
import sn.unchk.cooperation.domain.enumeration.Reconduction;
import sn.unchk.cooperation.domain.enumeration.StatutAccord;
import sn.unchk.cooperation.domain.enumeration.TypeAccord;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link sn.unchk.cooperation.domain.Accord} entity. This class is used
 * in {@link sn.unchk.cooperation.web.rest.AccordResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /accords?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class AccordCriteria implements Serializable, Criteria {

    /**
     * Class for filtering TypeAccord
     */
    public static class TypeAccordFilter extends Filter<TypeAccord> {

        public TypeAccordFilter() {}

        public TypeAccordFilter(TypeAccordFilter filter) {
            super(filter);
        }

        @Override
        public TypeAccordFilter copy() {
            return new TypeAccordFilter(this);
        }
    }

    /**
     * Class for filtering DomaineCooperation
     */
    public static class DomaineCooperationFilter extends Filter<DomaineCooperation> {

        public DomaineCooperationFilter() {}

        public DomaineCooperationFilter(DomaineCooperationFilter filter) {
            super(filter);
        }

        @Override
        public DomaineCooperationFilter copy() {
            return new DomaineCooperationFilter(this);
        }
    }

    /**
     * Class for filtering Reconduction
     */
    public static class ReconductionFilter extends Filter<Reconduction> {

        public ReconductionFilter() {}

        public ReconductionFilter(ReconductionFilter filter) {
            super(filter);
        }

        @Override
        public ReconductionFilter copy() {
            return new ReconductionFilter(this);
        }
    }

    /**
     * Class for filtering StatutAccord
     */
    public static class StatutAccordFilter extends Filter<StatutAccord> {

        public StatutAccordFilter() {}

        public StatutAccordFilter(StatutAccordFilter filter) {
            super(filter);
        }

        @Override
        public StatutAccordFilter copy() {
            return new StatutAccordFilter(this);
        }
    }

    @Serial
    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private StringFilter reference;

    private StringFilter intitule;

    private TypeAccordFilter type;

    private DomaineCooperationFilter domaine;

    private LocalDateFilter dateSignature;

    private LocalDateFilter dateEntreeVigueur;

    private LocalDateFilter dateFin;

    private ReconductionFilter reconduction;

    private StatutAccordFilter statut;

    private BooleanFilter visiblePublic;

    private LongFilter documentId;

    private LongFilter activiteId;

    private LongFilter accordParentId;

    private LongFilter comiteSuiviId;

    private LongFilter partenaireId;

    private Boolean distinct;

    // --- Filtres ajoutés pour la recherche multicritère (maquette 03) ---

    /** Mot-clé cherché dans l'intitulé, la référence, le nom, le pays et la ville du partenaire (?recherche.contains=...). */
    private StringFilter recherche;

    /** Région du partenaire (?region.equals=EUROPE). */
    private PartenaireCriteria.RegionFilter region;

    public AccordCriteria() {}

    public AccordCriteria(AccordCriteria other) {
        this.id = other.optionalId().map(LongFilter::copy).orElse(null);
        this.reference = other.optionalReference().map(StringFilter::copy).orElse(null);
        this.intitule = other.optionalIntitule().map(StringFilter::copy).orElse(null);
        this.type = other.optionalType().map(TypeAccordFilter::copy).orElse(null);
        this.domaine = other.optionalDomaine().map(DomaineCooperationFilter::copy).orElse(null);
        this.dateSignature = other.optionalDateSignature().map(LocalDateFilter::copy).orElse(null);
        this.dateEntreeVigueur = other.optionalDateEntreeVigueur().map(LocalDateFilter::copy).orElse(null);
        this.dateFin = other.optionalDateFin().map(LocalDateFilter::copy).orElse(null);
        this.reconduction = other.optionalReconduction().map(ReconductionFilter::copy).orElse(null);
        this.statut = other.optionalStatut().map(StatutAccordFilter::copy).orElse(null);
        this.visiblePublic = other.optionalVisiblePublic().map(BooleanFilter::copy).orElse(null);
        this.documentId = other.optionalDocumentId().map(LongFilter::copy).orElse(null);
        this.activiteId = other.optionalActiviteId().map(LongFilter::copy).orElse(null);
        this.accordParentId = other.optionalAccordParentId().map(LongFilter::copy).orElse(null);
        this.comiteSuiviId = other.optionalComiteSuiviId().map(LongFilter::copy).orElse(null);
        this.partenaireId = other.optionalPartenaireId().map(LongFilter::copy).orElse(null);
        this.distinct = other.distinct;
        this.recherche = other.recherche == null ? null : other.recherche.copy();
        this.region = other.region == null ? null : other.region.copy();
    }

    public StringFilter getRecherche() {
        return recherche;
    }

    public void setRecherche(StringFilter recherche) {
        this.recherche = recherche;
    }

    public PartenaireCriteria.RegionFilter getRegion() {
        return region;
    }

    public void setRegion(PartenaireCriteria.RegionFilter region) {
        this.region = region;
    }

    @Override
    public AccordCriteria copy() {
        return new AccordCriteria(this);
    }

    public LongFilter getId() {
        return id;
    }

    public Optional<LongFilter> optionalId() {
        return Optional.ofNullable(id);
    }

    public LongFilter id() {
        if (id == null) {
            setId(new LongFilter());
        }
        return id;
    }

    public void setId(LongFilter id) {
        this.id = id;
    }

    public StringFilter getReference() {
        return reference;
    }

    public Optional<StringFilter> optionalReference() {
        return Optional.ofNullable(reference);
    }

    public StringFilter reference() {
        if (reference == null) {
            setReference(new StringFilter());
        }
        return reference;
    }

    public void setReference(StringFilter reference) {
        this.reference = reference;
    }

    public StringFilter getIntitule() {
        return intitule;
    }

    public Optional<StringFilter> optionalIntitule() {
        return Optional.ofNullable(intitule);
    }

    public StringFilter intitule() {
        if (intitule == null) {
            setIntitule(new StringFilter());
        }
        return intitule;
    }

    public void setIntitule(StringFilter intitule) {
        this.intitule = intitule;
    }

    public TypeAccordFilter getType() {
        return type;
    }

    public Optional<TypeAccordFilter> optionalType() {
        return Optional.ofNullable(type);
    }

    public TypeAccordFilter type() {
        if (type == null) {
            setType(new TypeAccordFilter());
        }
        return type;
    }

    public void setType(TypeAccordFilter type) {
        this.type = type;
    }

    public DomaineCooperationFilter getDomaine() {
        return domaine;
    }

    public Optional<DomaineCooperationFilter> optionalDomaine() {
        return Optional.ofNullable(domaine);
    }

    public DomaineCooperationFilter domaine() {
        if (domaine == null) {
            setDomaine(new DomaineCooperationFilter());
        }
        return domaine;
    }

    public void setDomaine(DomaineCooperationFilter domaine) {
        this.domaine = domaine;
    }

    public LocalDateFilter getDateSignature() {
        return dateSignature;
    }

    public Optional<LocalDateFilter> optionalDateSignature() {
        return Optional.ofNullable(dateSignature);
    }

    public LocalDateFilter dateSignature() {
        if (dateSignature == null) {
            setDateSignature(new LocalDateFilter());
        }
        return dateSignature;
    }

    public void setDateSignature(LocalDateFilter dateSignature) {
        this.dateSignature = dateSignature;
    }

    public LocalDateFilter getDateEntreeVigueur() {
        return dateEntreeVigueur;
    }

    public Optional<LocalDateFilter> optionalDateEntreeVigueur() {
        return Optional.ofNullable(dateEntreeVigueur);
    }

    public LocalDateFilter dateEntreeVigueur() {
        if (dateEntreeVigueur == null) {
            setDateEntreeVigueur(new LocalDateFilter());
        }
        return dateEntreeVigueur;
    }

    public void setDateEntreeVigueur(LocalDateFilter dateEntreeVigueur) {
        this.dateEntreeVigueur = dateEntreeVigueur;
    }

    public LocalDateFilter getDateFin() {
        return dateFin;
    }

    public Optional<LocalDateFilter> optionalDateFin() {
        return Optional.ofNullable(dateFin);
    }

    public LocalDateFilter dateFin() {
        if (dateFin == null) {
            setDateFin(new LocalDateFilter());
        }
        return dateFin;
    }

    public void setDateFin(LocalDateFilter dateFin) {
        this.dateFin = dateFin;
    }

    public ReconductionFilter getReconduction() {
        return reconduction;
    }

    public Optional<ReconductionFilter> optionalReconduction() {
        return Optional.ofNullable(reconduction);
    }

    public ReconductionFilter reconduction() {
        if (reconduction == null) {
            setReconduction(new ReconductionFilter());
        }
        return reconduction;
    }

    public void setReconduction(ReconductionFilter reconduction) {
        this.reconduction = reconduction;
    }

    public StatutAccordFilter getStatut() {
        return statut;
    }

    public Optional<StatutAccordFilter> optionalStatut() {
        return Optional.ofNullable(statut);
    }

    public StatutAccordFilter statut() {
        if (statut == null) {
            setStatut(new StatutAccordFilter());
        }
        return statut;
    }

    public void setStatut(StatutAccordFilter statut) {
        this.statut = statut;
    }

    public BooleanFilter getVisiblePublic() {
        return visiblePublic;
    }

    public Optional<BooleanFilter> optionalVisiblePublic() {
        return Optional.ofNullable(visiblePublic);
    }

    public BooleanFilter visiblePublic() {
        if (visiblePublic == null) {
            setVisiblePublic(new BooleanFilter());
        }
        return visiblePublic;
    }

    public void setVisiblePublic(BooleanFilter visiblePublic) {
        this.visiblePublic = visiblePublic;
    }

    public LongFilter getDocumentId() {
        return documentId;
    }

    public Optional<LongFilter> optionalDocumentId() {
        return Optional.ofNullable(documentId);
    }

    public LongFilter documentId() {
        if (documentId == null) {
            setDocumentId(new LongFilter());
        }
        return documentId;
    }

    public void setDocumentId(LongFilter documentId) {
        this.documentId = documentId;
    }

    public LongFilter getActiviteId() {
        return activiteId;
    }

    public Optional<LongFilter> optionalActiviteId() {
        return Optional.ofNullable(activiteId);
    }

    public LongFilter activiteId() {
        if (activiteId == null) {
            setActiviteId(new LongFilter());
        }
        return activiteId;
    }

    public void setActiviteId(LongFilter activiteId) {
        this.activiteId = activiteId;
    }

    public LongFilter getAccordParentId() {
        return accordParentId;
    }

    public Optional<LongFilter> optionalAccordParentId() {
        return Optional.ofNullable(accordParentId);
    }

    public LongFilter accordParentId() {
        if (accordParentId == null) {
            setAccordParentId(new LongFilter());
        }
        return accordParentId;
    }

    public void setAccordParentId(LongFilter accordParentId) {
        this.accordParentId = accordParentId;
    }

    public LongFilter getComiteSuiviId() {
        return comiteSuiviId;
    }

    public Optional<LongFilter> optionalComiteSuiviId() {
        return Optional.ofNullable(comiteSuiviId);
    }

    public LongFilter comiteSuiviId() {
        if (comiteSuiviId == null) {
            setComiteSuiviId(new LongFilter());
        }
        return comiteSuiviId;
    }

    public void setComiteSuiviId(LongFilter comiteSuiviId) {
        this.comiteSuiviId = comiteSuiviId;
    }

    public LongFilter getPartenaireId() {
        return partenaireId;
    }

    public Optional<LongFilter> optionalPartenaireId() {
        return Optional.ofNullable(partenaireId);
    }

    public LongFilter partenaireId() {
        if (partenaireId == null) {
            setPartenaireId(new LongFilter());
        }
        return partenaireId;
    }

    public void setPartenaireId(LongFilter partenaireId) {
        this.partenaireId = partenaireId;
    }

    public Boolean getDistinct() {
        return distinct;
    }

    public Optional<Boolean> optionalDistinct() {
        return Optional.ofNullable(distinct);
    }

    public Boolean distinct() {
        if (distinct == null) {
            setDistinct(true);
        }
        return distinct;
    }

    public void setDistinct(Boolean distinct) {
        this.distinct = distinct;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        final AccordCriteria that = (AccordCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(reference, that.reference) &&
            Objects.equals(intitule, that.intitule) &&
            Objects.equals(type, that.type) &&
            Objects.equals(domaine, that.domaine) &&
            Objects.equals(dateSignature, that.dateSignature) &&
            Objects.equals(dateEntreeVigueur, that.dateEntreeVigueur) &&
            Objects.equals(dateFin, that.dateFin) &&
            Objects.equals(reconduction, that.reconduction) &&
            Objects.equals(statut, that.statut) &&
            Objects.equals(visiblePublic, that.visiblePublic) &&
            Objects.equals(documentId, that.documentId) &&
            Objects.equals(activiteId, that.activiteId) &&
            Objects.equals(accordParentId, that.accordParentId) &&
            Objects.equals(comiteSuiviId, that.comiteSuiviId) &&
            Objects.equals(partenaireId, that.partenaireId) &&
            Objects.equals(distinct, that.distinct) &&
            Objects.equals(recherche, that.recherche) &&
            Objects.equals(region, that.region)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(
            id,
            reference,
            intitule,
            type,
            domaine,
            dateSignature,
            dateEntreeVigueur,
            dateFin,
            reconduction,
            statut,
            visiblePublic,
            documentId,
            activiteId,
            accordParentId,
            comiteSuiviId,
            partenaireId,
            distinct,
            recherche,
            region
        );
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "AccordCriteria{" +
            optionalId().map(f -> "id=" + f + ", ").orElse("") +
            optionalReference().map(f -> "reference=" + f + ", ").orElse("") +
            optionalIntitule().map(f -> "intitule=" + f + ", ").orElse("") +
            optionalType().map(f -> "type=" + f + ", ").orElse("") +
            optionalDomaine().map(f -> "domaine=" + f + ", ").orElse("") +
            optionalDateSignature().map(f -> "dateSignature=" + f + ", ").orElse("") +
            optionalDateEntreeVigueur().map(f -> "dateEntreeVigueur=" + f + ", ").orElse("") +
            optionalDateFin().map(f -> "dateFin=" + f + ", ").orElse("") +
            optionalReconduction().map(f -> "reconduction=" + f + ", ").orElse("") +
            optionalStatut().map(f -> "statut=" + f + ", ").orElse("") +
            optionalVisiblePublic().map(f -> "visiblePublic=" + f + ", ").orElse("") +
            optionalDocumentId().map(f -> "documentId=" + f + ", ").orElse("") +
            optionalActiviteId().map(f -> "activiteId=" + f + ", ").orElse("") +
            optionalAccordParentId().map(f -> "accordParentId=" + f + ", ").orElse("") +
            optionalComiteSuiviId().map(f -> "comiteSuiviId=" + f + ", ").orElse("") +
            optionalPartenaireId().map(f -> "partenaireId=" + f + ", ").orElse("") +
            optionalDistinct().map(f -> "distinct=" + f + ", ").orElse("") +
            (recherche != null ? "recherche=" + recherche + ", " : "") +
            (region != null ? "region=" + region + ", " : "") +
        "}";
    }
}
