package com.example.allergiscan;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.example.allergiscan.data.Helper;
import com.example.allergiscan.model.Scan;
import com.example.allergiscan.util.Animations;
import com.example.allergiscan.util.PrefsManager;
import com.example.allergiscan.util.Verdicts;

public class MainActivity extends AppCompatActivity implements View.OnClickListener {

    private TextView tvBonjour;
    private TextView tvNbAllergenes;
    private TextView tvDernierVerdict;
    private LinearLayout layoutStats;
    private MaterialCardView carteScanner;
    private MaterialCardView cartePlats;
    private MaterialCardView carteAllergenes;
    private MaterialCardView carteHistorique;
    private MaterialButton btnUrgence;
    private ImageButton btnParametres;
    private Helper helper;
    private PrefsManager prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        init();
        Animations.apparitionDecalee(layoutStats, carteScanner, cartePlats, carteAllergenes, carteHistorique,
                btnUrgence);
    }

    private void init() {
        tvBonjour = findViewById(R.id.tvBonjour);
        tvNbAllergenes = findViewById(R.id.tvNbAllergenes);
        tvDernierVerdict = findViewById(R.id.tvDernierVerdict);
        layoutStats = findViewById(R.id.layoutStats);
        carteScanner = findViewById(R.id.carteScanner);
        cartePlats = findViewById(R.id.cartePlats);
        carteAllergenes = findViewById(R.id.carteAllergenes);
        carteHistorique = findViewById(R.id.carteHistorique);
        btnUrgence = findViewById(R.id.btnUrgence);
        btnParametres = findViewById(R.id.btnParametres);
        helper = new Helper(this);
        prefs = new PrefsManager(this);
        carteScanner.setOnClickListener(this);
        cartePlats.setOnClickListener(this);
        carteAllergenes.setOnClickListener(this);
        carteHistorique.setOnClickListener(this);
        btnUrgence.setOnClickListener(this);
        btnParametres.setOnClickListener(this);
        Animations.effetPression(carteScanner);
        Animations.effetPression(cartePlats);
        Animations.effetPression(carteAllergenes);
        Animations.effetPression(carteHistorique);
    }

    @Override
    protected void onResume() {
        super.onResume();
        afficherSalutation();
        afficherStatistiques();
    }

    private void afficherSalutation() {
        String prenom = prefs.getPrenom();
        if (prenom.isEmpty()) {
            tvBonjour.setText(R.string.bonjour);
        } else {
            tvBonjour.setText(getString(R.string.bonjour_prenom, prenom));
        }
    }

    private void afficherStatistiques() {
        tvNbAllergenes.setText(String.valueOf(helper.countAllergenes()));
        Scan dernier = helper.getLastScan();
        if (dernier == null) {
            tvDernierVerdict.setText(R.string.stat_aucun_scan);
            tvDernierVerdict.setTextColor(ContextCompat.getColor(this, R.color.colorTextMuted));
        } else {
            tvDernierVerdict.setText(Verdicts.titre(dernier.getResultat()));
            tvDernierVerdict.setTextColor(ContextCompat.getColor(this, Verdicts.couleur(dernier.getResultat())));
        }
    }

    @Override
    public void onClick(View v) {
        if (v == carteScanner) {
            startActivity(new Intent(this, ScanActivity.class));
        } else if (v == cartePlats) {
            startActivity(new Intent(this, PlatsActivity.class));
        } else if (v == carteAllergenes) {
            startActivity(new Intent(this, AllergenesActivity.class));
        } else if (v == carteHistorique) {
            startActivity(new Intent(this, HistoriqueActivity.class));
        } else if (v == btnParametres) {
            startActivity(new Intent(this, ParametresActivity.class));
        } else if (v == btnUrgence) {
            appelerUrgence();
        }
    }

    private void appelerUrgence() {
        Intent intent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + prefs.getUrgenceNumero()));
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.aucune_application, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        helper.close();
        super.onDestroy();
    }
}
