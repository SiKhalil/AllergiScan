package com.example.allergiscan;

import android.content.Intent;
import android.content.res.ColorStateList;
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

import com.example.allergiscan.data.Helper;
import com.example.allergiscan.util.AnalyseurAllergenes;
import com.example.allergiscan.util.Statistiques;
import com.example.allergiscan.util.Verdicts;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class HistoriqueActivity extends AppCompatActivity
        implements View.OnClickListener, AdapterView.OnItemClickListener {

    private ImageButton btnRetour;
    private ListView lvScans;
    private LinearLayout layoutVide;
    private LinearLayout layoutStats;
    private TextView tvNbSurs;
    private TextView tvNbAttention;
    private TextView tvNbDanger;
    private TextView tvAllergeneFrequent;
    private Helper helper;
    private SimpleCursorAdapter adapter;
    private SimpleDateFormat formatDate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_historique);
        init();
        creerAdapter();
    }

    private void init() {
        btnRetour = findViewById(R.id.btnRetour);
        lvScans = findViewById(R.id.lvScans);
        layoutVide = findViewById(R.id.layoutVide);
        layoutStats = findViewById(R.id.layoutStats);
        tvNbSurs = findViewById(R.id.tvNbSurs);
        tvNbAttention = findViewById(R.id.tvNbAttention);
        tvNbDanger = findViewById(R.id.tvNbDanger);
        tvAllergeneFrequent = findViewById(R.id.tvAllergeneFrequent);
        helper = new Helper(this);
        formatDate = new SimpleDateFormat(getString(R.string.format_date), Locale.FRANCE);
        lvScans.setEmptyView(layoutVide);
        btnRetour.setOnClickListener(this);
        lvScans.setOnItemClickListener(this);
    }

    private void creerAdapter() {
        String[] colonnes = {Helper.COL_RESULTAT, Helper.COL_PLAT, Helper.COL_DATE, Helper.COL_RESULTAT};
        int[] vues = {R.id.vPastille, R.id.tvPlat, R.id.tvDate, R.id.tvResultat};
        adapter = new SimpleCursorAdapter(this, R.layout.item_scan, null, colonnes, vues, 0);
        adapter.setViewBinder(new SimpleCursorAdapter.ViewBinder() {
            @Override
            public boolean setViewValue(View view, Cursor cursor, int columnIndex) {
                return lierVue(view, cursor, columnIndex);
            }
        });
        lvScans.setAdapter(adapter);
    }

    private boolean lierVue(View view, Cursor cursor, int columnIndex) {
        if (view.getId() == R.id.vPastille) {
            int couleur = ContextCompat.getColor(this, Verdicts.couleur(cursor.getInt(columnIndex)));
            view.setBackgroundTintList(ColorStateList.valueOf(couleur));
            return true;
        }
        if (view.getId() == R.id.tvResultat) {
            int verdict = cursor.getInt(columnIndex);
            TextView tvResultat = (TextView) view;
            tvResultat.setText(Verdicts.titre(verdict));
            tvResultat.setTextColor(ContextCompat.getColor(this, Verdicts.couleur(verdict)));
            return true;
        }
        if (view.getId() == R.id.tvDate) {
            ((TextView) view).setText(formatDate.format(new Date(cursor.getLong(columnIndex))));
            return true;
        }
        return false;
    }

    @Override
    protected void onResume() {
        super.onResume();
        adapter.changeCursor(helper.getAllScans());
        lvScans.scheduleLayoutAnimation();
        afficherStatistiques();
    }

    private void afficherStatistiques() {
        tvNbSurs.setText(String.valueOf(helper.countScansParResultat(AnalyseurAllergenes.SUR)));
        tvNbAttention.setText(String.valueOf(helper.countScansParResultat(AnalyseurAllergenes.ATTENTION)));
        tvNbDanger.setText(String.valueOf(helper.countScansParResultat(AnalyseurAllergenes.DANGER)));
        String frequent = Statistiques.allergeneLePlusFrequent(helper.getAllDetailsScans());
        if (frequent.isEmpty()) {
            tvAllergeneFrequent.setText(R.string.stat_aucun_allergene_frequent);
        } else {
            tvAllergeneFrequent.setText(getString(R.string.stat_allergene_frequent, frequent));
        }
        layoutStats.setVisibility(adapter.getCount() == 0 ? View.GONE : View.VISIBLE);
        tvAllergeneFrequent.setVisibility(adapter.getCount() == 0 ? View.GONE : View.VISIBLE);
    }

    @Override
    public void onClick(View v) {
        if (v == btnRetour) {
            finish();
        }
    }

    @Override
    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
        Intent intent = new Intent(this, DetailScanActivity.class);
        intent.putExtra("id", (int) id);
        startActivity(intent);
    }

    @Override
    protected void onDestroy() {
        adapter.changeCursor(null);
        helper.close();
        super.onDestroy();
    }
}
