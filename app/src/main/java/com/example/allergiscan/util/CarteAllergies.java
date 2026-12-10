package com.example.allergiscan.util;

import com.example.allergiscan.model.Allergene;

import java.util.List;

public class CarteAllergies {

    public static String texte(String prenom, List<Allergene> allergenes, String[] gravites,
                               String contactNom, String contactNumero) {
        StringBuilder texte = new StringBuilder("ALLERGIES ALIMENTAIRES");
        if (!prenom.isEmpty()) {
            texte.append(" - ").append(prenom);
        }
        for (Allergene allergene : allergenes) {
            texte.append("\n• ").append(allergene.getNom())
                    .append(" (").append(gravites[allergene.getGravite() - 1]).append(")");
        }
        if (!contactNumero.isEmpty()) {
            texte.append("\nEn cas d'urgence : ");
            if (!contactNom.isEmpty()) {
                texte.append(contactNom).append(" ");
            }
            texte.append(contactNumero);
        }
        return texte.toString();
    }
}
