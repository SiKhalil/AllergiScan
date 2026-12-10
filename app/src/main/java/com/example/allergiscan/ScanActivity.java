package com.example.allergiscan;

import android.content.ActivityNotFoundException;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import android.text.InputType;

import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputLayout;
import com.google.mlkit.vision.barcode.common.Barcode;
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions;
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.Text;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;
import com.example.allergiscan.data.Helper;
import com.example.allergiscan.model.Allergene;
import com.example.allergiscan.model.Plat;
import com.example.allergiscan.model.Scan;
import com.example.allergiscan.util.Alternatives;
import com.example.allergiscan.util.AnalyseurAllergenes;
import com.example.allergiscan.util.Animations;
import com.example.allergiscan.util.OpenFoodFacts;
import com.example.allergiscan.util.PrefsManager;
import com.example.allergiscan.util.TexteEtiquette;
import com.example.allergiscan.util.Verdicts;

import org.json.JSONException;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ScanActivity extends AppCompatActivity implements View.OnClickListener {

    private ImageButton btnRetour;
    private ScrollView scrollScan;
    private TextInputLayout tilPlat;
    private TextInputLayout tilIngredients;
    private EditText etPlat;
    private EditText etIngredients;
    private RadioGroup rgSource;
    private MaterialButton btnAnalyser;
    private MaterialCardView carteFormulaire;
    private MaterialCardView carteResultat;
    private ImageView ivVerdict;
    private TextView tvVerdictTitre;
    private TextView tvVerdictMessage;
    private TextView tvProblemes;
    private MaterialButton btnEnregistrer;
    private MaterialButton btnPartager;
    private MaterialButton btnPrevenir;
    private MaterialButton btnCodeBarres;
    private MaterialButton btnPhoto;
    private TextView tvAlternatives;
    private ActivityResultLauncher<Uri> appareilPhoto;
    private ActivityResultLauncher<String> galerie;
    private TextRecognizer lecteurTexte;
    private List<Allergene> mesAllergenes;
    private Helper helper;
    private PrefsManager prefs;
    private AnalyseurAllergenes analyseur;
    private AnalyseurAllergenes.Resultat resultat;
    private String platAnalyse;
    private String sourceAnalysee;
    private boolean scanEnregistre;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scan);
        init();
        restaurerSource();
        Animations.apparitionDecalee(carteFormulaire);
        chargerPlatDuCatalogue();
    }

    private void chargerPlatDuCatalogue() {
        int platId = getIntent().getIntExtra("platId", -1);
        if (platId == -1) {
            return;
        }
        Plat plat = helper.getOnePlat(platId);
        if (plat != null) {
            etPlat.setText(plat.getNom());
            etIngredients.setText(plat.getIngredients());
            Toast.makeText(this, R.string.plat_charge, Toast.LENGTH_LONG).show();
        }
    }

    private void init() {
        btnRetour = findViewById(R.id.btnRetour);
        scrollScan = findViewById(R.id.scrollScan);
        tilPlat = findViewById(R.id.tilPlat);
        tilIngredients = findViewById(R.id.tilIngredients);
        etPlat = findViewById(R.id.etPlat);
        etIngredients = findViewById(R.id.etIngredients);
        rgSource = findViewById(R.id.rgSource);
        btnAnalyser = findViewById(R.id.btnAnalyser);
        carteFormulaire = findViewById(R.id.carteFormulaire);
        carteResultat = findViewById(R.id.carteResultat);
        ivVerdict = findViewById(R.id.ivVerdict);
        tvVerdictTitre = findViewById(R.id.tvVerdictTitre);
        tvVerdictMessage = findViewById(R.id.tvVerdictMessage);
        tvProblemes = findViewById(R.id.tvProblemes);
        btnEnregistrer = findViewById(R.id.btnEnregistrer);
        btnPartager = findViewById(R.id.btnPartager);
        btnPrevenir = findViewById(R.id.btnPrevenir);
        btnCodeBarres = findViewById(R.id.btnCodeBarres);
        btnPhoto = findViewById(R.id.btnPhoto);
        tvAlternatives = findViewById(R.id.tvAlternatives);
        lecteurTexte = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);
        creerLanceurs();
        helper = new Helper(this);
        prefs = new PrefsManager(this);
        analyseur = new AnalyseurAllergenes();
        btnRetour.setOnClickListener(this);
        btnAnalyser.setOnClickListener(this);
        btnEnregistrer.setOnClickListener(this);
        btnPartager.setOnClickListener(this);
        btnPrevenir.setOnClickListener(this);
        btnCodeBarres.setOnClickListener(this);
        btnPhoto.setOnClickListener(this);
    }

    private void restaurerSource() {
        int index = prefs.getDerniereSource();
        if (index >= 0 && index < rgSource.getChildCount()) {
            ((RadioButton) rgSource.getChildAt(index)).setChecked(true);
        }
    }

    @Override
    public void onClick(View v) {
        if (v == btnRetour) {
            finish();
        } else if (v == btnAnalyser) {
            analyser();
        } else if (v == btnEnregistrer) {
            enregistrer();
        } else if (v == btnPartager) {
            partager();
        } else if (v == btnPrevenir) {
            prevenirProche();
        } else if (v == btnCodeBarres) {
            choisirCodeBarres();
        } else if (v == btnPhoto) {
            choisirPhoto();
        }
    }

    private void analyser() {
        String plat = etPlat.getText().toString().trim();
        String ingredients = etIngredients.getText().toString().trim();
        if (!champsValides(plat, ingredients)) {
            return;
        }
        mesAllergenes = helper.getListeAllergenes();
        if (mesAllergenes.isEmpty()) {
            proposerAjoutAllergenes();
            return;
        }
        RadioButton boutonCoche = findViewById(rgSource.getCheckedRadioButtonId());
        prefs.enregistrerDerniereSource(rgSource.indexOfChild(boutonCoche));
        platAnalyse = plat;
        sourceAnalysee = boutonCoche.getText().toString();
        resultat = analyseur.analyser(ingredients, mesAllergenes, prefs.isModeStrict());
        scanEnregistre = false;
        afficherResultat();
    }

    private boolean champsValides(String plat, String ingredients) {
        boolean valide = true;
        tilPlat.setError(null);
        tilIngredients.setError(null);
        if (plat.isEmpty()) {
            tilPlat.setError(getString(R.string.erreur_champ_vide));
            Animations.secouer(tilPlat);
            valide = false;
        }
        if (ingredients.isEmpty()) {
            tilIngredients.setError(getString(R.string.erreur_champ_vide));
            Animations.secouer(tilIngredients);
            valide = false;
        }
        return valide;
    }

    private void proposerAjoutAllergenes() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.aucun_allergene_titre)
                .setMessage(R.string.aucun_allergene_message)
                .setNegativeButton(R.string.annuler, null)
                .setPositiveButton(R.string.ajouter_allergenes, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        startActivity(new Intent(ScanActivity.this, AllergenesActivity.class));
                    }
                })
                .show();
    }

    private void afficherResultat() {
        int verdict = resultat.getVerdict();
        int couleur = ContextCompat.getColor(this, Verdicts.couleur(verdict));
        ivVerdict.setImageResource(Verdicts.icone(verdict));
        ivVerdict.setColorFilter(couleur);
        tvVerdictTitre.setText(Verdicts.titre(verdict));
        tvVerdictTitre.setTextColor(couleur);
        tvVerdictMessage.setText(Verdicts.message(verdict));
        String problemes = texteProblemes();
        tvProblemes.setText(problemes);
        tvProblemes.setVisibility(problemes.isEmpty() ? View.GONE : View.VISIBLE);
        String alternatives = texteAlternatives();
        tvAlternatives.setText(alternatives);
        tvAlternatives.setVisibility(alternatives.isEmpty() ? View.GONE : View.VISIBLE);
        btnPrevenir.setVisibility(verdict == AnalyseurAllergenes.DANGER ? View.VISIBLE : View.GONE);
        carteResultat.setVisibility(View.VISIBLE);
        Animations.apparitionPop(carteResultat);
        Animations.transitionCouleur(carteResultat, ContextCompat.getColor(this, R.color.colorSurface),
                ContextCompat.getColor(this, Verdicts.couleurClaire(verdict)));
        Animations.rebond(ivVerdict);
        scrollScan.post(new Runnable() {
            @Override
            public void run() {
                View conteneur = (View) carteResultat.getParent();
                scrollScan.smoothScrollTo(0, conteneur.getTop() + carteResultat.getTop());
            }
        });
    }

    private String texteProblemes() {
        StringBuilder texte = new StringBuilder();
        for (AnalyseurAllergenes.Correspondance c : resultat.getCorrespondances()) {
            if (texte.length() > 0) {
                texte.append("\n");
            }
            texte.append("• ").append(c.getIngredient()).append(" → ").append(c.getAllergene())
                    .append(" (").append(getString(Verdicts.libelleGravite(c.getGravite()))).append(")");
        }
        return texte.toString();
    }

    private String allergenesDetectes() {
        List<String> noms = new ArrayList<>();
        for (AnalyseurAllergenes.Correspondance c : resultat.getCorrespondances()) {
            if (!noms.contains(c.getAllergene())) {
                noms.add(c.getAllergene());
            }
        }
        return TextUtils.join(", ", noms);
    }

    private void enregistrer() {
        if (scanEnregistre) {
            Toast.makeText(this, R.string.scan_deja_enregistre, Toast.LENGTH_SHORT).show();
            return;
        }
        String details = texteProblemes();
        if (details.isEmpty()) {
            details = getString(R.string.aucun_risque);
        }
        helper.insertScan(new Scan(platAnalyse, sourceAnalysee, resultat.getVerdict(), details,
                System.currentTimeMillis()));
        scanEnregistre = true;
        Toast.makeText(this, R.string.scan_enregistre, Toast.LENGTH_SHORT).show();
    }

    private void partager() {
        String details = texteProblemes();
        if (details.isEmpty()) {
            details = getString(R.string.aucun_risque);
        }
        String texte = getString(R.string.partage_texte, platAnalyse,
                getString(Verdicts.titre(resultat.getVerdict())), sourceAnalysee, details);
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_TEXT, texte);
        startActivity(Intent.createChooser(intent, getString(R.string.partager_via)));
    }

    private void prevenirProche() {
        String numero = prefs.getContactNumero();
        if (numero.isEmpty()) {
            Toast.makeText(this, R.string.contact_manquant, Toast.LENGTH_LONG).show();
            startActivity(new Intent(this, ParametresActivity.class));
            return;
        }
        Intent intent = new Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:" + numero));
        intent.putExtra("sms_body", getString(R.string.sms_texte, platAnalyse, allergenesDetectes()));
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.aucune_application, Toast.LENGTH_SHORT).show();
        }
    }

    private String texteAlternatives() {
        String[] noms = getResources().getStringArray(R.array.suggestions_noms);
        String[] propositions = getResources().getStringArray(R.array.alternatives);
        List<String> traites = new ArrayList<>();
        StringBuilder texte = new StringBuilder();
        for (AnalyseurAllergenes.Correspondance c : resultat.getCorrespondances()) {
            int index = Alternatives.indexDe(c.getAllergene(), noms);
            if (index == -1 || traites.contains(c.getAllergene())) {
                continue;
            }
            traites.add(c.getAllergene());
            List<String> sures = Alternatives.sansRisque(propositions[index], mesAllergenes);
            if (!sures.isEmpty()) {
                texte.append("\n").append(getString(R.string.alternative_ligne, c.getAllergene(),
                        TextUtils.join(", ", sures)));
            }
        }
        if (texte.length() == 0) {
            return "";
        }
        return getString(R.string.alternatives_titre) + texte;
    }

    private void choisirCodeBarres() {
        String[] choix = {getString(R.string.code_barres_camera), getString(R.string.code_barres_saisie)};
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.code_barres_titre)
                .setItems(choix, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        if (which == 0) {
                            scannerCodeBarres();
                        } else {
                            saisirCodeBarres();
                        }
                    }
                })
                .show();
    }

    private void scannerCodeBarres() {
        GmsBarcodeScannerOptions options = new GmsBarcodeScannerOptions.Builder()
                .setBarcodeFormats(Barcode.FORMAT_EAN_13, Barcode.FORMAT_EAN_8,
                        Barcode.FORMAT_UPC_A, Barcode.FORMAT_UPC_E)
                .build();
        GmsBarcodeScanning.getClient(this, options).startScan()
                .addOnSuccessListener(new OnSuccessListener<Barcode>() {
                    @Override
                    public void onSuccess(Barcode code) {
                        chercherProduit(code.getRawValue());
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(Exception e) {
                        Toast.makeText(ScanActivity.this, R.string.erreur_scanner, Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void saisirCodeBarres() {
        final EditText etCode = new EditText(this);
        etCode.setInputType(InputType.TYPE_CLASS_NUMBER);
        etCode.setHint(R.string.hint_code);
        FrameLayout conteneur = new FrameLayout(this);
        int marge = (int) (24 * getResources().getDisplayMetrics().density);
        conteneur.setPadding(marge, 0, marge, 0);
        conteneur.addView(etCode);
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.code_barres_titre)
                .setView(conteneur)
                .setNegativeButton(R.string.annuler, null)
                .setPositiveButton(R.string.rechercher, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        String code = etCode.getText().toString().trim();
                        if (!code.isEmpty()) {
                            chercherProduit(code);
                        }
                    }
                })
                .show();
    }

    private void chercherProduit(final String code) {
        Toast.makeText(this, R.string.recherche_en_cours, Toast.LENGTH_SHORT).show();
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    final OpenFoodFacts.Produit produit = OpenFoodFacts.chercher(code);
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            afficherProduit(produit);
                        }
                    });
                } catch (IOException | JSONException e) {
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            Toast.makeText(ScanActivity.this, R.string.erreur_reseau, Toast.LENGTH_LONG).show();
                        }
                    });
                }
            }
        }).start();
    }

    private void afficherProduit(OpenFoodFacts.Produit produit) {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        if (produit == null) {
            Toast.makeText(this, R.string.produit_introuvable, Toast.LENGTH_LONG).show();
            return;
        }
        remplirFormulaire(produit.getNom(), produit.getIngredients());
        int message = produit.getIngredients().isEmpty() ? R.string.produit_sans_ingredients : R.string.plat_charge;
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }

    private void remplirFormulaire(String plat, String ingredients) {
        etPlat.setText(plat);
        etIngredients.setText(ingredients);
        tilPlat.setError(null);
        tilIngredients.setError(null);
        ((RadioButton) findViewById(R.id.rbEmballe)).setChecked(true);
        carteResultat.setVisibility(View.GONE);
    }

    private void creerLanceurs() {
        appareilPhoto = registerForActivityResult(new ActivityResultContracts.TakePicture(),
                new ActivityResultCallback<Boolean>() {
                    @Override
                    public void onActivityResult(Boolean reussi) {
                        if (reussi) {
                            lireEtiquette(uriPhoto());
                        }
                    }
                });
        galerie = registerForActivityResult(new ActivityResultContracts.GetContent(),
                new ActivityResultCallback<Uri>() {
                    @Override
                    public void onActivityResult(Uri image) {
                        if (image != null) {
                            lireEtiquette(image);
                        }
                    }
                });
    }

    private Uri uriPhoto() {
        File fichier = new File(getCacheDir(), "etiquette.jpg");
        return FileProvider.getUriForFile(this, getPackageName() + ".photos", fichier);
    }

    private void choisirPhoto() {
        String[] choix = {getString(R.string.photo_camera), getString(R.string.photo_galerie)};
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.photo_titre)
                .setItems(choix, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        try {
                            if (which == 0) {
                                appareilPhoto.launch(uriPhoto());
                            } else {
                                galerie.launch("image/*");
                            }
                        } catch (ActivityNotFoundException e) {
                            Toast.makeText(ScanActivity.this, R.string.aucune_application, Toast.LENGTH_SHORT)
                                    .show();
                        }
                    }
                })
                .show();
    }

    private void lireEtiquette(Uri image) {
        Toast.makeText(this, R.string.lecture_en_cours, Toast.LENGTH_SHORT).show();
        try {
            lecteurTexte.process(InputImage.fromFilePath(this, image))
                    .addOnSuccessListener(this, new OnSuccessListener<Text>() {
                        @Override
                        public void onSuccess(Text texte) {
                            afficherEtiquette(TexteEtiquette.nettoyer(texte.getText()));
                        }
                    })
                    .addOnFailureListener(this, new OnFailureListener() {
                        @Override
                        public void onFailure(Exception e) {
                            Toast.makeText(ScanActivity.this, R.string.texte_introuvable, Toast.LENGTH_LONG)
                                    .show();
                        }
                    });
        } catch (IOException e) {
            Toast.makeText(this, R.string.texte_introuvable, Toast.LENGTH_LONG).show();
        }
    }

    private void afficherEtiquette(String ingredients) {
        if (ingredients.isEmpty()) {
            Toast.makeText(this, R.string.texte_introuvable, Toast.LENGTH_LONG).show();
            return;
        }
        remplirFormulaire(etPlat.getText().toString(), ingredients);
        Toast.makeText(this, R.string.plat_charge, Toast.LENGTH_LONG).show();
    }

    @Override
    protected void onDestroy() {
        lecteurTexte.close();
        helper.close();
        super.onDestroy();
    }
}
