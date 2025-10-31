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
            for (Object[] emp : employes) {
                if (filtre == null || filtre.isEmpty() || 
                    emp[5].equals(filtre)) {
                    String id = (String) emp[0];
                    String nom = (String) emp[2];
                    double salaire = calculSalaire(id);
                    System.out.println(nom + ": " + salaire + " €");
                }
            }
        } else if (typeRapport.equals("EXPERIENCE")) {
            for (Object[] emp : employes) {
                if (filtre == null || filtre.isEmpty() || 
                    emp[5].equals(filtre)) {
                    String nom = (String) emp[2];
                    int exp = (int) emp[4];
                    System.out.println(nom + ": " + exp + " années");
                }
            }
        } else if (typeRapport.equals("DIVISION")) {
            HashMap<String, Integer> compteurDivisions = new HashMap<>();
            for (Object[] emp : employes) {
                String div = (String) emp[5];
                compteurDivisions.put(div, compteurDivisions.getOrDefault(div, 0) + 1);
            }
            for (Map.Entry<String, Integer> entry : compteurDivisions.entrySet()) {
                System.out.println(entry.getKey() + ": " + entry.getValue() + " employés");
            }
        }
        logs.add(LocalDateTime.now() + " - Rapport généré: " + typeRapport);
    }
    
    public void avancementEmploye(String employeId, String newType) {
        for (Object[] emp : employes) {
            if (emp[0].equals(employeId)) {
                emp[1] = newType;
                
                double baseSalary = (double) emp[3];
                double nouveauSalaire = calculSalaire(employeId);
                salairesEmployes.put(employeId, nouveauSalaire);
                
                logs.add(LocalDateTime.now() + " - Employé promu: " + emp[2]);
                System.out.println("Employé promu avec succès!");
                return;
            }
        }
        System.out.println("ERREUR: impossible de trouver l'employé");
    }
    
    public ArrayList<Object[]> getEmployesParDivision(String division) {
        ArrayList<Object[]> resultat = new ArrayList<>();
        for (Object[] emp : employes) {
            if (emp[5].equals(division)) {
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



