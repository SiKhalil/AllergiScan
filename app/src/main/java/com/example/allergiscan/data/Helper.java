package com.example.allergiscan.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.allergiscan.model.Allergene;
import com.example.allergiscan.model.Scan;
import com.example.allergiscan.util.AnalyseurAllergenes;

import java.util.ArrayList;
import java.util.List;

public class Helper extends SQLiteOpenHelper {

    private static final String NOM_BASE = "allergiScan";
    private static final int VERSION = 1;

    public static final String TABLE_ALLERGENE = "allergene";
    public static final String TABLE_SCAN = "scan";
    public static final String COL_ID = "_id";
    public static final String COL_NOM = "nom";
    public static final String COL_GRAVITE = "gravite";
    public static final String COL_SYNONYMES = "synonymes";
    public static final String COL_PLAT = "plat";
    public static final String COL_SOURCE = "source";
    public static final String COL_RESULTAT = "resultat";
    public static final String COL_DETAILS = "details";
    public static final String COL_DATE = "date_ms";

    public Helper(Context context) {
        super(context, NOM_BASE, null, VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_ALLERGENE + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_NOM + " TEXT, "
                + COL_GRAVITE + " INTEGER, "
                + COL_SYNONYMES + " TEXT)");
        db.execSQL("CREATE TABLE " + TABLE_SCAN + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_PLAT + " TEXT, "
                + COL_SOURCE + " TEXT, "
                + COL_RESULTAT + " INTEGER, "
                + COL_DETAILS + " TEXT, "
                + COL_DATE + " INTEGER)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ALLERGENE);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SCAN);
        onCreate(db);
    }

    public long insertAllergene(Allergene allergene) {
        return getWritableDatabase().insert(TABLE_ALLERGENE, null, valeursAllergene(allergene));
    }

    public int updateAllergene(Allergene allergene) {
        return getWritableDatabase().update(TABLE_ALLERGENE, valeursAllergene(allergene),
                COL_ID + " = ?", new String[]{String.valueOf(allergene.getId())});
    }

    public int deleteAllergene(int id) {
        return getWritableDatabase().delete(TABLE_ALLERGENE, COL_ID + " = ?",
                new String[]{String.valueOf(id)});
    }

    public Cursor getAllAllergenes() {
        return getReadableDatabase().rawQuery("SELECT * FROM " + TABLE_ALLERGENE
                + " ORDER BY " + COL_GRAVITE + " DESC, " + COL_NOM + " ASC", null);
    }

    public Allergene getOneAllergene(int id) {
        Cursor cursor = getReadableDatabase().query(TABLE_ALLERGENE, null, COL_ID + " = ?",
                new String[]{String.valueOf(id)}, null, null, null);
        Allergene allergene = null;
        if (cursor.moveToFirst()) {
            allergene = lireAllergene(cursor);
        }
        cursor.close();
        return allergene;
    }

    public List<Allergene> getListeAllergenes() {
        List<Allergene> liste = new ArrayList<>();
        Cursor cursor = getAllAllergenes();
        while (cursor.moveToNext()) {
            liste.add(lireAllergene(cursor));
        }
        cursor.close();
        return liste;
    }

    public boolean existeDeja(String nom, int idExclu) {
        String nomNormalise = AnalyseurAllergenes.normaliser(nom);
        for (Allergene allergene : getListeAllergenes()) {
            boolean memeNom = AnalyseurAllergenes.normaliser(allergene.getNom()).equals(nomNormalise);
            if (memeNom && allergene.getId() != idExclu) {
                return true;
            }
        }
        return false;
    }

    public int countAllergenes() {
        Cursor cursor = getReadableDatabase().rawQuery("SELECT COUNT(*) FROM " + TABLE_ALLERGENE, null);
        int total = 0;
        if (cursor.moveToFirst()) {
            total = cursor.getInt(0);
        }
        cursor.close();
        return total;
    }

    public long insertScan(Scan scan) {
        ContentValues valeurs = new ContentValues();
        valeurs.put(COL_PLAT, scan.getPlat());
        valeurs.put(COL_SOURCE, scan.getSource());
        valeurs.put(COL_RESULTAT, scan.getResultat());
        valeurs.put(COL_DETAILS, scan.getDetails());
        valeurs.put(COL_DATE, scan.getDateMs());
        return getWritableDatabase().insert(TABLE_SCAN, null, valeurs);
    }

    public int deleteScan(int id) {
        return getWritableDatabase().delete(TABLE_SCAN, COL_ID + " = ?",
                new String[]{String.valueOf(id)});
    }

    public Cursor getAllScans() {
        return getReadableDatabase().rawQuery("SELECT * FROM " + TABLE_SCAN
                + " ORDER BY " + COL_DATE + " DESC", null);
    }

    public Scan getOneScan(int id) {
        Cursor cursor = getReadableDatabase().query(TABLE_SCAN, null, COL_ID + " = ?",
                new String[]{String.valueOf(id)}, null, null, null);
        Scan scan = null;
        if (cursor.moveToFirst()) {
            scan = lireScan(cursor);
        }
        cursor.close();
        return scan;
    }

    public Scan getLastScan() {
        Cursor cursor = getReadableDatabase().query(TABLE_SCAN, null, null, null, null, null,
                COL_DATE + " DESC", "1");
        Scan scan = null;
        if (cursor.moveToFirst()) {
            scan = lireScan(cursor);
        }
        cursor.close();
        return scan;
    }

    private ContentValues valeursAllergene(Allergene allergene) {
        ContentValues valeurs = new ContentValues();
        valeurs.put(COL_NOM, allergene.getNom());
        valeurs.put(COL_GRAVITE, allergene.getGravite());
        valeurs.put(COL_SYNONYMES, allergene.getSynonymes());
        return valeurs;
    }

    private Allergene lireAllergene(Cursor cursor) {
        return new Allergene(
                cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_NOM)),
                cursor.getInt(cursor.getColumnIndexOrThrow(COL_GRAVITE)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_SYNONYMES)));
    }

    private Scan lireScan(Cursor cursor) {
        return new Scan(
                cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_PLAT)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_SOURCE)),
                cursor.getInt(cursor.getColumnIndexOrThrow(COL_RESULTAT)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_DETAILS)),
                cursor.getLong(cursor.getColumnIndexOrThrow(COL_DATE)));
    }
}
