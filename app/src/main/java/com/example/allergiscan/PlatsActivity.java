package com.example.allergiscan;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.database.Cursor;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.SimpleCursorAdapter;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.allergiscan.data.Helper;
import com.example.allergiscan.model.Allergene;
import com.example.allergiscan.util.AnalyseurAllergenes;
import com.example.allergiscan.util.PrefsManager;
import com.example.allergiscan.util.Verdicts;

import java.util.List;

public class PlatsActivity extends AppCompatActivity
        implements View.OnClickListener, AdapterView.OnItemClickListener, TextWatcher {

    private ImageButton btnRetour;
    private EditText etRecherche;
    private TextView tvAvertissement;
    private ListView lvPlats;
    private LinearLayout layoutVide;
    private Helper helper;
    private PrefsManager prefs;
    private AnalyseurAllergenes analyseur;
    private SimpleCursorAdapter adapter;
    private List<Allergene> allergenes;
    private boolean modeStrict;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_plats);
        init();
        creerAdapter();
    }

    private void init() {
        btnRetour = findViewById(R.id.btnRetour);
        etRecherche = findViewById(R.id.etRecherche);
        tvAvertissement = findViewById(R.id.tvAvertissement);
        lvPlats = findViewById(R.id.lvPlats);
        layoutVide = findViewById(R.id.layoutVide);
        helper = new Helper(this);
        prefs = new PrefsManager(this);
        analyseur = new AnalyseurAllergenes();
        lvPlats.setEmptyView(layoutVide);
        btnRetour.setOnClickListener(this);
        lvPlats.setOnItemClickListener(this);
        etRecherche.addTextChangedListener(this);
    }

    private void creerAdapter() {
        String[] colonnes = {Helper.COL_INGREDIENTS, Helper.COL_CATEGORIE, Helper.COL_NOM,
                Helper.COL_INGREDIENTS, Helper.COL_INGREDIENTS};
        int[] vues = {R.id.vPastille, R.id.tvCategorie, R.id.tvNom, R.id.tvIngredients, R.id.tvVerdict};
        adapter = new SimpleCursorAdapter(this, R.layout.item_plat, null, colonnes, vues, 0);
        adapter.setViewBinder(new SimpleCursorAdapter.ViewBinder() {
            @Override
            public boolean setViewValue(View view, Cursor cursor, int columnIndex) {
                return lierVue(view, cursor, columnIndex);
            }
        });
        lvPlats.setAdapter(adapter);
    }

    private boolean lierVue(View view, Cursor cursor, int columnIndex) {
        if (view.getId() == R.id.vPastille) {
            int couleur = R.color.colorTextMuted;
            if (!allergenes.isEmpty()) {
                couleur = Verdicts.couleur(verdictPour(cursor.getString(columnIndex)));
            }
            view.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this, couleur)));
            return true;
        }
        if (view.getId() == R.id.tvVerdict) {
            TextView tvVerdict = (TextView) view;
            if (allergenes.isEmpty()) {
                tvVerdict.setVisibility(View.GONE);
                return true;
            }
            int verdict = verdictPour(cursor.getString(columnIndex));
            tvVerdict.setVisibility(View.VISIBLE);
            tvVerdict.setText(Verdicts.titre(verdict));
            tvVerdict.setTextColor(ContextCompat.getColor(this, Verdicts.couleur(verdict)));
            return true;
        }
        return false;
    }

    private int verdictPour(String ingredients) {
        return analyseur.analyser(ingredients, allergenes, modeStrict).getVerdict();
    }

    @Override
    protected void onResume() {
        super.onResume();
        allergenes = helper.getListeAllergenes();
        modeStrict = prefs.isModeStrict();
        tvAvertissement.setVisibility(allergenes.isEmpty() ? View.VISIBLE : View.GONE);
        rafraichirListe();
        lvPlats.scheduleLayoutAnimation();
    }

    private void rafraichirListe() {
        adapter.changeCursor(helper.rechercherPlats(etRecherche.getText().toString().trim()));
    }

    @Override
    public void onClick(View v) {
        if (v == btnRetour) {
            finish();
        }
    }

    @Override
    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
        Intent intent = new Intent(this, ScanActivity.class);
        intent.putExtra("platId", (int) id);
        startActivity(intent);
    }

    @Override
    public void beforeTextChanged(CharSequence s, int start, int count, int after) {
    }

    @Override
    public void onTextChanged(CharSequence s, int start, int before, int count) {
    }

    @Override
    public void afterTextChanged(Editable s) {
        rafraichirListe();
    }

    @Override
    protected void onDestroy() {
        adapter.changeCursor(null);
        helper.close();
        super.onDestroy();
    }
}
