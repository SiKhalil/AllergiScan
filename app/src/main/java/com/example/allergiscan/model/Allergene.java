package com.example.allergiscan.model;

public class Allergene {

    private int id;
    private String nom;
    private int gravite;
    private String synonymes;

    public Allergene() {
    }

    public Allergene(String nom, int gravite, String synonymes) {
        this.nom = nom;
        this.gravite = gravite;
        this.synonymes = synonymes;
    }

    public Allergene(int id, String nom, int gravite, String synonymes) {
        this.id = id;
        this.nom = nom;
        this.gravite = gravite;
        this.synonymes = synonymes;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public int getGravite() {
        return gravite;
    }

    public void setGravite(int gravite) {
        this.gravite = gravite;
    }

    public String getSynonymes() {
        return synonymes;
    }

    public void setSynonymes(String synonymes) {
        this.synonymes = synonymes;
    }
}
