package com.example.allergiscan.util;

import com.example.allergiscan.R;

public class Verdicts {

    public static int couleur(int verdict) {
        if (verdict == AnalyseurAllergenes.DANGER) {
            return R.color.colorRed;
        }
        if (verdict == AnalyseurAllergenes.ATTENTION) {
            return R.color.colorOrange;
        }
        return R.color.colorGreen;
    }

    public static int couleurClaire(int verdict) {
        if (verdict == AnalyseurAllergenes.DANGER) {
            return R.color.colorDangerLight;
        }
        if (verdict == AnalyseurAllergenes.ATTENTION) {
            return R.color.colorWarningLight;
        }
        return R.color.colorSafeLight;
    }

    public static int titre(int verdict) {
        if (verdict == AnalyseurAllergenes.DANGER) {
            return R.string.verdict_danger;
        }
        if (verdict == AnalyseurAllergenes.ATTENTION) {
            return R.string.verdict_attention;
        }
        return R.string.verdict_sur;
    }

    public static int message(int verdict) {
        if (verdict == AnalyseurAllergenes.DANGER) {
            return R.string.verdict_danger_desc;
        }
        if (verdict == AnalyseurAllergenes.ATTENTION) {
            return R.string.verdict_attention_desc;
        }
        return R.string.verdict_sur_desc;
    }

    public static int icone(int verdict) {
        if (verdict == AnalyseurAllergenes.DANGER) {
            return R.drawable.ic_alert;
        }
        if (verdict == AnalyseurAllergenes.ATTENTION) {
            return R.drawable.ic_warning;
        }
        return R.drawable.ic_shield_check;
    }

    public static int libelleGravite(int gravite) {
        if (gravite >= 3) {
            return R.string.gravite_severe;
        }
        if (gravite == 2) {
            return R.string.gravite_moderee;
        }
        return R.string.gravite_legere;
    }

    public static int couleurGravite(int gravite) {
        if (gravite >= 3) {
            return R.color.colorRed;
        }
        if (gravite == 2) {
            return R.color.colorOrange;
        }
        return R.color.colorGreen;
    }
}
