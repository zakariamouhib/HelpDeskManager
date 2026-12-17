package helpdesk.model;

import java.time.LocalDate;

public class Incident {

    private int id;
    private String titre;
    private String description;
    private LocalDate dateCreation;
    private Priorite priorite;
    private Statut statut;
    private Categorie categorie;
    private Demandeur demandeur;
    private Technicien technicien; // peut etre null si non affecte

    // constructeur pour un nouvel incident : statut OUVERT et date du jour
    public Incident(int id, String titre, String description,
                    Categorie categorie, Priorite priorite, Demandeur demandeur) {
        this.id = id;
        this.titre = titre;
        this.description = description;
        this.categorie = categorie;
        this.priorite = priorite;
        this.demandeur = demandeur;
        this.statut = Statut.OUVERT;          // regle de gestion : statut par defaut
        this.dateCreation = LocalDate.now();
        this.technicien = null;
    }

    // constructeur complet : reconstruit un incident a partir de la base de donnees
    public Incident(int id, String titre, String description, LocalDate dateCreation,
                    Priorite priorite, Statut statut, Categorie categorie,
                    Demandeur demandeur, Technicien technicien) {
        this.id = id;
        this.titre = titre;
        this.description = description;
        this.dateCreation = dateCreation;
        this.priorite = priorite;
        this.statut = statut;
        this.categorie = categorie;
        this.demandeur = demandeur;
        this.technicien = technicien;
    }

    public int getId() {
        return id;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getDateCreation() {
        return dateCreation;
    }

    public Priorite getPriorite() {
        return priorite;
    }

    public void setPriorite(Priorite priorite) {
        this.priorite = priorite;
    }

    public Statut getStatut() {
        return statut;
    }

    public void setStatut(Statut statut) {
        this.statut = statut;
    }

    public Categorie getCategorie() {
        return categorie;
    }

    public void setCategorie(Categorie categorie) {
        this.categorie = categorie;
    }

    public Demandeur getDemandeur() {
        return demandeur;
    }

    public Technicien getTechnicien() {
        return technicien;
    }

    public void setTechnicien(Technicien technicien) {
        this.technicien = technicien;
    }

    @Override
    public String toString() {
        return "#" + id + " - " + titre + " [" + priorite + ", " + statut + "]";
    }
}