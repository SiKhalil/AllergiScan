package com.example.allergiscan;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import com.example.allergiscan.model.Allergene;
import com.example.allergiscan.util.Alternatives;
import com.example.allergiscan.util.AnalyseurAllergenes;
import com.example.allergiscan.util.CarteAllergies;
import com.example.allergiscan.util.OpenFoodFacts;
import com.example.allergiscan.util.TexteEtiquette;

import org.json.JSONException;
import org.junit.Test;

import java.util.Arrays;
import java.util.List;

public class NouvellesFonctionsTest {

    @Test
    public void indexDeIgnoreAccentsEtPluriel() {
        String[] noms = {"Gluten", "Lait", "Œufs"};
        assertEquals(2, Alternatives.indexDe("oeuf", noms));
        assertEquals(-1, Alternatives.indexDe("Kiwi", noms));
    }

    @Test
    public void alternativeContenantUnAutreAllergeneEstRetiree() {
        List<Allergene> allergenes = Arrays.asList(
                new Allergene(1, "Lait", 2, "beurre"),
                new Allergene(2, "Gluten", 3, "blé, avoine"));
        List<String> sures = Alternatives.sansRisque("boisson de riz, boisson d'avoine", allergenes);
        assertEquals(Arrays.asList("boisson de riz"), sures);
    }

    @Test
    public void carteAllergiesContientNomGraviteEtContact() {
        String texte = CarteAllergies.texte("Khalil", Arrays.asList(new Allergene(1, "Lait", 2, "")),
                new String[]{"Légère", "Modérée", "Sévère"}, "Sami", "20000000");
        assertEquals("ALLERGIES ALIMENTAIRES - Khalil\n• Lait (Modérée)\nEn cas d'urgence : Sami 20000000", texte);
    }

    @Test
    public void produitLuDepuisLeJson() throws JSONException {
        OpenFoodFacts.Produit produit = OpenFoodFacts.lire("{\"status\":1,\"product\":{"
                + "\"product_name\":\"Biscuit\",\"ingredients_text\":\"farine, _lait_\"}}");
        assertEquals("Biscuit", produit.getNom());
        assertEquals("farine, lait", produit.getIngredients());
    }

    @Test
    public void produitInconnuDonneNull() throws JSONException {
        assertNull(OpenFoodFacts.lire("{\"status\":0}"));
    }

    @Test
    public void virguleDecimaleNeCoupePasUnIngredient() {
        assertEquals(Arrays.asList("lait 6,6%", "sucre", "cacao 7,4%"),
                new AnalyseurAllergenes().decouperIngredients("lait 6,6%, sucre,cacao 7,4%"));
    }

    @Test
    public void mentionSansGlutenNEstPasSignalee() {
        List<Allergene> allergenes = Arrays.asList(new Allergene(1, "Gluten", 3, "blé"));
        assertEquals(0, new AnalyseurAllergenes()
                .analyser("vanilline. Sans gluten.", allergenes, false).getCorrespondances().size());
    }

    @Test
    public void etiquetteNettoyee() {
        assertEquals("farine de blé, lait, noisette",
                TexteEtiquette.nettoyer("BISCUITS\nIngrédients : farine de\nblé, lait, noi-\nsette"));
    }
}
