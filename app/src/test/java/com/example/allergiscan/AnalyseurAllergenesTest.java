package com.example.allergiscan;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.example.allergiscan.model.Allergene;
import com.example.allergiscan.util.AnalyseurAllergenes;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

public class AnalyseurAllergenesTest {

    private AnalyseurAllergenes analyseur;
    private List<Allergene> allergenes;

    @Before
    public void preparer() {
        analyseur = new AnalyseurAllergenes();
        allergenes = new ArrayList<>();
        allergenes.add(new Allergene(1, "Lait", 2, "fromage, beurre, crème"));
        allergenes.add(new Allergene(2, "Arachide", 3, "cacahuète"));
        allergenes.add(new Allergene(3, "Œufs", 1, "oeuf, mayonnaise"));
    }

    @Test
    public void platSansAllergeneEstSur() {
        AnalyseurAllergenes.Resultat resultat = analyseur.analyser("tomate, riz, huile d'olive", allergenes, false);
        assertEquals(AnalyseurAllergenes.SUR, resultat.getVerdict());
        assertTrue(resultat.getCorrespondances().isEmpty());
    }

    @Test
    public void graviteModereeDonneAttention() {
        AnalyseurAllergenes.Resultat resultat = analyseur.analyser("pâtes; fromage râpé\nsel", allergenes, false);
        assertEquals(AnalyseurAllergenes.ATTENTION, resultat.getVerdict());
        assertEquals(1, resultat.getCorrespondances().size());
        assertEquals("Lait", resultat.getCorrespondances().get(0).getAllergene());
    }

    @Test
    public void graviteSevereDonneDanger() {
        AnalyseurAllergenes.Resultat resultat = analyseur.analyser("chocolat, Cacahuètes grillées", allergenes, false);
        assertEquals(AnalyseurAllergenes.DANGER, resultat.getVerdict());
    }

    @Test
    public void modeStrictTransformeToutEnDanger() {
        AnalyseurAllergenes.Resultat resultat = analyseur.analyser("mayonnaise", allergenes, true);
        assertEquals(AnalyseurAllergenes.DANGER, resultat.getVerdict());
    }

    @Test
    public void laitNeCorrespondPasALaitue() {
        assertTrue(analyseur.contientMotEntier("lait entier", "lait"));
        assertFalse(analyseur.contientMotEntier("laitue", "lait"));
        AnalyseurAllergenes.Resultat resultat = analyseur.analyser("laitue, tomate", allergenes, false);
        assertEquals(AnalyseurAllergenes.SUR, resultat.getVerdict());
    }

    @Test
    public void nomCacheEstDetecte() {
        Allergene lait = new Allergene(4, "Lait", 2, "caséine, lactosérum");
        List<Allergene> liste = new ArrayList<>();
        liste.add(lait);
        AnalyseurAllergenes.Resultat resultat = analyseur.analyser("sucre, Lactosérum en poudre", liste, false);
        assertEquals(AnalyseurAllergenes.ATTENTION, resultat.getVerdict());
    }

    @Test
    public void ingredientGardeSonTexteOriginal() {
        AnalyseurAllergenes.Resultat resultat = analyseur.analyser("  Crème fraîche ", allergenes, false);
        assertEquals("Crème fraîche", resultat.getCorrespondances().get(0).getIngredient());
    }

    @Test
    public void accentsEtPlurielsSontGeres() {
        assertTrue(analyseur.contientMotEntier("CRÈMES fraîches", "creme"));
        assertTrue(analyseur.contientMotEntier("2 oeufs", "oeuf"));
        assertTrue(analyseur.contientMotEntier("un œuf", "Œufs"));
        assertEquals("creme brulee", AnalyseurAllergenes.normaliser("  Crème Brûlée "));
    }
}
