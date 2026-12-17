package master1_isi_uvt.projet_java.model;

public class Categorie {

    private Integer id;
    private String libelle;
    private String description;
    private boolean actif;

    public Categorie() {
    }

    public Categorie(Integer id, String libelle, String description, boolean actif) {
        this.id = id;
        this.libelle = libelle;
        this.description = description;
        this.actif = actif;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getLibelle() {
        return libelle;
    }

    public void setLibelle(String libelle) {
        this.libelle = libelle;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isActif() {
        return actif;
    }

    public void setActif(boolean actif) {
        this.actif = actif;
    }
}
