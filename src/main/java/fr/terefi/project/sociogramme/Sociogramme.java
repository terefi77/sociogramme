package fr.terefi.project.sociogramme;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import guru.nidi.graphviz.engine.Format;
import guru.nidi.graphviz.engine.Graphviz;
import guru.nidi.graphviz.model.MutableGraph;
import guru.nidi.graphviz.model.MutableNode;

import static guru.nidi.graphviz.model.Factory.mutGraph;
import static guru.nidi.graphviz.model.Factory.mutNode;


public class Sociogramme {
    private Map<String, List<String>> relations;


    public Sociogramme() {
        this.relations = new HashMap<>();
    }

    public void ajouterPersonne(String nom) {
        relations.putIfAbsent(nom, new ArrayList<>());
    }
    public void supprimerPersonne(String nom){
        for(List<String> amis  : relations.values()) {

            amis.remove(nom);
        }
        this.relations.remove(nom);
    }

    public void creerAmitie(String p1, String p2){
        ajouterPersonne(p1);
        ajouterPersonne(p2);
        List sesAmis= this.relations.get(p1);
        if(!sesAmis.contains(p2)) {
            this.relations.get(p1).add(p2);
        }
        else {
            System.out.println("Il est ami avec p1 consin ");
        }
    }

    public void deleRelation(String p1, String p2){
        if (relations.containsKey(p1)) {
            relations.get(p1).remove(p2);
        }
    }

    public String only(){
        for (Map.Entry<String, List<String>> entry : relations.entrySet()) {
          String cle = entry.getKey();
            List amis = entry.getValue();
           if(amis.isEmpty()){
               return cle;
           }
        }
        return null;
    }

    /** Nombre de personnes qui ont choisi nom comme ami . */
    private int nbChoisiPar(String nom) {
        int n = 0;
        for (List<String> amis : relations.values()) {
            if (amis.contains(nom)) {
                n++;
            }
        }
        return n;
    }

    /** nemeur choisi comme ami par plus de 60% des AUTRES personnes. */
    public List<String> leaders(){
        List<String> meneurs = new ArrayList<>();
        int autres = relations.size() - 1;
        if (autres <= 0) {
            return meneurs;
        }
        for (String p : relations.keySet()) {
            if (nbChoisiPar(p) > 0.6 * autres) {
                meneurs.add(p);
            }
        }
        return meneurs;
    }

    /** consieller : personne en amitié réciproque avec un meneur. */
    public List<String> conseiller(){
        List<String> meneurs = this.leaders();
        Set<String> advisers = new LinkedHashSet<>();
        for (String m : meneurs) {
            for (String ami : relations.get(m)) {
                if (relations.get(ami).contains(m) && !meneurs.contains(ami)) {
                    advisers.add(ami);
                }
            }
        }
        return new ArrayList<>(advisers);
    }
    public List<String> groupeAmis(String depart) {
        List<String> groupe = new ArrayList<>();
        if (!relations.containsKey(depart)) {
            return groupe;
        }
        List<String> aVisiter = new ArrayList<>();
        aVisiter.add(depart);

        while (!aVisiter.isEmpty()) {
            String p = aVisiter.remove(0);
            if (groupe.contains(p)) {
                continue;
            }
            groupe.add(p);

            for (String ami : relations.get(p)) {
                if (relations.get(ami).contains(p) && !groupe.contains(ami)) {
                    aVisiter.add(ami);
                }
            }
        }
        if (groupe.size() < 2) {
            groupe.clear();
        }
        return groupe;
    }

    
    public void sauvegarderJson(String cheminFichier) throws Exception {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        String json = gson.toJson(this.relations);

        try (FileWriter writer = new FileWriter(cheminFichier)) {
            writer.write(json);
        } catch (IOException e) {
            throw new Exception("Erreur lors de la sauvegarde du fichier JSON : " + e.getMessage());
        }
    }
    public void sauvegarderGraphe(String cheminFichier) throws IOException {
        MutableGraph graphe = mutGraph("sociogramme").setDirected(true);
        for (Map.Entry<String, List<String>> e : relations.entrySet()) {
            MutableNode personne = mutNode(e.getKey());
            for (String ami : e.getValue()) {
                personne.addLink(mutNode(ami));
            }
            graphe.add(personne);
        }
        Graphviz.fromGraph(graphe).width(800).render(Format.PNG).toFile(new File(cheminFichier));
    }
}

