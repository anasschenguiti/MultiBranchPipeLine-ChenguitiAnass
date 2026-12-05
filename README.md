# TP MultiBranch Pipeline

**Étudiant :** Anass Chenguiti
**Dépôt :** https://github.com/anasschenguiti/MultiBranchPipeLine-ChenguitiAnass

## Objectif

Mettre en place un pipeline Jenkins **Multibranch** qui détecte automatiquement les branches d'un dépôt GitHub, crée un job par branche et se déclenche à chaque `git push` grâce à un **webhook GitHub** exposé via **ngrok**.

## Structure du projet

```
MultiBranchPipeLine-ChenguitiAnass/
├── Jenkinsfile
├── README.md
├── rapport.md
├── app/src/App.java
├── app/src/AppTest.java
└── screenshots/
```

## Branches

| Branche | Rôle |
|---|---|
| `main` | Branche principale |
| `dev` | Développement (utilisée pour tester le webhook) |
| `feature-bug` | Branche avec un bug volontaire pour montrer un build en échec |

## Jenkinsfile

Le pipeline déclaratif contient les stages suivants : **Info** (affiche la branche), **Build** (`javac`), **Test** (`AppTest`), **Run**, **Package** (création de `app.jar`) et **Deploy** (réservé à la branche `main` avec `when { branch 'main' }`).

## Technologies

- Java 21 (Temurin)
- Jenkins 2.528.2 (conteneur Docker)
- Git / GitHub
- ngrok (tunnel vers `localhost:8080`)

---

## Captures d'exécution

### 1. Configuration du job Multibranch

Source de branches GitHub (dépôt public, URL validée par Jenkins) :

![Source de branches GitHub](screenshots/02-branch-source-github.png)

Configuration initiale avec le scan périodique toutes les minutes, `Script Path = Jenkinsfile` (voir la section « Difficultés » dans le rapport) :

![Scan périodique](screenshots/01-config-scan-periodique.png)

### 2. Scan du dépôt

Jenkins se connecte à l'API GitHub avec le token, trouve le `Jenkinsfile` sur les 3 branches et traite les 3 branches :

![Scan Repository Log](screenshots/03-scan-log-token.png)

### 3. Builds des 3 branches

Relance des builds après le correctif (token GitHub ajouté, scan périodique désactivé) :

![Relance des builds](screenshots/04-relance-builds-manuelle.png)

Les 3 branches `dev`, `feature-bug` et `main` en succès :

![3 branches vertes](screenshots/05-3-branches-vertes.png)

### 4. Webhook GitHub

Page des webhooks du dépôt avant l'ajout :

![Webhooks vide](screenshots/06-webhooks-vide.png)

Configuration du webhook (URL ngrok terminée par `/github-webhook/`, `application/json`, événement `push`) :

![Formulaire webhook](screenshots/07-webhook-formulaire.png)

Webhook actif, dernière livraison réussie :

![Webhook actif](screenshots/08-webhook-actif.png)

Tunnel ngrok en ligne et requêtes `POST /github-webhook/` reçues avec le code 200 :

![ngrok](screenshots/09-ngrok-webhook.png)

### 5. Build déclenché automatiquement sur `dev`

Console Output du build #3 : l'événement *Push event to branch dev* a lancé le build sans action manuelle :

![Console dev](screenshots/10-console-dev-push-event.png)

Page du build #3 de `dev`, avec le commit « Test webhook sur dev » et l'artefact `app.jar` :

![Build automatique dev](screenshots/11-build-auto-dev.png)

### 6. Bug volontaire sur `feature-bug`

Après un `git push` sur `feature-bug`, un nouveau build se met automatiquement dans la file d'attente (*Build Queue*), alors que `dev` et `main` restent verts :

![feature-bug en attente](screenshots/12-feature-bug-en-attente.png)

Le build #3 de `feature-bug` est en échec :

![feature-bug rouge](screenshots/13-feature-bug-rouge.png)

Console du build en échec : le test `add(2, 3)` échoue (`AssertionError`), les stages **Run** et **Package** sont ignorés :

![Console feature-bug](screenshots/14-console-feature-bug-echec.png)

---

## Exécution en local

```bash
mkdir out
javac -d out app/src/*.java
java -cp out AppTest
java -cp out App
```

## Rapport

Voir [rapport.md](rapport.md).
