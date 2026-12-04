package fr.terefi.project.sociogramme;

import javax.management.RuntimeErrorException;
import java.util.ArrayList;

import static java.lang.System.exit;

public class Personne {
    private String nom;
    private int age;
    private String  sexe;
    private static ArrayList<String> tabNoms=new ArrayList<>();
    public Personne(String nom, int age, String sexe){
        if (tabNoms.contains(nom)){
           System.out.println("Nom existe déja");
           exit(0);
        }
        this.nom=nom;
        this.age=age;
        this.sexe=sexe;
        tabNoms.add(nom);
    }
    public void setNom(String nom){
        this.nom=nom;
    }
    public String getNom(){
        return this.nom;
    }
}
