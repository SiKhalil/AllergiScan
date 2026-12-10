package com.example.allergiscan.util;

import com.example.allergiscan.model.Allergene;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

public class AnalyseurAllergenes {

    public static final int SUR = 0;
    public static final int ATTENTION = 1;
    public static final int DANGER = 2;

    public static class Correspondance {
        private final String ingredient;
        private final String allergene;
        private final int gravite;

        public Correspondance(String ingredient, String allergene, int gravite) {
            this.ingredient = ingredient;
            this.allergene = allergene;
            this.gravite = gravite;
        }

        public String getIngredient() {
            return ingredient;
        }

        public String getAllergene() {
            return allergene;
        }

        public int getGravite() {
            return gravite;
        }
    }

    public static class Resultat {
        private final int verdict;
        private final List<Correspondance> correspondances;

        public Resultat(int verdict, List<Correspondance> correspondances) {
            this.verdict = verdict;
            this.correspondances = correspondances;
        }

        public int getVerdict() {
            return verdict;
        }

        public List<Correspondance> getCorrespondances() {
            return correspondances;
        }
    }

    public Resultat analyser(String texteIngredients, List<Allergene> allergenes, boolean modeStrict) {
        List<Correspondance> correspondances = new ArrayList<>();
        for (String ingredient : decouperIngredients(texteIngredients)) {
            if (normaliser(ingredient).startsWith("sans ")) {
                continue;
            }
            for (Allergene allergene : allergenes) {
                if (ingredientContientAllergene(ingredient, allergene)) {
                    correspondances.add(new Correspondance(ingredient, allergene.getNom(), allergene.getGravite()));
                }
            }
        }
        return new Resultat(calculerVerdict(correspondances, modeStrict), correspondances);
    }

    public int calculerVerdict(List<Correspondance> correspondances, boolean modeStrict) {
        if (correspondances.isEmpty()) {
            return SUR;
        }
        if (modeStrict) {
            return DANGER;
        }
        for (Correspondance correspondance : correspondances) {
            if (correspondance.getGravite() >= 3) {
                return DANGER;
            }
        }
        return ATTENTION;
    }

    public static String normaliser(String texte) {
        if (texte == null) {
            return "";
        }
        String minuscule = texte.toLowerCase(Locale.ROOT).replace("œ", "oe").replace("æ", "ae");
        String sansAccents = Normalizer.normalize(minuscule, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return sansAccents.trim();
    }

    public List<String> decouperIngredients(String texte) {
        List<String> ingredients = new ArrayList<>();
        if (texte == null) {
            return ingredients;
        }
        for (String morceau : texte.split("(?:[;\\r\\n]|(?<!\\d)[,.]|[,.](?!\\d))+")) {
            String ingredient = morceau.trim();
            if (!ingredient.isEmpty()) {
                ingredients.add(ingredient);
            }
        }
        return ingredients;
    }

    public List<String> motsCles(Allergene allergene) {
        List<String> mots = new ArrayList<>();
        ajouterMot(mots, allergene.getNom());
        if (allergene.getSynonymes() != null) {
            for (String synonyme : allergene.getSynonymes().split(",")) {
                ajouterMot(mots, synonyme);
            }
        }
        return mots;
    }

    private void ajouterMot(List<String> mots, String mot) {
        String propre = normaliser(mot);
        if (!propre.isEmpty() && !mots.contains(propre)) {
            mots.add(propre);
        }
    }

    public boolean ingredientContientAllergene(String ingredient, Allergene allergene) {
        for (String mot : motsCles(allergene)) {
            if (contientMotEntier(ingredient, mot)) {
                return true;
            }
        }
        return false;
    }

    public boolean contientMotEntier(String ingredient, String mot) {
        String base = normaliser(mot);
        if (base.length() > 3 && base.endsWith("s")) {
            base = base.substring(0, base.length() - 1);
        }
        String motif = "(^|[^a-z0-9])" + Pattern.quote(base) + "s?([^a-z0-9]|$)";
        return Pattern.compile(motif).matcher(normaliser(ingredient)).find();
    }
}
