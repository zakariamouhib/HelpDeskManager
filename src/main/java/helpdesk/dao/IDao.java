package helpdesk.dao;

import java.sql.SQLException;
import java.util.List;

// Operations communes a tous les DAO
public interface IDao<T> {

    // enregistre l'objet et retourne une copie avec l'identifiant genere par la base
    T ajouter(T objet) throws SQLException;

    void modifier(T objet) throws SQLException;

    void supprimer(int id) throws SQLException;

    // retourne null si aucun enregistrement ne correspond
    T trouverParId(int id) throws SQLException;

    List<T> lister() throws SQLException;

    List<T> rechercher(String motCle) throws SQLException;
}