package sn.unchk.cooperation.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;

/**
 * Demande envoyée depuis le formulaire « Devenir partenaire » du site public.
 * <p>
 * Entité ajoutée à la main (elle ne figure pas dans cooperation.jdl) : c'est une simple
 * boîte de réception que le Service de la Coopération consulte, sans relation avec les accords.
 */
@Entity
@Table(name = "demande_partenariat")
public class DemandePartenariat implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    /** Nom de l'établissement ou de l'organisme qui souhaite coopérer. */
    @NotNull
    @Size(max = 200)
    @Column(name = "etablissement", length = 200, nullable = false)
    private String etablissement;

    /** E-mail professionnel pour la réponse. */
    @NotNull
    @Size(max = 150)
    @Column(name = "email", length = 150, nullable = false)
    private String email;

    /** Description du projet de coopération. */
    @NotNull
    @Size(max = 2000)
    @Column(name = "projet", length = 2000, nullable = false)
    private String projet;

    /** Date et heure de réception de la demande. */
    @NotNull
    @Column(name = "date_demande", nullable = false)
    private Instant dateDemande;

    /** Vrai lorsque le Service de la Coopération a traité la demande. */
    @NotNull
    @Column(name = "traitee", nullable = false)
    private Boolean traitee = false;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEtablissement() {
        return etablissement;
    }

    public void setEtablissement(String etablissement) {
        this.etablissement = etablissement;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getProjet() {
        return projet;
    }

    public void setProjet(String projet) {
        this.projet = projet;
    }

    public Instant getDateDemande() {
        return dateDemande;
    }

    public void setDateDemande(Instant dateDemande) {
        this.dateDemande = dateDemande;
    }

    public Boolean getTraitee() {
        return traitee;
    }

    public void setTraitee(Boolean traitee) {
        this.traitee = traitee;
    }
}
