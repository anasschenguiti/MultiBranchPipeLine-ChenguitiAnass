# Rapport : TP Jenkins Pipeline

**Étudiant :** Anass Chenguiti
**Dépôt GitHub :** https://github.com/anasschenguiti/TPPipeLine-ChenguitiAnass

## 1. Objectif
Mettre en place un pipeline d'intégration continue avec Jenkins qui récupère le code depuis GitHub, compile un projet Java, exécute un test, lance l'application et produit un artefact (`app.jar`).

## 2. Outils utilisés
- **Java 21** : langage et JDK inclus dans l'image Jenkins
- **Jenkins 2.528.2** : exécuté dans un conteneur Docker (image personnalisée avec Docker CLI et le plugin Blue Ocean)
- **Git / GitHub** : gestion de versions et hébergement du code
- **VS Code** : édition du code

## 3. Le projet Java
Le projet contient deux classes dans `app/src/` :
- `App.java` : une méthode `add(a, b)` et un `main` qui affiche le résultat de 2 + 3.
- `AppTest.java` : un test simple qui vérifie que `add(2, 3)` vaut 5.

## 4. Le Jenkinsfile
Le pipeline est déclaratif et comporte 5 stages :
1. **Checkout** : récupération du code depuis GitHub.
2. **Build** : compilation avec `javac -d out app/src/*.java`.
3. **Test** : exécution de `AppTest`.
4. **Run** : lancement de l'application.
5. **Package** : création de `app.jar` avec `jar` et archivage de l'artefact.

Un bloc `post` affiche un message en cas de succès ou d'échec.

## 5. Étapes de réalisation
1. Création du projet Java et du Jenkinsfile dans VS Code.
2. Création du dépôt GitHub `TPPipeLine-ChenguitiAnass` et envoi du code (`git push`).
3. Démarrage du conteneur Jenkins.
4. Création d'un job de type **Pipeline** avec *Pipeline script from SCM* (Git, branche `main`, script `Jenkinsfile`).
5. Lancement du build avec **Build Now** et vérification dans la Console Output.

## 6. Résultats
Le build #1 s'est terminé avec le statut **SUCCESS** en 11 secondes. Tous les stages sont passés, le test a affiché `Test OK : add(2, 3) = 5` et l'artefact `app.jar` a été archivé. Les captures sont dans le `README.md`.

## 7. Difficultés rencontrées
- **Chemin des sources** : les fichiers étant dans `app/src/` et non dans `src/`, la commande `javac` du Jenkinsfile a dû être adaptée (`app/src/*.java`).
- **Choix de Maven ou non** : le projet est volontairement en Java simple, car l'image Jenkins contient déjà le JDK, ce qui évite de configurer Maven.
- **Docker et Jenkins** : le socket Docker n'étant pas monté dans le conteneur, un agent Docker n'était pas utilisable ; le pipeline utilise donc directement le JDK de Jenkins (`agent any`).

## 8. Conclusion
Ce TP m'a permis de comprendre le fonctionnement d'un pipeline CI avec Jenkins : récupération du code, compilation, test, exécution et archivage d'un artefact, le tout défini dans un Jenkinsfile versionné avec le projet. Une amélioration possible serait d'ajouter JUnit pour les tests et un déclenchement automatique du build à chaque push (webhook GitHub).