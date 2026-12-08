package com.example.allergiscan;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.example.allergiscan.data.Helper;
import com.example.allergiscan.model.Scan;
import com.example.allergiscan.util.Animations;
import com.example.allergiscan.util.Verdicts;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class DetailScanActivity extends AppCompatActivity implements View.OnClickListener {

    private ImageButton btnRetour;
    private MaterialCardView carteVerdict;
    private MaterialCardView carteInfos;
    private LinearLayout layoutBoutons;
    private ImageView ivVerdict;
    private TextView tvVerdict;
    private TextView tvPlat;
    private TextView tvSource;
    private TextView tvDate;
    private TextView tvDetails;
    private MaterialButton btnPartager;
    private MaterialButton btnSupprimer;
    private Helper helper;
    private Scan scan;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail_scan);
        init();
        scan = helper.getOneScan(getIntent().getIntExtra("id", -1));
        if (scan == null) {
            finish();
            return;
        }
        afficherScan();
        Animations.apparitionDecalee(carteVerdict, carteInfos, layoutBoutons);
    }

    private void init() {
        btnRetour = findViewById(R.id.btnRetour);
        carteVerdict = findViewById(R.id.carteVerdict);
        carteInfos = findViewById(R.id.carteInfos);
        layoutBoutons = findViewById(R.id.layoutBoutons);
        ivVerdict = findViewById(R.id.ivVerdict);
        tvVerdict = findViewById(R.id.tvVerdict);
        tvPlat = findViewById(R.id.tvPlat);
        tvSource = findViewById(R.id.tvSource);
        tvDate = findViewById(R.id.tvDate);
        tvDetails = findViewById(R.id.tvDetails);
        btnPartager = findViewById(R.id.btnPartager);
        btnSupprimer = findViewById(R.id.btnSupprimer);
        helper = new Helper(this);
        btnRetour.setOnClickListener(this);
        btnPartager.setOnClickListener(this);
        btnSupprimer.setOnClickListener(this);
    }

    private void afficherScan() {
        int verdict = scan.getResultat();
        int couleur = ContextCompat.getColor(this, Verdicts.couleur(verdict));
        carteVerdict.setCardBackgroundColor(ContextCompat.getColor(this, Verdicts.couleurClaire(verdict)));
        ivVerdict.setImageResource(Verdicts.icone(verdict));
        ivVerdict.setColorFilter(couleur);
        tvVerdict.setText(Verdicts.titre(verdict));
        tvVerdict.setTextColor(couleur);
        tvPlat.setText(scan.getPlat());
        tvSource.setText(scan.getSource());
        tvDate.setText(dateFormatee());
        tvDetails.setText(scan.getDetails());
    }

    private String dateFormatee() {
        SimpleDateFormat format = new SimpleDateFormat(getString(R.string.format_date), Locale.FRANCE);
        return format.format(new Date(scan.getDateMs()));
    }

    @Override
    public void onClick(View v) {
        if (v == btnRetour) {
            finish();
        } else if (v == btnPartager) {
            partager();
        } else if (v == btnSupprimer) {
            confirmerSuppression();
        }
    }

    private void partager() {
        String texte = getString(R.string.partage_texte, scan.getPlat(),
                getString(Verdicts.titre(scan.getResultat())), scan.getSource(), scan.getDetails());
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_TEXT, texte);
        startActivity(Intent.createChooser(intent, getString(R.string.partager_via)));
    }

    private void confirmerSuppression() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.confirmer_suppression_titre)
                .setMessage(R.string.confirmer_suppression_message)
                .setNegativeButton(R.string.annuler, null)
                .setPositiveButton(R.string.supprimer, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        helper.deleteScan(scan.getId());
                        Toast.makeText(DetailScanActivity.this, R.string.scan_supprime,
                                Toast.LENGTH_SHORT).show();
                        finish();
                    }
                })
                .show();
    }

    @Override
    protected void onDestroy() {
        helper.close();
        super.onDestroy();
    }
}
