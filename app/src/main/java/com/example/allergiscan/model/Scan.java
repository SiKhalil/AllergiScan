package com.example.allergiscan.model;

public class Scan {

    private int id;
    private String plat;
    private String source;
    private int resultat;
    private String details;
    private long dateMs;

    public Scan() {
    }

    public Scan(String plat, String source, int resultat, String details, long dateMs) {
        this.plat = plat;
        this.source = source;
        this.resultat = resultat;
        this.details = details;
        this.dateMs = dateMs;
    }

    public Scan(int id, String plat, String source, int resultat, String details, long dateMs) {
        this.id = id;
        this.plat = plat;
        this.source = source;
        this.resultat = resultat;
        this.details = details;
        this.dateMs = dateMs;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getPlat() {
        return plat;
    }

    public void setPlat(String plat) {
        this.plat = plat;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public int getResultat() {
        return resultat;
    }

    public void setResultat(int resultat) {
        this.resultat = resultat;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }

    public long getDateMs() {
        return dateMs;
    }

    public void setDateMs(long dateMs) {
        this.dateMs = dateMs;
    }
}
