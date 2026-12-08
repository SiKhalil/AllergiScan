package com.example.allergiscan.util;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Statistiques {

    public static String allergeneLePlusFrequent(List<String> detailsScans) {
        Map<String, Integer> compteurs = new LinkedHashMap<>();
        for (String details : detailsScans) {
            for (String allergene : allergenesDuScan(details)) {
                Integer total = compteurs.get(allergene);
                compteurs.put(allergene, total == null ? 1 : total + 1);
            }
        }
        String meilleur = "";
        int maximum = 0;
        for (Map.Entry<String, Integer> entree : compteurs.entrySet()) {
            if (entree.getValue() > maximum) {
                maximum = entree.getValue();
                meilleur = entree.getKey();
            }
        }
        return meilleur;
    }

    private static List<String> allergenesDuScan(String details) {
        List<String> noms = new ArrayList<>();
        if (details == null) {
            return noms;
        }
        for (String ligne : details.split("\n")) {
            int debut = ligne.indexOf("→ ");
            int fin = ligne.lastIndexOf(" (");
            if (debut >= 0 && fin > debut) {
                String nom = ligne.substring(debut + 2, fin).trim();
                if (!nom.isEmpty() && !noms.contains(nom)) {
                    noms.add(nom);
                }
            }
        }
        return noms;
    }
}
