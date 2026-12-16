# NahLife (anciennement 2027 OS)

Application Android personnelle de gestion de vie. Kotlin + Jetpack Compose + base SQLite locale (Room).
Hors ligne, un seul utilisateur, aucune connexion requise. Interface monochrome « ciel givré » : cartes de verre, panneau blanc, courbes tracées progressivement, animations d'apparition et de transition.

## Modules
- **Cœur** : tableau de bord personnalisable, profil, tâches, agenda (événements sans date possibles), objectifs, projets, journal, notes, finances (MGA par défaut, export CSV), documents.
- **Vie personnelle** : contacts, santé, biens et garanties, logement, vie numérique (sans mots de passe), loisirs, voyages, courses et achats, habitudes avec séries.
- **Parcours** : études, 42 Network (date de rentrée facultative), carrière, atelier dev.
- **Intelligence** : briefing du jour, bilans semaine/mois/année (chiffres réels + bilan écrit), chronologie de vie, recherche globale, bilan statistique.
- **Sécurité et données** : code PIN haché, biométrie, verrouillage automatique, masquage des montants, rappels quotidiens locaux, sauvegarde/restauration vérifiée (.zip), sauvegardes automatiques.

## Obtenir l'APK (GitHub Actions)
1. Envoyez **tout le contenu de ce dossier** dans un dépôt GitHub (y compris `.github/workflows/build-apk.yml`).
2. Onglet **Actions** → **Build APK** (lancé à chaque push, ou *Run workflow*).
3. Quand c'est vert : exécution → **Artifacts** → `2027-OS-debug-apk` → installez `app-debug.apk`.

Important : si une version précédente est installée sur le téléphone, **désinstallez-la d'abord** (la structure de la base a changé).

## Limites connues
- La base n'est pas chiffrée au repos (le PIN protège l'accès via l'application).
- Le PIN et les réglages d'affichage ne sont pas inclus dans les sauvegardes.
- Les sauvegardes automatiques restent sur le téléphone : gardez aussi une copie manuelle ailleurs.

## Navigation
Vraie pile de retour : chaque écran quitté est restauré tel quel (position de défilement, filtres, mois affiché) au retour, y compris avec le bouton Retour d'Android.
L'identifiant technique de l'application (`com.os2027.app`) est inchangé : une installation existante est mise à jour sans perte de données.
