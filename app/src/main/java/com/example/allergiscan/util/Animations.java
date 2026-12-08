package com.example.allergiscan.util;

import android.animation.ArgbEvaluator;
import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.animation.ValueAnimator;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;

import com.google.android.material.card.MaterialCardView;

public class Animations {

    private static final long DUREE_COURTE = 250;
    private static final long DUREE_NORMALE = 400;
    private static final long DECALAGE = 90;

    public static void apparitionDecalee(View... vues) {
        for (int i = 0; i < vues.length; i++) {
            View vue = vues[i];
            vue.setAlpha(0f);
            vue.setTranslationY(60f);
            vue.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setStartDelay(i * DECALAGE)
                    .setDuration(DUREE_NORMALE)
                    .setInterpolator(new DecelerateInterpolator())
                    .start();
        }
    }

    public static void secouer(View vue) {
        ObjectAnimator animateur = ObjectAnimator.ofFloat(vue, "translationX",
                0f, 18f, -18f, 12f, -12f, 6f, -6f, 0f);
        animateur.setDuration(350);
        animateur.start();
    }

    public static void apparitionPop(View vue) {
        vue.setAlpha(0f);
        vue.setScaleX(0.7f);
        vue.setScaleY(0.7f);
        vue.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setStartDelay(0)
                .setDuration(DUREE_NORMALE)
                .setInterpolator(new OvershootInterpolator(1.6f))
                .start();
    }

    public static void rebond(View vue) {
        PropertyValuesHolder echelleX = PropertyValuesHolder.ofFloat("scaleX", 1f, 1.25f, 0.95f, 1f);
        PropertyValuesHolder echelleY = PropertyValuesHolder.ofFloat("scaleY", 1f, 1.25f, 0.95f, 1f);
        ObjectAnimator animateur = ObjectAnimator.ofPropertyValuesHolder(vue, echelleX, echelleY);
        animateur.setStartDelay(DUREE_COURTE);
        animateur.setDuration(450);
        animateur.start();
    }

    public static void transitionCouleur(final MaterialCardView carte, int couleurDepart, int couleurArrivee) {
        ValueAnimator animateur = ValueAnimator.ofObject(new ArgbEvaluator(), couleurDepart, couleurArrivee);
        animateur.setDuration(DUREE_NORMALE);
        animateur.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator animation) {
                carte.setCardBackgroundColor((Integer) animation.getAnimatedValue());
            }
        });
        animateur.start();
    }

    public static void effetPression(View vue) {
        vue.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    v.animate().scaleX(0.96f).scaleY(0.96f).setStartDelay(0).setDuration(120).start();
                } else if (event.getAction() == MotionEvent.ACTION_UP
                        || event.getAction() == MotionEvent.ACTION_CANCEL) {
                    v.animate().scaleX(1f).scaleY(1f).setStartDelay(0).setDuration(DUREE_COURTE).start();
                }
                return false;
            }
        });
    }
}
