package org.iut.refactoring;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class Rapport {
    private final GestionPersonnel gp;

    public Rapport(GestionPersonnel gp) {
        this.gp = gp;
    }

    public List<String> generate(List<Employe> employes, TypeRapport type, String filtre) {
        return switch (type) {
            case SALAIRE -> rapportSalaire(employes, filtre);
            case EXPERIENCE -> rapportExperience(employes, filtre);
            case DIVISION -> rapportDivision(employes, filtre);
        };
    }

    private List<String> rapportSalaire(List<Employe> employes, String filtre) {
        return employes.stream()
                .filter(e -> filtre ==null || filtre.isEmpty() || e.getDivision().equals(filtre))
                .map(e -> "Employé: " + e.getNom() + ", Salaire: " + gp.calculSalaire(e.getId()) + " €")
                .toList();
    }

    private List<String> rapportExperience(List<Employe> employes, String filtre) {
        return employes.stream()
                .filter(e -> filtre == null || filtre.isEmpty() || e.getDivision().equals(filtre))
                .map(e -> "Employé: " + e.getNom() + ", Années d'expérience: " + e.getExperience())
                .toList();
    }

    private List<String> rapportDivision(List<Employe> employes, String filtre) {
        Map<String, Long> divisions = employes.stream()
                .filter(e -> filtre == null || filtre.isEmpty() || e.getDivision().equals(filtre))
                .collect(Collectors.groupingBy(Employe::getDivision, Collectors.counting()));

        return divisions.entrySet().stream()
                .map(entry -> entry.getKey() + ": " + entry.getValue() + " employés")
                .toList();
    }
}
