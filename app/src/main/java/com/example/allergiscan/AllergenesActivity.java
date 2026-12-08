package com.example.allergiscan;

import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.SimpleCursorAdapter;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.example.allergiscan.data.Helper;
import com.example.allergiscan.model.Allergene;
import com.example.allergiscan.util.AnalyseurAllergenes;
import com.example.allergiscan.util.Verdicts;

public class AllergenesActivity extends AppCompatActivity
        implements View.OnClickListener, AdapterView.OnItemClickListener {

    private ImageButton btnRetour;
    private TextView tvCompte;
    private ListView lvAllergenes;
    private LinearLayout layoutVide;
    private FloatingActionButton fabAjouter;
    private Helper helper;
    private SimpleCursorAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_allergenes);
        init();
        creerAdapter();
    }

    private void init() {
        btnRetour = findViewById(R.id.btnRetour);
        tvCompte = findViewById(R.id.tvCompte);
        lvAllergenes = findViewById(R.id.lvAllergenes);
        layoutVide = findViewById(R.id.layoutVide);
        fabAjouter = findViewById(R.id.fabAjouter);
        helper = new Helper(this);
        lvAllergenes.setEmptyView(layoutVide);
        btnRetour.setOnClickListener(this);
        fabAjouter.setOnClickListener(this);
        lvAllergenes.setOnItemClickListener(this);
    }

    private void creerAdapter() {
        String[] colonnes = {Helper.COL_NOM, Helper.COL_SYNONYMES, Helper.COL_GRAVITE};
        int[] vues = {R.id.tvNom, R.id.tvSynonymes, R.id.tvGravite};
        adapter = new SimpleCursorAdapter(this, R.layout.item_allergene, null, colonnes, vues, 0);
        adapter.setViewBinder(new SimpleCursorAdapter.ViewBinder() {
            @Override
            public boolean setViewValue(View view, Cursor cursor, int columnIndex) {
                return lierVue(view, cursor, columnIndex);
            }
        });
        lvAllergenes.setAdapter(adapter);
    }

    private boolean lierVue(View view, Cursor cursor, int columnIndex) {
        if (view.getId() == R.id.tvGravite) {
            int gravite = cursor.getInt(columnIndex);
            TextView tvGravite = (TextView) view;
            tvGravite.setText(Verdicts.libelleGravite(gravite));
            tvGravite.setTextColor(ContextCompat.getColor(this, Verdicts.couleurGravite(gravite)));
            return true;
        }
        if (view.getId() == R.id.tvSynonymes) {
            String synonymes = cursor.getString(columnIndex);
            boolean vide = synonymes == null || synonymes.trim().isEmpty();
            ((TextView) view).setText(vide ? getString(R.string.aucun_synonyme) : synonymes);
            return true;
        }
        return false;
    }

    @Override
    protected void onResume() {
        super.onResume();
        adapter.changeCursor(helper.getAllAllergenes());
        tvCompte.setText(getString(R.string.allergenes_compte, adapter.getCount()));
        lvAllergenes.scheduleLayoutAnimation();
    }

    @Override
    public void onClick(View v) {
        if (v == btnRetour) {
            finish();
        } else if (v == fabAjouter) {
            startActivity(new Intent(this, AllergeneFormActivity.class));
        }
    }

    @Override
    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
        Allergene allergene = helper.getOneAllergene((int) id);
        int index = indexFiche(allergene.getNom());
        if (index == -1) {
            ouvrirFormulaire(allergene.getId());
        } else {
            afficherFiche(allergene, index);
        }
    }

    private int indexFiche(String nom) {
        String[] noms = getResources().getStringArray(R.array.suggestions_noms);
        String nomNormalise = AnalyseurAllergenes.normaliser(nom);
        for (int i = 0; i < noms.length; i++) {
            if (AnalyseurAllergenes.normaliser(noms[i]).equals(nomNormalise)) {
                return i;
            }
        }
        return -1;
    }

    private void afficherFiche(final Allergene allergene, int index) {
        View vue = getLayoutInflater().inflate(R.layout.dialog_fiche_allergene, null);
        TextView tvSources = vue.findViewById(R.id.tvFicheSources);
        TextView tvSymptomes = vue.findViewById(R.id.tvFicheSymptomes);
        TextView tvConseils = vue.findViewById(R.id.tvFicheConseils);
        tvSources.setText(getResources().getStringArray(R.array.suggestions_synonymes)[index]);
        tvSymptomes.setText(getResources().getStringArray(R.array.fiches_symptomes)[index]);
        tvConseils.setText(getResources().getStringArray(R.array.fiches_conseils)[index]);
        new MaterialAlertDialogBuilder(this)
                .setTitle(allergene.getNom())
                .setView(vue)
                .setNegativeButton(R.string.fermer, null)
                .setPositiveButton(R.string.modifier, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        ouvrirFormulaire(allergene.getId());
                    }
                })
                .show();
    }

    private void ouvrirFormulaire(int id) {
        Intent intent = new Intent(this, AllergeneFormActivity.class);
        intent.putExtra("id", id);
        startActivity(intent);
    }

    @Override
    protected void onDestroy() {
        adapter.changeCursor(null);
        helper.close();
        super.onDestroy();
    }
}
