package com.example.allergiscan;

import static org.junit.Assert.assertEquals;

import com.example.allergiscan.util.Statistiques;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class StatistiquesTest {

    @Test
    public void allergeneLePlusFrequentEstTrouve() {
        List<String> details = Arrays.asList(
                "• farine → Gluten (Sévère)\n• lait → Lait (Modérée)",
                "• beurre → Lait (Modérée)",
                "• pâtes → Gluten (Sévère)\n• crème → Lait (Modérée)\n• beurre → Lait (Modérée)");
        assertEquals("Lait", Statistiques.allergeneLePlusFrequent(details));
    }

    @Test
    public void aucunAllergeneDonneTexteVide() {
        List<String> details = new ArrayList<>();
        details.add("Aucun ingrédient à risque");
        assertEquals("", Statistiques.allergeneLePlusFrequent(details));
    }
}
