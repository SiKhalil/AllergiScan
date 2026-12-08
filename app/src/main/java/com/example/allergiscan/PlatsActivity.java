package com.example.allergiscan;

import android.content.Intent;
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

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.example.allergiscan.data.Helper;

import java.util.List;

public class PlatsActivity extends AppCompatActivity
        implements View.OnClickListener, AdapterView.OnItemClickListener, TextWatcher,
        ChipGroup.OnCheckedStateChangeListener {

    private ImageButton btnRetour;
    private EditText etRecherche;
    private ChipGroup cgCategories;
    private Chip chipTous;
    private ListView lvPlats;
    private LinearLayout layoutVide;
    private Helper helper;
    private SimpleCursorAdapter adapter;
    private String categorie = "";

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
        cgCategories = findViewById(R.id.cgCategories);
        chipTous = findViewById(R.id.chipTous);
        lvPlats = findViewById(R.id.lvPlats);
        layoutVide = findViewById(R.id.layoutVide);
        helper = new Helper(this);
        lvPlats.setEmptyView(layoutVide);
        btnRetour.setOnClickListener(this);
        lvPlats.setOnItemClickListener(this);
        etRecherche.addTextChangedListener(this);
        cgCategories.setOnCheckedStateChangeListener(this);
    }

    private void creerAdapter() {
        String[] colonnes = {Helper.COL_CATEGORIE, Helper.COL_NOM, Helper.COL_INGREDIENTS};
        int[] vues = {R.id.tvCategorie, R.id.tvNom, R.id.tvIngredients};
        adapter = new SimpleCursorAdapter(this, R.layout.item_plat, null, colonnes, vues, 0);
        lvPlats.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        rafraichirListe();
        lvPlats.scheduleLayoutAnimation();
    }

    private void rafraichirListe() {
        adapter.changeCursor(helper.rechercherPlats(etRecherche.getText().toString().trim(), categorie));
    }

    @Override
    public void onCheckedChanged(@NonNull ChipGroup group, @NonNull List<Integer> checkedIds) {
        Chip chip = findViewById(group.getCheckedChipId());
        categorie = (chip == null || chip == chipTous) ? "" : chip.getText().toString();
        rafraichirListe();
        lvPlats.scheduleLayoutAnimation();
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
