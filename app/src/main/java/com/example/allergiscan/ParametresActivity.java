package com.example.allergiscan;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.textfield.TextInputLayout;
import com.example.allergiscan.util.Animations;
import com.example.allergiscan.util.PrefsManager;

public class ParametresActivity extends AppCompatActivity implements View.OnClickListener {

    private ImageButton btnRetour;
    private EditText etPrenom;
    private EditText etUrgence;
    private EditText etContactNom;
    private EditText etContactNumero;
    private TextInputLayout tilUrgence;
    private MaterialSwitch swModeStrict;
    private MaterialButton btnEnregistrer;
    private MaterialCardView carteProfil;
    private MaterialCardView carteUrgence;
    private MaterialCardView carteAnalyse;
    private PrefsManager prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_parametres);
        init();
        chargerValeurs();
        Animations.apparitionDecalee(carteProfil, carteUrgence, carteAnalyse, btnEnregistrer);
    }

    private void init() {
        btnRetour = findViewById(R.id.btnRetour);
        etPrenom = findViewById(R.id.etPrenom);
        etUrgence = findViewById(R.id.etUrgence);
        etContactNom = findViewById(R.id.etContactNom);
        etContactNumero = findViewById(R.id.etContactNumero);
        tilUrgence = findViewById(R.id.tilUrgence);
        swModeStrict = findViewById(R.id.swModeStrict);
        btnEnregistrer = findViewById(R.id.btnEnregistrer);
        carteProfil = findViewById(R.id.carteProfil);
        carteUrgence = findViewById(R.id.carteUrgence);
        carteAnalyse = findViewById(R.id.carteAnalyse);
        prefs = new PrefsManager(this);
        btnRetour.setOnClickListener(this);
        btnEnregistrer.setOnClickListener(this);
    }

    private void chargerValeurs() {
        etPrenom.setText(prefs.getPrenom());
        etUrgence.setText(prefs.getUrgenceNumero());
        etContactNom.setText(prefs.getContactNom());
        etContactNumero.setText(prefs.getContactNumero());
        swModeStrict.setChecked(prefs.isModeStrict());
    }

    @Override
    public void onClick(View v) {
        if (v == btnRetour) {
            finish();
        } else if (v == btnEnregistrer) {
            enregistrer();
        }
    }

    private void enregistrer() {
        String urgence = etUrgence.getText().toString().trim();
        if (urgence.isEmpty()) {
            tilUrgence.setError(getString(R.string.erreur_champ_vide));
            Animations.secouer(tilUrgence);
            return;
        }
        tilUrgence.setError(null);
        prefs.enregistrerProfil(
                etPrenom.getText().toString().trim(),
                urgence,
                etContactNom.getText().toString().trim(),
                etContactNumero.getText().toString().trim(),
                swModeStrict.isChecked());
        Toast.makeText(this, R.string.parametres_enregistres, Toast.LENGTH_SHORT).show();
        finish();
    }
}
