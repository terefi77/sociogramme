package fr.terefi.project;

import fr.terefi.project.sociogramme.Personne;
import fr.terefi.project.sociogramme.Sociogramme;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

public class Main {
    static void executer(Sociogramme g, String ligne) {
        String[] m = ligne.trim().split("\\s+");
        if (m[0].isEmpty()) return;
        try {
        switch (m[0].toUpperCase()) {
            case "NODE"->g.ajouterPersonne(m[1]);
            case "DEL" -> g.supprimerPersonne(m[1]);
            case "FRIEND"-> g.creerAmitie(m[1], m[2]);
            case "UNFRIEND"-> g.deleRelation(m[1], m[2]);
            case "SAVE" -> {
                String fichier = m.length > 1 ? m[1] : "sociogramme.json";
                try {
                    g.sauvegarderJson(fichier);
                    System.out.println("sauvegardé dans " + fichier);
                } catch (Exception e) {
                    System.out.println(e.getMessage());
                }
            }
            case "GRAPH" -> {
                String fichier = m.length > 1 ? m[1] : "sociogramme.png";
                try {
                    g.sauvegarderGraphe(fichier);
                    System.out.println("graphe sauvegardé dans " + fichier);
                } catch (Exception e) {
                    System.out.println(e.getMessage());
                }
            }
            case "GET"-> {
                switch (m[1].toUpperCase()) {
                    case "LONELY" -> System.out.println(g.only());
                    case "LEADERS"-> System.out.println(g.leaders());
                    case "ADVISERS"-> System.out.println(g.conseiller());
                    case "GROUPS"-> System.out.println(g.groupeAmis(m[2]));
                    default -> System.out.println("commande infconnue : " + ligne);
                }
            }
            default -> System.out.println("comande inconnue : " + ligne);
        }
        } catch (ArrayIndexOutOfBoundsException e) {
            System.out.println("argument manquant : " + ligne);
        }
    }

    public static void main(String[] args) throws FileNotFoundException {
        Sociogramme g = new Sociogramme();
        Scanner sc;
        boolean modeClavier;
        if (args.length > 0) {
            sc = new Scanner(new File(args[0]));
            modeClavier = false;
        } else {
            sc = new Scanner(System.in);
            modeClavier = true;
        }
        while (true) {
            if (modeClavier) {
                System.out.print("> ");
            }
            if (!sc.hasNextLine()) {
                break;
            }
            executer(g, sc.nextLine());
        }
        sc.close();
    }
}