package org.iut.refactoring;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TestPersonnel {
    private GestionPersonnel gestion;

    @BeforeEach
    void setUp() {
        gestion = new GestionPersonnel();
    }

    @Test
    @DisplayName("Ajout d'un développeur")
    void testAjouteEmploye() {
        gestion.ajouteSalarie("DEVELOPPEUR", "Alice", 50000, 6, "IT");
        double salaire = gestion.salairesEmployes.values().iterator().next();
        assertEquals(50000 * 1.2 * 1.15, salaire, 0.001);
    }

    @Test
    @DisplayName("Ajout d'un chef de projet")
    void testAjouteChefDeProjet() {
        gestion.ajouteSalarie("CHEF DE PROJET", "Bob", 60000, 4, "RH");
        double salaire = gestion.salairesEmployes.values().iterator().next();
        assertEquals(60000 * 1.5 * 1.1 + 5000, salaire, 0.001);
    }

    @Test
    @DisplayName("Ajout d'un stagiaire")
    void testAjouteStagiaire() {
        gestion.ajouteSalarie("STAGIAIRE", "Charlie", 20000, 0, "IT");
        double salaire = gestion.salairesEmployes.values().iterator().next();
        assertEquals(20000 * 0.6, salaire, 0.001);
    }

    @Test
    @DisplayName("Ajout d'un salarié inconnu")
    void testAjoutEmployeInconnu() {
        gestion.ajouteSalarie("INCONNU", "Dan", 55000, 12, "IT");
        double salaire = gestion.salairesEmployes.values().iterator().next();
        assertEquals(55000, salaire, 0.001);
    }

    @Test
    @DisplayName("Calcul du salaire d'un développeur")
    void testCalculSalaireDeveloppeur() {
        gestion.ajouteSalarie("DEVELOPPEUR", "Eve", 70000, 12, "IT");
        String eveId = gestion.listeEmployes.getFirst().getId();
        double salaire = gestion.calculSalaire(eveId);
        assertEquals(70000 * 1.2 * 1.15*1.05, salaire, 0.001);
    }

    @Test
    @DisplayName("Calcul du salaire d'un chef de projet")
    void testCalculSalaireChefDeProjet() {
        gestion.ajouteSalarie("CHEF DE PROJET", "Frank", 80000, 4, "RH");
        String frankId = gestion.listeEmployes.getFirst().getId();
        double salaire = gestion.calculSalaire(frankId);
        assertEquals(80000 * 1.5*1.1 + 5000, salaire, 0.001);
    }

    @Test
    @DisplayName("Calcul du salaire d'un stagiaire")
    void testCalculSalaireStagiaire() {
        gestion.ajouteSalarie("STAGIAIRE", "Grace", 30000, 1, "IT");
        String graceId = gestion.listeEmployes.getFirst().getId();
        double salaire = gestion.calculSalaire(graceId);
        assertEquals(30000 * 0.6, salaire, 0.001);
    }

    @Test
    @DisplayName("Calcul du salaire d'un employé inconnu")
    void testCalculSalaireEmployeInconnu() {
        double salaire = gestion.calculSalaire("inconnu-id");
        assertEquals(0, salaire, 0.001);
    }

    @Test
    @DisplayName("Génération de rapport de salaire")
    void testGenerationRapportSalaire() {
        gestion.ajouteSalarie("DEVELOPPEUR", "Alice", 50000, 6, "IT");
        gestion.generationRapport("SALAIRE", "IT");
        assertTrue(gestion.logs.getLast().contains("Rapport généré"));
    }

    @Test
    @DisplayName ("Génération rapport d'expérience")
    void testGenerationRapportExp() {
        gestion.ajouteSalarie("CHEF DE PROJET", "Bob", 60000, 4, "RH");
        gestion.generationRapport("EXPERIENCE", null);
        assertTrue(gestion.logs.getLast().contains("Rapport généré"));
    }

    @Test
    @DisplayName ("Génération rapport de division")
    void testGenerationRapportDivision() {
        gestion.ajouteSalarie("DEVELOPPEUR", "Charlie", 70000, 5, "IT");
        gestion.ajouteSalarie("STAGIAIRE", "Dan", 20000, 0, "IT");
        gestion.ajouteSalarie("CHEF DE PROJET", "Eve", 80000, 6, "RH");
        gestion.generationRapport("DIVISION", null);
        assertTrue(gestion.logs.getLast().contains("Rapport généré"));
    }

    @Test
    @DisplayName ("Avancement d'un employé")
    void testAvancementEmploye() {
        gestion.ajouteSalarie("STAGIAIRE", "Chloé", 20000, 2, "IT");
        String id =  gestion.listeEmployes.getFirst().getId();
        gestion.avancementEmploye(id, "DEVELOPPEUR");

        Employe emp = gestion.listeEmployes.getFirst();
        assertEquals("DEVELOPPEUR", emp.getType().toString());
    }

    //todo test throw apres refac

    @Test
    @DisplayName("Employés par division")
    void testEmployesParDivision() {
        gestion.ajouteSalarie("DEVELOPPEUR", "Alice", 50000, 6, "IT");
        gestion.ajouteSalarie("CHEF DE PROJET", "Bob", 60000, 4, "RH");
        gestion.ajouteSalarie("STAGIAIRE", "Charlie", 20000, 0, "IT");

        List<Object[]> res = gestion.getEmployesParDivision("IT");
        assertEquals(2, res.size());
    }

    @Test
    @DisplayName("Employés par division vide")
    void testEmployesParDivisionVide() {
        gestion.ajouteSalarie("DEVELOPPEUR", "Alice", 50000, 6, "IT");
        List<Object[]> res = gestion.getEmployesParDivision("RH");
        assertTrue(res.isEmpty());
    }

    @Test
    @DisplayName("Calcul bonus annuel developpeur")
    void testCalculBonusAnnuelDev() {
        gestion.ajouteSalarie("DEVELOPPEUR", "Alice", 50000, 6, "IT");
        String aliceId = gestion.listeEmployes.getFirst().getId();
        double bonus = gestion.calculBonusAnnuel(aliceId);
        assertEquals(50000 * 0.1*1.5, bonus, 0.001);
    }

    @Test
    @DisplayName("Calcul bonus annuel chef de projet")
    void testCalculBonusAnnuelChefDeProjet() {
        gestion.ajouteSalarie("CHEF DE PROJET", "Bob", 60000, 4, "RH");
        String bobId = gestion.listeEmployes.getFirst().getId();
        double bonus = gestion.calculBonusAnnuel(bobId);
        assertEquals(60000 * 0.2 * 1.3, bonus, 0.001);
    }

    @Test
    @DisplayName("Calcul bonus annuel stagiaire")
    void testCalculBonusAnnuelStagiaire() {
        gestion.ajouteSalarie("STAGIAIRE", "Charlie", 20000, 0, "IT");
        String charlieId = gestion.listeEmployes.getFirst().getId();
        double bonus = gestion.calculBonusAnnuel(charlieId);
        assertEquals(0, bonus, 0.001);
    }

    @Test
    @DisplayName("Calcul bonus annuel employé inconnu")
    void testCalculBonusAnnuelEmployeInconnu() {
        assertEquals(0, gestion.calculBonusAnnuel("inconnu-id"), 0.001);
    }

}
