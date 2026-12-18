package helpdesk.utils;

import helpdesk.exceptions.BusinessException;

// Controles de saisie communs a plusieurs services
public final class Validateur {

    private Validateur() {
        // classe utilitaire : pas d'instance
    }

    public static void verifierPersonne(String nom, String email) throws BusinessException {
        if (nom == null || nom.isBlank()) {
            throw new BusinessException("Le nom est obligatoire.");
        }
        if (email == null || email.isBlank()) {
            throw new BusinessException("L'email est obligatoire.");
        }
        if (!email.contains("@") || !email.contains(".")) {
            throw new BusinessException("L'email n'est pas valide.");
        }
    }

    public static void verifierSpecialite(String specialite) throws BusinessException {
        if (specialite == null || specialite.isBlank()) {
            throw new BusinessException("La spécialité est obligatoire.");
        }
    }
}