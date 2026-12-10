# AllergiScan

Mini projet de développement mobile (LSI3) réalisé par **Fattoum Mohamed Khalil** et **Sammoudi Ameni**.

AllergiScan est une application Android en Java qui aide une personne allergique à vérifier un plat.
L'utilisateur enregistre les allergènes qu'il doit éviter (avec un niveau de gravité), puis indique les
ingrédients d'un plat : à la main, depuis le catalogue, par code-barres ou en photographiant l'étiquette.
L'application affiche un verdict clair et coloré, **Plat sûr**, **Attention** ou **Danger**, et propose des
ingrédients de remplacement.

> AllergiScan est une aide et ne remplace pas la lecture de l'étiquette ni un avis médical.

## Fonctionnalités

- **Accueil** : salutation personnalisée, nombre d'allergènes suivis, verdict du dernier scan, quatre cartes de navigation (Scanner, Plats courants, Mes allergènes, Historique), bouton **Urgence** (composeur téléphonique) et accès aux paramètres.
- **Scanner un plat** : nom du plat, ingrédients séparés par des virgules, provenance (Fait maison / Restaurant / Emballé, mémorisée), analyse, carte de résultat animée, liste des ingrédients à risque, **Enregistrer**, **Partager**, **Prévenir un proche** (SMS, seulement en cas de danger).
- **Code-barres** : scan avec la caméra (ou saisie des chiffres), les ingrédients sont récupérés sur [Open Food Facts](https://world.openfoodfacts.org) (Internet requis).
- **Photo d'étiquette** : photo ou image de la galerie, le texte est lu sur le téléphone avec ML Kit.
- **Alternatives sûres** : après un résultat à risque, des ingrédients de remplacement sont proposés, en écartant ceux qui contiennent un autre de vos allergènes.
- **QR code** : dans Mes allergènes, une carte avec vos allergies et votre contact d'urgence, lisible par n'importe quel téléphone.
- **Plats courants** : catalogue de 30 plats (tunisiens, internationaux, desserts), filtre par catégorie (Tous / Tunisien / International / Dessert) et recherche par nom ou ingrédient. Un toucher ouvre l'écran de scan avec le nom et les ingrédients déjà remplis ; l'utilisateur vérifie ou modifie la recette puis lance lui-même l'analyse.
- **Mes allergènes** : liste avec gravité colorée, ajout via le bouton flottant, modification et suppression avec confirmation, suggestions rapides pour les 14 allergènes réglementaires (Gluten, Lait, Œufs, Arachide, Fruits à coque, Soja, Poisson, Crustacés, Mollusques, Sésame, Céleri, Moutarde, Lupin, Sulfites) avec leurs noms cachés (caséine, lactosérum, malt, épeautre, albumine…), doublons refusés. Toucher un de ces 14 allergènes ouvre sa **fiche** (où il se cache, symptômes possibles, conseils) avec un bouton **Modifier** ; un allergène personnalisé ouvre directement le formulaire.
- **Historique** : statistiques en haut de l'écran (nombre de scans Sûrs / Attention / Danger et allergène le plus détecté), liste des scans enregistrés (pastille colorée, nom, date), détail d'un scan avec partage et suppression.
- **Paramètres** : prénom, numéro d'urgence (190 par défaut), nom et téléphone d'un proche, **mode strict** (toute correspondance devient un danger).

### Règles d'analyse

1. Le texte est normalisé : minuscules, accents supprimés (`java.text.Normalizer`), espaces retirés.
2. Les ingrédients sont découpés sur les virgules, points-virgules et retours à la ligne (la virgule d'un nombre comme « 6,6 % » est conservée). Les points séparent aussi les ingrédients, et une mention qui commence par « sans » (« Sans gluten ») est ignorée.
3. Un ingrédient correspond à un allergène s'il contient son nom ou un de ses synonymes **comme mot entier**, avec un `s` final facultatif : « lait » reconnaît « lait entier » mais pas « laitue ».
4. Verdict : aucun résultat → **Plat sûr** ; gravités 1 ou 2 seulement → **Attention** ; au moins une gravité 3 → **Danger**. En mode strict, toute correspondance donne **Danger**.

## Technologies du cours utilisées

| Technologie | Où |
|---|---|
| Layouts XML : `LinearLayout` vertical et horizontal, `padding`, `layout_margin`, `layout_weight`, `layout_gravity`, `gravity` | Tous les écrans |
| `TextView`, `EditText` (`hint`, `inputType` dont `phone`), `Button` | Tous les écrans |
| `SeekBar` (`android:max`, `onProgressChanged`, `Log.i("Information", ...)`) | Gravité dans `AllergeneFormActivity` |
| `RadioGroup` + `RadioButton` | Provenance dans `ScanActivity` |
| Ressources : `colors.xml`, `strings.xml`, `themes.xml`, `arrays.xml`, drawables, police Playfair Display (`res/font`) | Toute l'application |
| Couleurs dynamiques `setTextColor(ContextCompat.getColor(...))` avec `colorPrimary`, `colorPrimaryDark`, `colorAccent`, `colorRed`, `colorGreen`, `colorOrange` | Verdicts et gravités |
| Méthode `init()` appelée dans `onCreate()` avec `findViewById()` | Toutes les activités |
| Écouteurs explicites : `View.OnClickListener`, `SeekBar.OnSeekBarChangeListener`, `AdapterView.OnItemClickListener`, `TextWatcher`, `ChipGroup.OnCheckedStateChangeListener` | Tous les écrans |
| Intents explicites `putExtra()` / `getIntent()` | Liste → formulaire (id), historique → détail (id), plats courants → scan (platId) |
| Intents implicites `ACTION_DIAL`, `ACTION_SENDTO` (`smsto:` + `sms_body`), `ACTION_SEND` (`text/plain` + chooser) | Urgence, prévenir un proche, partager |
| Résultat d'une autre application (`ActivityResultLauncher`) et `FileProvider` | Photo ou image d'une étiquette |
| `Thread`, `runOnUiThread`, `HttpURLConnection` et JSON | Recherche d'un produit par code-barres |
| Manifest déclarant toutes les activités (portrait) | `AndroidManifest.xml` |
| SQLite : `Helper extends SQLiteOpenHelper`, `ContentValues`, `rawQuery`, `query`, `onUpgrade` (version 1 → 2) | `data/Helper.java` |
| `ListView` + `SimpleCursorAdapter` + `ViewBinder` + layout d'item | Allergènes, historique, plats courants |
| SharedPreferences | `util/PrefsManager.java` |
| MVC : modèle (POJO), vue (layouts), contrôleur (activités) | Tout le projet |

## Bibliothèques

| Bibliothèque | Rôle |
|---|---|
| `androidx.appcompat`, `com.google.android.material` | Interface |
| `com.google.zxing:core` | Création du QR code |
| `play-services-code-scanner` | Scan du code-barres, sans permission caméra |
| `com.google.mlkit:text-recognition` | Lecture du texte d'une étiquette |

L'application ne déclare qu'une permission, `INTERNET`, utilisée pour interroger Open Food Facts. Elle ne
demande aucune autorisation à l'utilisateur.

## Architecture

```
com.example.allergiscan
  model/   Allergene, Scan, Plat                 (modèle : POJO)
  data/    Helper                                (base SQLite allergiScan, version 2)
  util/    AnalyseurAllergenes                   (logique pure Java, testée)
           PrefsManager                          (SharedPreferences)
           Animations                            (apparition, secousse, pop, couleur, pression)
           Verdicts                              (couleur, titre et icône d'un verdict ou d'une gravité)
           Statistiques                          (allergène le plus détecté, testée)
           Alternatives                          (ingrédients de remplacement, testée)
           CarteAllergies, QrCode                (texte et image du QR code)
           OpenFoodFacts                         (recherche d'un produit par code-barres, testée)
           TexteEtiquette                        (nettoyage du texte lu sur une photo, testée)
  (racine) MainActivity, ScanActivity, AllergenesActivity, AllergeneFormActivity,
           HistoriqueActivity, DetailScanActivity, PlatsActivity, ParametresActivity   (contrôleurs)
```

Tables SQLite :

- `allergene(_id, nom, gravite, synonymes)`
- `scan(_id, plat, source, resultat, details, date_ms)`
- `plat(_id, nom, categorie, ingredients)` : remplie au premier lancement depuis `arrays.xml`. Sur une installation existante, `onUpgrade` crée cette table sans toucher aux allergènes ni à l'historique.

## Animations

- Transitions entre activités (glissement et fondu) via `windowAnimationStyle` dans le thème.
- Accueil : statistiques et cartes qui apparaissent l'une après l'autre (`ViewPropertyAnimator`).
- Listes : `layoutAnimation` sur les deux `ListView`.
- Verdict : apparition avec `OvershootInterpolator`, fond animé avec `ValueAnimator` + `ArgbEvaluator`, rebond de l'icône.
- Erreurs de saisie : secousse horizontale du champ.
- Cartes de l'accueil : léger rétrécissement au toucher.

## Ouvrir et lancer le projet

1. Récupérer le projet : `git clone https://github.com/SiKhalil/AllergiScan.git`
2. Ouvrir Android Studio, **File > Open**, choisir le dossier `AllergiScan`.
3. Laisser Gradle synchroniser (AGP 8.5.2, Gradle 8.7, JDK 17 ou 21). La première synchronisation a besoin d'Internet pour télécharger les bibliothèques.
4. Lancer sur un émulateur ou un téléphone (Android 7.0 minimum, API 24). Le scan du code-barres avec la caméra nécessite les services Google Play.

En ligne de commande :

```
gradlew assembleDebug
gradlew testDebugUnitTest
```

Les tests unitaires (18 tests) couvrent :
- `AnalyseurAllergenesTest` (8) : plat sûr, attention, danger, mode strict, « lait » contre « laitue », accents et pluriels, nom caché (lactosérum) et conservation du texte saisi ;
- `StatistiquesTest` (2) : allergène le plus détecté dans l'historique, et cas sans aucun allergène ;
- `NouvellesFonctionsTest` (8) : alternatives, carte du QR code, lecture d'un produit, nettoyage d'une étiquette, virgule décimale et mention « sans gluten ».

## Checklist de test manuel

- [ ] Paramètres : saisir un prénom, un numéro d'urgence, un proche et son téléphone, enregistrer ; l'accueil affiche « Bonjour, prénom ».
- [ ] Ajouter 3 allergènes : Gluten (Sévère), Lait (Modérée), Œufs (Légère) avec les suggestions ; vérifier les couleurs dans la liste.
- [ ] Essayer d'ajouter « gluten » une seconde fois : l'erreur « Cet allergène existe déjà » apparaît.
- [ ] Modifier puis supprimer un allergène (confirmation demandée).
- [ ] Scanner « Salade » : `tomate, laitue, huile d'olive` → **Plat sûr** (vert).
- [ ] Scanner « Gratin » : `pommes de terre, crème, sel` → **Attention** (orange).
- [ ] Scanner « Pizza » : `farine, tomate, mozzarella` → **Danger** (rouge) et bouton **Prévenir un proche**.
- [ ] Laisser un champ vide et toucher **Analyser** : message d'erreur et secousse.
- [ ] Plats courants : filtrer sur « Dessert », rechercher « oeuf », toucher « Crêpes » : le formulaire est rempli mais aucun résultat n'apparaît avant d'avoir touché **Analyser**.
- [ ] Enregistrer les scans, ouvrir l'historique, vérifier les compteurs Sûrs / Attention / Danger et l'allergène le plus détecté, ouvrir un détail, partager, supprimer.
- [ ] Mes allergènes : toucher « Gluten » ouvre sa fiche ; **Modifier** ouvre le formulaire.
- [ ] Scanner > **Code-barres** > Saisir le code `3017620422003` : le formulaire se remplit avec le Nutella.
- [ ] Scanner > **Photo étiquette** : photographier une liste d'ingrédients, vérifier le texte puis **Analyser**.
- [ ] Après un résultat **Danger**, la liste « Remplacez par » apparaît.
- [ ] Mes allergènes > **Mon QR code**, puis le scanner avec un autre téléphone.
- [ ] Bouton **Urgence** : le composeur s'ouvre avec le numéro enregistré.
- [ ] **Prévenir un proche** : l'application SMS s'ouvre avec le message prérempli.
- [ ] **Partager** : le sélecteur d'applications s'ouvre.
- [ ] Activer le mode strict puis rescanner le gratin : le verdict devient **Danger**.
