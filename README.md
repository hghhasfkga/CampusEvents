# CampusEvents

Application Android de **gestion des événements universitaires** réalisée dans le cadre du TP 1 du module **Développement Mobile** (EMSI, 2026-2027, Grp 1).

L’application est entièrement en **français**, développée en **Java + XML** avec **Material 3**, et fonctionne avec un jeu de **données fictives en mémoire** (aucun serveur ni base de données).

## Groupe 1

| Membre |
| --- |
| Ait bouhou Hamza |
| Belkoubbi Anas |
| Ait seddik Imane |
| El Fanaoui Mariya |

## Fonctionnalités

| # | Fonctionnalité | Écran | Description |
| --- | --- | --- | --- |
| — | Inscription (complément) | `SignUpActivity` | Création de compte : nom complet, e-mail, filière (Spinner), mot de passe et confirmation. Le compte est enregistré localement puis l’e-mail est renvoyé à la connexion. |
| F1 | Authentification | `LoginActivity` | Connexion avec validation de l’e-mail et du mot de passe, option « Se souvenir de moi ». |
| F2 | Consultation des événements | `EventListActivity` | Liste des événements (ListView + ArrayAdapter), filtrage par catégorie (Spinner), partage, accès aux menus. |
| F3 | Détail d’un événement | `EventDetailActivity` | Informations complètes, places restantes, inscription avec confirmation (AlertDialog), partage. |
| F4 | Ajout d’un événement | `AddEventActivity` | Formulaire : titre, lieu, description, places, catégorie (Spinner), format (RadioButton), date (DatePickerDialog) et heure (TimePickerDialog). |
| F5 | Mes inscriptions | `MyRegistrationsActivity` | Liste des inscriptions avec désinscription (AlertDialog) et actualisation immédiate. |
| F6 | Profil utilisateur | `ProfileActivity` | Informations du compte, préférence de notifications (CheckBox), à propos et déconnexion. |

### Parcours de navigation

| Source | Action | Destination | Données transmises |
| --- | --- | --- | --- |
| `LoginActivity` | Se connecter | `EventListActivity` | E-mail, nom affiché |
| `LoginActivity` | Créer mon compte | `SignUpActivity` | — |
| `SignUpActivity` | Créer mon compte | `LoginActivity` | E-mail prérempli |
| `EventListActivity` | Toucher un événement | `EventDetailActivity` | Identifiant et titre de l’événement |
| `EventListActivity` | Bouton « Ajouter » | `AddEventActivity` | — (retour : détails du nouvel événement) |
| `EventListActivity` | Menu → Mes inscriptions | `MyRegistrationsActivity` | — |
| `EventListActivity` | Menu → Profil | `ProfileActivity` | — |
| `EventDetailActivity` | Confirmer l’inscription | `MyRegistrationsActivity` | Titre de l’événement |
| `MyRegistrationsActivity` | Toucher une inscription | `EventDetailActivity` | Identifiant et titre de l’événement |
| `AddEventActivity` | Enregistrer | `EventListActivity` | Titre, lieu, catégorie, format, date, heure, places |
| `ProfileActivity` | Se déconnecter | `LoginActivity` | Session effacée |

## Identifiants de démonstration

```text
E-mail        : etudiant@emsi.ma
Mot de passe  : campus2026
```

L’authentification repose sur des comptes locaux (données fictives, aucun serveur) :

- Le compte de démonstration ci-dessus reste toujours valide.
- Les autres utilisateurs doivent d’abord créer un compte avec « Créer mon compte ». Les comptes sont stockés dans les `SharedPreferences` (nom, e-mail, filière et mot de passe) et vérifiés à chaque connexion.
- Ce stockage local n’est pas sécurisé pour un usage réel ; il convient à un exercice académique.

## Architecture

```text
app/src/main/
├── java/com/example/campusevents/
│   ├── BaseActivity.java            # Insets système partagés (edge-to-edge)
│   ├── LoginActivity.java           # F1
│   ├── SignUpActivity.java          # Inscription (complément F1)
│   ├── EventListActivity.java       # F2 (+ cycle de vie complet)
│   ├── EventDetailActivity.java     # F3
│   ├── AddEventActivity.java        # F4
│   ├── MyRegistrationsActivity.java # F5
│   ├── ProfileActivity.java         # F6
│   ├── adapter/                     # EventAdapter, RegistrationAdapter
│   ├── data/                        # EventRepository (données en mémoire), SessionManager
│   ├── model/                       # Event
│   └── util/                        # UiUtils
└── res/
    ├── layout/                      # 6 écrans + items + spinners
    ├── menu/                        # menus d’options et menus contextuels
    ├── drawable/                    # icônes vectorielles + shape drawables
    └── values/                      # strings.xml, colors.xml, themes.xml
```

## Prérequis et compilation

- **Android Studio** récent (AGP 9.4.1 / Gradle 9.6)
- **JDK** fourni avec Android Studio
- **Android SDK 37** (compilation), `minSdk 24`, `targetSdk 37`

En ligne de commande (Windows) :

```powershell
$env:JAVA_HOME = 'C:\Program Files\Android\Android Studio\jbr'
.\gradlew.bat :app:assembleDebug
```

L’APK est généré dans :

```text
app/build/outputs/apk/debug/app-debug.apk
```

Il est également possible d’ouvrir le projet dans Android Studio puis de lancer la configuration `app` sur un émulateur ou un téléphone.

## Exigences du TP 1 couvertes

- [x] Java + XML, package `com.example.campusevents`
- [x] Données fictives en mémoire (`EventRepository`)
- [x] `ListView` + `ArrayAdapter` personnalisés
- [x] `Spinner` (filtre et catégorie)
- [x] `RadioButton` (format présentiel / en ligne)
- [x] `CheckBox` (se souvenir de moi, notifications)
- [x] `Intent` et passage de données entre activités
- [x] Options Menu avec plusieurs actions
- [x] `PopupMenu` (appui long sur une carte événement)
- [x] `AlertDialog` (inscription, désinscription, déconnexion)
- [x] `DatePickerDialog` et `TimePickerDialog`
- [x] Drawable de type `shape` (`bg_badge.xml`, `bg_avatar.xml`, `bg_logo.xml`)
- [x] Textes et couleurs centralisés (`strings.xml`, `colors.xml`)
- [x] Thème Material 3 cohérent
- [x] Écran d’inscription avec stockage local des comptes (complément)
- [x] Méthodes de cycle de vie surchargées (`onStart`, `onResume`, `onPause`, `onStop`, `onDestroy`, `onSaveInstanceState`)
- [x] Gestion de la rotation (filtre conservé via `onSaveInstanceState`)
- [x] En-tête avec projet, fichier, description et les 4 membres dans chaque fichier Java/XML

## Remarques

- Les données sont réinitialisées à chaque redémarrage du processus : une inscription de démonstration est créée automatiquement sur « Tournoi de Football Inter-filières ».
- Les comptes créés via l’inscription et les préférences utilisent `SharedPreferences` (`SessionManager`) ; ils sont conservés entre deux lancements et effacés si l’on vide les données de l’application.
- Une base de données locale pourra remplacer `EventRepository` dans un prochain TP.
