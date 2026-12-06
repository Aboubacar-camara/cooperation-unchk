package sn.unchk.cooperation.security;

/**
 * Rôles (« authorities ») Spring Security de l'application.
 * <ul>
 *   <li>ROLE_ADMIN : administrateur (gestion des utilisateurs + toutes les fonctions métier) ;</li>
 *   <li>ROLE_GESTIONNAIRE : agent du Service de la Coopération (gestion des accords, partenaires...) ;</li>
 *   <li>ROLE_USER : rôle technique de base JHipster (compte connecté, sans accès métier).</li>
 * </ul>
 */
public final class AuthoritiesConstants {

    public static final String ADMIN = "ROLE_ADMIN";

    public static final String GESTIONNAIRE = "ROLE_GESTIONNAIRE";

    public static final String USER = "ROLE_USER";

    public static final String ANONYMOUS = "ROLE_ANONYMOUS";

    private AuthoritiesConstants() {}
}
