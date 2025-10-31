package org.iut.refactoring;

public class Employe {
    private final String id;
    private final String nom;
    private TypeEmploye type;
    private final double salaireBase;
    private final int experience;
    private final String division;

    public Employe(String id, String nom, TypeEmploye type, double salaireBase, int experience, String division) {
        this.id = id;
        this.nom = nom;
        this.type = type;
        this.salaireBase = salaireBase;
        this.experience = experience;
        this.division = division;
    }

    public String getId() { return id; }
    public String getNom() { return nom; }
    public TypeEmploye getType() { return type; }
    public void setType(TypeEmploye type) { this.type = type; }
    public double getSalaireBase() { return salaireBase; }
    public int getExperience() { return experience; }
    public String getDivision() { return division; }
}
