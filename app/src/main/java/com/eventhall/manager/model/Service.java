package com.eventhall.manager.model;

public class Service {

    private int id;
    private String nom;
    private String categorie;
    private String description;
    private double prix;
    private boolean disponible;

    public Service(int id, String nom, String categorie, String description, double prix, boolean disponible) {
        this.id = id;
        this.nom = nom;
        this.categorie = categorie;
        this.description = description;
        this.prix = prix;
        this.disponible = disponible;
    }

    public int getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public String getCategorie() {
        return categorie;
    }

    public String getDescription() {
        return description;
    }

    public double getPrix() {
        return prix;
    }

    public boolean isDisponible() {
        return disponible;
    }
}
