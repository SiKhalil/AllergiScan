package com.example.allergiscan;

import android.content.DialogInterface;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputLayout;
import com.example.allergiscan.data.Helper;
import com.example.allergiscan.model.Allergene;
import com.example.allergiscan.util.Animations;
import com.example.allergiscan.util.Verdicts;

public class AllergeneFormActivity extends AppCompatActivity
        implements View.OnClickListener, SeekBar.OnSeekBarChangeListener {

    private ImageButton btnRetour;
    private TextView tvTitre;
    private TextInputLayout tilNom;
    private EditText etNom;
    private EditText etSynonymes;
    private ChipGroup cgSuggestions;
    private TextView tvGraviteLabel;
    private SeekBar sbGravite;
    private MaterialButton btnSupprimer;
    private MaterialButton btnEnregistrer;
    private MaterialCardView carteChamps;
    private MaterialCardView carteGravite;
    private LinearLayout layoutBoutons;
    private Helper helper;
    private String[] suggestionsNoms;
    private String[] suggestionsSynonymes;
    private int idAllergene = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_allergene_form);
        init();
        creerSuggestions();
        chargerAllergene();
        afficherGravite(sbGravite.getProgress());
        Animations.apparitionDecalee(carteChamps, carteGravite, layoutBoutons);
    }

    private void init() {
        btnRetour = findViewById(R.id.btnRetour);
        tvTitre = findViewById(R.id.tvTitre);
        tilNom = findViewById(R.id.tilNom);
        etNom = findViewById(R.id.etNom);
        etSynonymes = findViewById(R.id.etSynonymes);
        cgSuggestions = findViewById(R.id.cgSuggestions);
        tvGraviteLabel = findViewById(R.id.tvGraviteLabel);
        sbGravite = findViewById(R.id.sbGravite);
        btnSupprimer = findViewById(R.id.btnSupprimer);
        btnEnregistrer = findViewById(R.id.btnEnregistrer);
        carteChamps = findViewById(R.id.carteChamps);
        carteGravite = findViewById(R.id.carteGravite);
        layoutBoutons = findViewById(R.id.layoutBoutons);
        helper = new Helper(this);
        suggestionsNoms = getResources().getStringArray(R.array.suggestions_noms);
        suggestionsSynonymes = getResources().getStringArray(R.array.suggestions_synonymes);
        btnRetour.setOnClickListener(this);
        btnSupprimer.setOnClickListener(this);
        btnEnregistrer.setOnClickListener(this);
        sbGravite.setOnSeekBarChangeListener(this);
    }

    private void creerSuggestions() {
        for (int i = 0; i < suggestionsNoms.length; i++) {
            Chip chip = new Chip(this);
            chip.setText(suggestionsNoms[i]);
            chip.setTag(i);
            chip.setChipBackgroundColorResource(R.color.colorPrimaryLight);
            chip.setTextColor(ContextCompat.getColor(this, R.color.colorPrimaryDark));
            chip.setChipStrokeWidth(0f);
            chip.setOnClickListener(this);
            cgSuggestions.addView(chip);
        }
    }

    private void chargerAllergene() {
        idAllergene = getIntent().getIntExtra("id", -1);
        if (idAllergene == -1) {
            return;
        }
        Allergene allergene = helper.getOneAllergene(idAllergene);
        if (allergene == null) {
            idAllergene = -1;
            return;
        }
        tvTitre.setText(R.string.form_titre_modif);
        etNom.setText(allergene.getNom());
        etSynonymes.setText(allergene.getSynonymes());
        sbGravite.setProgress(allergene.getGravite() - 1);
        btnSupprimer.setVisibility(View.VISIBLE);
    }

    @Override
    public void onClick(View v) {
        if (v == btnRetour) {
            finish();
        } else if (v == btnEnregistrer) {
            enregistrer();
        } else if (v == btnSupprimer) {
            confirmerSuppression();
        } else if (v instanceof Chip) {
            appliquerSuggestion(v);
        }
    }

    private void appliquerSuggestion(View chip) {
        int index = (Integer) chip.getTag();
        etNom.setText(suggestionsNoms[index]);
        etSynonymes.setText(suggestionsSynonymes[index]);
        tilNom.setError(null);
        Animations.rebond(chip);
    }

    private void enregistrer() {
        String nom = etNom.getText().toString().trim();
        if (nom.isEmpty()) {
            afficherErreurNom(getString(R.string.erreur_champ_vide));
            return;
        }
        if (helper.existeDeja(nom, idAllergene)) {
            afficherErreurNom(getString(R.string.doublon));
            return;
        }
        Allergene allergene = new Allergene(idAllergene, nom, sbGravite.getProgress() + 1,
                etSynonymes.getText().toString().trim());
        if (idAllergene == -1) {
            helper.insertAllergene(allergene);
        } else {
            helper.updateAllergene(allergene);
        }
        Toast.makeText(this, R.string.allergene_enregistre, Toast.LENGTH_SHORT).show();
        finish();
    }

    private void afficherErreurNom(String message) {
        tilNom.setError(message);
        Animations.secouer(tilNom);
    }

    private void confirmerSuppression() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.confirmer_suppression_titre)
                .setMessage(R.string.confirmer_suppression_message)
                .setNegativeButton(R.string.annuler, null)
                .setPositiveButton(R.string.supprimer, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        helper.deleteAllergene(idAllergene);
                        Toast.makeText(AllergeneFormActivity.this, R.string.allergene_supprime,
                                Toast.LENGTH_SHORT).show();
                        finish();
                    }
                })
                .show();
    }

    private void afficherGravite(int progress) {
        int gravite = progress + 1;
        int couleur = ContextCompat.getColor(this, Verdicts.couleurGravite(gravite));
        tvGraviteLabel.setText(Verdicts.libelleGravite(gravite));
        tvGraviteLabel.setTextColor(couleur);
        sbGravite.setProgressTintList(ColorStateList.valueOf(couleur));
        sbGravite.setThumbTintList(ColorStateList.valueOf(couleur));
    }

    @Override
    public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
        Log.i("Information", "onProgressChanged " + progress);
        afficherGravite(progress);
        if (fromUser) {
            Animations.apparitionPop(tvGraviteLabel);
        }
    }

    @Override
    public void onStartTrackingTouch(SeekBar seekBar) {
    }

    @Override
    public void onStopTrackingTouch(SeekBar seekBar) {
    }

    @Override
    protected void onDestroy() {
        helper.close();
        super.onDestroy();
    }
}
