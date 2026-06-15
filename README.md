# Gestionnaire de Notes

Application Android (Java) de gestion de notes personnelles, réalisée pour
l'examen **TP Mobile 2025/2026**. Elle permet de créer, consulter, modifier,
rechercher et organiser des notes, avec une persistance locale des données.

## Ouvrir et exécuter

1. Ouvrir **Android Studio** → *File* → *Open* → sélectionner le dossier
   `Projet Android`.
2. Laisser Gradle se synchroniser (le wrapper utilise Gradle 9.3.1, AGP 9.1.1).
3. Lancer sur un émulateur ou un téléphone (Android 7.0 / API 24 minimum).

> Build en ligne de commande : `./gradlew assembleDebug`
> (APK généré dans `app/build/outputs/apk/debug/`).

## Fonctionnalités demandées

| Fonctionnalité | Implémentation |
|---|---|
| Création d'une note (titre, contenu, couleur) | `NoteEditorActivity` (mode création) |
| Consultation des notes | `MainActivity` + `NoteAdapter` (RecyclerView) |
| Modification d'une note | Clic simple sur une note → formulaire pré-rempli |
| Gestion des favoris **par double clic** | `GestureDetector` dans `NoteAdapter` (`onDoubleTap`) |
| Recherche par titre | Zone de recherche → `NoteRepository.getNotes(...)` (`LIKE`) |
| Filtre Favoris | Bouton *Favoris* → requête `favorite = 1` |
| Choix de la couleur | Palette du bouton **+** et sélecteur dans l'éditeur |
| Persistance locale | **SQLite** (`NoteDbHelper` + `NoteRepository`) |
| Une note vide ne peut pas être enregistrée | Validation du titre dans `saveNote()` |

## Bonus implémentés

- **Suppression d'une note** — appui long sur une note ou bouton dans l'éditeur
  (boîte de confirmation + **annulation** via Snackbar).
- **Tri des notes** — par date (récent / ancien), par titre, favoris d'abord.
- **Compteur de notes** — affiché sous la barre de recherche.
- **Mode sombre** — bascule dans le menu, préférence sauvegardée.
- **Partage d'une note** — via `Intent.ACTION_SEND`.
- **Améliorations UX** — animations de la palette, Snackbars, états vides
  contextuels, retour arrière intelligent.

## Respect du design

- Palette officielle (Vert `#219653`, Rouge `#EB5757`, Bleu `#2F80ED`,
  Jaune `#F2C94C`, Orange `#F2994A`, Gris `#828282`) dans `colors.xml`.
- Typographie du sujet (Titre 1→4, Text 1→2) dans `dimens.xml`.
- Écrans reproduits : liste vide, palette, liste des notes, création,
  modification.

## Architecture (séparation des responsabilités)

```
com.example.gestionnairenotes
├── model      → Note, NoteColor, SortOrder           (données métier)
├── data       → NoteDbHelper, NoteRepository          (persistance SQLite)
├── ui         → MainActivity, NoteEditorActivity,
│                NoteAdapter                           (interface)
└── util       → DateFormatter, AppPreferences,
                 ColorUtils                            (utilitaires)
```

Toutes les lectures / écritures passent par `NoteRepository`, ce qui évite la
duplication de code et garde les activités centrées sur l'affichage.
