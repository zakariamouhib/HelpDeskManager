package helpdesk.exceptions;

// Exception metier : signale une regle de gestion non respectee
// ou une erreur d'acces aux donnees, avec un message lisible par l'utilisateur
public class BusinessException extends Exception {

    public BusinessException(String message) {
        super(message);
    }

    public BusinessException(String message, Throwable cause) {
        super(message, cause);
    }
}