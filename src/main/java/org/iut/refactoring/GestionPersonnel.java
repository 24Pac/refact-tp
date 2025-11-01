package org.iut.refactoring;

import java.util.*;
import java.time.*;

public class GestionPersonnel {

    public List<Employe> listeEmployes = new ArrayList<>();
    public List<String> logs = new ArrayList<>();
    private final Rapport rapport = new Rapport(this);

    private Employe findById(String id) {
        return listeEmployes.stream()
                .filter(e -> e.getId().equals(id))
                .findFirst()
                .orElse(null);
    }


    public String ajouteSalarie(String type, String nom, double salaireDeBase, int experience, String equipe) {
        String id = UUID.randomUUID().toString();
        TypeEmploye typeEnum;
        try {
            typeEnum = TypeEmploye.valueOf(type.replace(" ", "_").toUpperCase());
        } catch (IllegalArgumentException e) {
            typeEnum = TypeEmploye.INCONNU;
        }

        listeEmployes.add(new Employe(id,nom,typeEnum,salaireDeBase,experience,equipe));

        
        logs.add(LocalDateTime.now() + " - Ajout de l'employé: " + nom);
        return id;
    }
    
    public double calculSalaireFinal(TypeEmploye type, double salaireDeBase, int experience) {
        double salaireFinal = salaireDeBase;
        switch (type) {
            case DEVELOPPEUR -> {
                salaireFinal *= 1.2;
                if (experience > 5) salaireFinal *=1.15;
                if (experience > 10) salaireFinal *=1.05;
            }
            case CHEF_DE_PROJET -> {
                salaireFinal *= 1.5;
                if (experience > 3) salaireFinal *=1.1;
                salaireFinal += 5000;
            }
            case STAGIAIRE -> salaireFinal*=0.6;
            default -> salaireFinal = salaireDeBase;
        }
        return salaireFinal;
    }

    public double calculSalaire(String employeId) {
        Employe emp = findById(employeId);
        if (emp == null) return 0;
        return calculSalaireFinal(emp.getType(), emp.getSalaireBase(), emp.getExperience());
    }
    
    public List<String> generationRapport(TypeRapport typeRapport, String filtre) {
        List<String> lignes = rapport.generate(listeEmployes, typeRapport, filtre);
        logs.add(LocalDateTime.now() + " - Rapport généré: " + typeRapport);
        return lignes;
    }
    
    public void avancementEmploye(String employeId, String newType) {
        Employe emp = findById(employeId);
        if (emp == null) {
            System.out.println("Impossible de trouver l'employé");
            return;
        }
        TypeEmploye typeEnum;
        try {
            typeEnum = TypeEmploye.valueOf(newType.replace(" ", "_").toUpperCase());
        } catch (IllegalArgumentException e) {
            typeEnum = TypeEmploye.INCONNU;
        }

        emp.setType(typeEnum);


        logs.add(LocalDateTime.now() + " - Avancement de l'employé: " + emp.getNom() + " au poste de " + newType);

    }
    
    public List<Employe> getEmployesParDivision(String division) {
        List<Employe> resultat = new ArrayList<>();
        for (Employe emp : listeEmployes) {
            if (emp.getDivision().equals(division)) {
                resultat.add(emp); 
            }
        }
        return resultat;
    }
    
    public void printLogs() {
        System.out.println("=== LOGS ===");
        for (String log : logs) {
            System.out.println(log);
        }
    }
    
    public double calculBonusAnnuel(String employeId) {
        Employe emp = findById(employeId);
        if (emp == null) return 0;
        TypeEmploye type = emp.getType();
        int experience = emp.getExperience();
        double salaireDeBase = emp.getSalaireBase();

        return switch (type) {
            case DEVELOPPEUR -> {
                double b = salaireDeBase * 0.1;
                if (experience > 5) b *= 1.5;
                yield b;
            }
            case CHEF_DE_PROJET -> {
                double b = salaireDeBase * 0.2;
                if (experience > 3) b *= 1.3;
                yield b;
            }
            default -> 0.0;
        };
    }
}



