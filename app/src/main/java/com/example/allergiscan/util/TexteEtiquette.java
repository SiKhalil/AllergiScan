package com.example.allergiscan.util;

import java.util.regex.Pattern;

public class TexteEtiquette {

    private static final Pattern DEBUT_LISTE = Pattern.compile("(?is)^.*?ingr[ée]dients?\\s*:");

    public static String nettoyer(String texte) {
        String propre = texte.replace("-\n", "").replace('\n', ' ').trim();
        return DEBUT_LISTE.matcher(propre).replaceFirst("").trim();
    }
}
