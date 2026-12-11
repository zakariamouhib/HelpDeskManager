package helpdesk.model;

public class Technicien extends Personne {

    private String specialite;

    public Technicien(int id, String nom, String email, String specialite) {
        super(id, nom, email);
        this.specialite = specialite;
    }

    public String getSpecialite() {
        return specialite;
    }

    public void setSpecialite(String specialite) {
        this.specialite = specialite;
    }
}