package sn.unchk.cooperation.service;

/**
 * Exception levée lorsqu'une règle métier n'est pas respectée
 * (ex. : date de fin antérieure à la date de signature, référence déjà utilisée...).
 * <p>
 * Elle est traduite en réponse HTTP 400 (Bad Request) par l'ExceptionTranslator,
 * avec le message en français et un code d'erreur exploitable par le frontend.
 */
public class RegleMetierException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /** Code court de l'erreur (ex. : "referenceexiste"), renvoyé au frontend sous la forme "error.<code>". */
    private final String code;

    public RegleMetierException(String message, String code) {
        super(message);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
