package sn.unchk.cooperation.service.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Données envoyées par le formulaire « Devenir partenaire ».
 * Les annotations de validation sont vérifiées automatiquement grâce à @Valid dans le contrôleur
 * (réponse 400 si un champ est vide, trop long ou si l'e-mail est invalide).
 */
public record DemandePartenariatDTO(
    @NotBlank @Size(max = 200) String etablissement,
    @NotBlank @Email @Size(max = 150) String email,
    @NotBlank @Size(max = 2000) String projet
) {}
