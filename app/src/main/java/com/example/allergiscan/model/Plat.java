package com.example.allergiscan.model;

public class Plat {

    private int id;
    private String nom;
    private String categorie;
    private String ingredients;

    public Plat() {
    }

    public Plat(int id, String nom, String categorie, String ingredients) {
        this.id = id;
        this.nom = nom;
        this.categorie = categorie;
        this.ingredients = ingredients;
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

    public String getCategorie() {
        return categorie;
    }

    public void setCategorie(String categorie) {
        this.categorie = categorie;
    }

    public String getIngredients() {
        return ingredients;
    }

    public void setIngredients(String ingredients) {
        this.ingredients = ingredients;
    }
}
