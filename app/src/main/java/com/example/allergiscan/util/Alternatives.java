package com.example.allergiscan.util;

import com.example.allergiscan.model.Allergene;

import java.util.ArrayList;
import java.util.List;

public class Alternatives {

    public static int indexDe(String nom, String[] noms) {
        String cherche = singulier(nom);
        for (int i = 0; i < noms.length; i++) {
            if (singulier(noms[i]).equals(cherche)) {
                return i;
            }
        }
        return -1;
    }

    public static List<String> sansRisque(String propositions, List<Allergene> allergenes) {
        AnalyseurAllergenes analyseur = new AnalyseurAllergenes();
        List<String> sures = new ArrayList<>();
        for (String proposition : analyseur.decouperIngredients(propositions)) {
            if (analyseur.analyser(proposition, allergenes, false).getCorrespondances().isEmpty()) {
                sures.add(proposition);
            }
        }
        return sures;
    }

    private static String singulier(String texte) {
        String propre = AnalyseurAllergenes.normaliser(texte);
        if (propre.length() > 3 && propre.endsWith("s")) {
            return propre.substring(0, propre.length() - 1);
        }
        return propre;
    }
}
