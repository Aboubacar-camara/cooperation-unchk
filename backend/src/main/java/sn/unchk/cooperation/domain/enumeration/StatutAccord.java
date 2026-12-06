package sn.unchk.cooperation.domain.enumeration;

/**
 * Statut d'un accord (ECHEANCE_PROCHE est calculé : date de fin à moins de 90 jours).
 */
public enum StatutAccord {
    EN_NEGOCIATION,
    ACTIF,
    ECHEANCE_PROCHE,
    EXPIRE,
}
