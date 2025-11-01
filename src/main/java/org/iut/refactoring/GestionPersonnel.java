package org.iut.refactoring;

import java.util.*;
import java.time.*;

public class GestionPersonnel {

    public List<Employe> listeEmployes = new ArrayList<>();
    public ArrayList<Object[]> employes = new ArrayList<>();
    public HashMap<String, Double> salairesEmployes = new HashMap<>();
    public ArrayList<String> logs = new ArrayList<>();

    private Employe findById(String id) {
        return listeEmployes.stream()
                .filter(e -> e.getId().equals(id))
                .findFirst()
                .orElse(null);
    }


    public void ajouteSalarie(String type, String nom, double salaireDeBase, int experience, String equipe) {
        String id = UUID.randomUUID().toString();
        Object[] emp = new Object[6];
        emp[0] = id;
        emp[1] = type;
        emp[2] = nom;
        emp[3] = salaireDeBase;
        emp[4] = experience;
        emp[5] = equipe;
        
        employes.add(emp);

        TypeEmploye typeEnum;
        try {
            typeEnum = TypeEmploye.valueOf(type.replace(" ", "_"));
        } catch (IllegalArgumentException e) {
            typeEnum = TypeEmploye.INCONNU;
        }

        listeEmployes.add(new Employe((String)emp[0],nom,typeEnum,salaireDeBase,experience,equipe));
        double salaireFinal = calculSalaireFinal(typeEnum, salaireDeBase, experience);
        
        salairesEmployes.put(id, salaireFinal);
        
        logs.add(LocalDateTime.now() + " - Ajout de l'employé: " + nom);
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
    
    public void generationRapport(String typeRapport, String filtre) {
        System.out.println("=== RAPPORT: " + typeRapport + " ===");
        
        if (typeRapport.equals("SALAIRE")) {
            for (Employe e : listeEmployes) {
                if (filtre == null || filtre.isEmpty() || e.getDivision().equals(filtre)) {
                    double salaire = calculSalaire(e.getId());
                    System.out.println(e.getNom() + ": " + salaire + " €");
                }
            }
        } else if (typeRapport.equals("EXPERIENCE")) {
            for (Employe e : listeEmployes) {
                if (filtre == null || filtre.isEmpty() || e.getDivision().equals(filtre))
                    System.out.println(e.getNom() + ": " + e.getExperience() + " ans d'expérience");
            }
        } else if (typeRapport.equals("DIVISION")) {
            HashMap<String, Integer> compteurDivisions = new HashMap<>();
            for (Employe e : listeEmployes) {
                String div = e.getDivision();
                compteurDivisions.put(div, compteurDivisions.getOrDefault(div, 0) + 1);
            }
            for (Map.Entry<String, Integer> entry : compteurDivisions.entrySet()) {
                System.out.println(entry.getKey() + ": " + entry.getValue() + " employés");
            }
        }
        logs.add(LocalDateTime.now() + " - Rapport généré: " + typeRapport);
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

        double nouveauSalaire = calculSalaireFinal(typeEnum, emp.getSalaireBase(), emp.getExperience());
        salairesEmployes.put(employeId, nouveauSalaire);

        logs.add(LocalDateTime.now() + " - Avancement de l'employé: " + emp.getNom() + " au poste de " + newType);
        System.out.println("Employé promu avec succès!");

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
        Object[] emp = null;
        for (Object[] e : employes) {
            if (e[0].equals(employeId)) {
                emp = e;
                break;
            }
        } 
        if (emp == null) return 0;
        
        String type = (String) emp[1];
        int experience = (int) emp[4];
        double salaireDeBase = (double) emp[3];
        
        double bonus = 0;
        if (type.equals("DEVELOPPEUR")) {
            bonus = salaireDeBase * 0.1;
            if (experience > 5) {
                bonus = bonus * 1.5;
            }
        } else if (type.equals("CHEF DE PROJET")) {
            bonus = salaireDeBase * 0.2;
            if (experience > 3) {
                bonus = bonus * 1.3;
            }
        } else if (type.equals("STAGIAIRE")) {
            bonus = 0; // Pas de bonus
        }
        return bonus;
    }
}



