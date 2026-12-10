package com.example.allergiscan.util;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class OpenFoodFacts {

    private static final String ADRESSE = "https://world.openfoodfacts.org/api/v2/product/";
    private static final String CHAMPS = ".json?fields=product_name,product_name_fr,ingredients_text,ingredients_text_fr";
    private static final int DELAI_MS = 10000;

    public static class Produit {
        private final String nom;
        private final String ingredients;

        public Produit(String nom, String ingredients) {
            this.nom = nom;
            this.ingredients = ingredients;
        }

        public String getNom() {
            return nom;
        }

        public String getIngredients() {
            return ingredients;
        }
    }

    public static Produit chercher(String code) throws IOException, JSONException {
        HttpURLConnection connexion = (HttpURLConnection) new URL(ADRESSE + code + CHAMPS).openConnection();
        connexion.setConnectTimeout(DELAI_MS);
        connexion.setReadTimeout(DELAI_MS);
        connexion.setRequestProperty("User-Agent", "AllergiScan/1.0 (Android)");
        try (BufferedReader lecteur = new BufferedReader(
                new InputStreamReader(connexion.getInputStream(), StandardCharsets.UTF_8))) {
            StringBuilder reponse = new StringBuilder();
            String ligne;
            while ((ligne = lecteur.readLine()) != null) {
                reponse.append(ligne);
            }
            return lire(reponse.toString());
        } catch (FileNotFoundException e) {
            return null;
        } finally {
            connexion.disconnect();
        }
    }

    public static Produit lire(String json) throws JSONException {
        JSONObject racine = new JSONObject(json);
        JSONObject produit = racine.optJSONObject("product");
        if (racine.optInt("status") != 1 || produit == null) {
            return null;
        }
        String nom = premierNonVide(produit.optString("product_name_fr"), produit.optString("product_name"));
        String ingredients = premierNonVide(produit.optString("ingredients_text_fr"),
                produit.optString("ingredients_text"));
        return new Produit(nom, ingredients.replace("_", ""));
    }

    private static String premierNonVide(String premier, String second) {
        return premier.trim().isEmpty() ? second.trim() : premier.trim();
    }
}
