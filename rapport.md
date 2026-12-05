# Rapport : TP MultiBranch Pipeline

**Étudiant :** Anass Chenguiti
**Dépôt GitHub :** https://github.com/anasschenguiti/MultiBranchPipeLine-ChenguitiAnass

## 1. Objectif

Automatiser la compilation et le test d'un projet Java sur toutes les branches d'un dépôt GitHub avec un job Jenkins de type **Multibranch Pipeline**, déclenché automatiquement par un **webhook GitHub**.

## 2. Outils utilisés

- **Java 21** (Temurin) : compilation et exécution du projet
- **Jenkins 2.528.2** : exécuté dans un conteneur Docker
- **Git / GitHub** : gestion de versions, branches et webhook
- **ngrok** : tunnel public vers le Jenkins local (`localhost:8080`)
- **VS Code** : édition du code

## 3. Le projet et le Jenkinsfile

Le projet contient deux classes dans `app/src/` : `App.java` (méthode `add`) et `AppTest.java` (test de `add(2, 3) = 5`).

Le `Jenkinsfile` définit les stages suivants : **Info** (affiche la branche avec `env.BRANCH_NAME`), **Build** (`javac`), **Test**, **Run**, **Package** (`app.jar` archivé) et **Deploy**, réservé à la branche `main` grâce à `when { branch 'main' }`.

## 4. Mise en place

1. Création du dépôt `MultiBranchPipeLine-ChenguitiAnass` avec trois branches : `main`, `dev` et `feature-bug`.
2. Création du job Jenkins **MultiBranchPipeline** avec une source de branches **GitHub** et le mode *by Jenkinsfile*.
3. Création d'un token GitHub (scope `public_repo`) enregistré dans Jenkins sous l'identifiant `github-token`.
4. Lancement d'un tunnel **ngrok** vers `localhost:8080` et configuration de la *Jenkins URL* avec l'adresse publique.
5. Ajout d'un **webhook** GitHub sur l'URL `https://<domaine-ngrok>/github-webhook/` (événement `push`, type `application/json`).

## 5. Tests réalisés

- **Détection des branches** : le scan du dépôt trouve le `Jenkinsfile` sur les 3 branches et les construit toutes (captures 03 à 05 du README).
- **Webhook** : le webhook est actif sur GitHub et ngrok reçoit des requêtes `POST /github-webhook/` avec le code 200.
- **Déclenchement automatique** : un `git push` sur `dev` (commit « Test webhook sur dev ») a lancé le build #3 sans action manuelle. Jenkins affiche *Push event to branch dev*.
- **Bug volontaire** : sur `feature-bug`, la méthode `add` a été modifiée pour retourner `a - b`. Le build #3 de cette branche échoue au stage **Test** (`AssertionError : add(2, 3) devrait valoir 5`) et les stages **Run** et **Package** sont ignorés, tandis que `dev` et `main` restent en succès.

## 6. Difficultés rencontrées

- **Limite de l'API GitHub** : au départ, Jenkins interrogeait GitHub sans identifiants (accès anonyme, 60 requêtes par heure). Avec le scan périodique réglé sur 1 minute (capture 01), le quota a été dépassé, Jenkins s'est mis en pause et les premiers builds (#1) ont échoué après environ 8 minutes. Solutions : désactivation du scan périodique, puis ajout d'un token GitHub dans Jenkins (le log du scan affiche ensuite `using anasschenguiti/******`).
- **Jenkins non accessible depuis Internet** : GitHub ne peut pas appeler `localhost`. Solution : utilisation de **ngrok** pour exposer Jenkins et configuration de la *Jenkins URL*.
- **Pas de nouveau build sans changement de code** : Jenkins indique `No changes detected` quand une branche n'a pas bougé depuis son dernier build. Les builds ont donc été relancés manuellement avec le bouton ▶ après la correction, puis automatiquement grâce au webhook pour les commits suivants.

## 7. Conclusion

Le job Multibranch construit chaque branche de manière indépendante : une régression sur `feature-bug` est détectée immédiatement sans impacter `dev` ni `main`. Le webhook supprime tout déclenchement manuel, et l'utilisation d'un token GitHub est indispensable pour éviter la limite de l'API. Des améliorations possibles : ajouter JUnit pour les tests, des notifications en cas d'échec et un vrai déploiement dans le stage **Deploy**.
