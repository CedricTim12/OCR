# Traducteur

![Java](https://img.shields.io/badge/Java-ED8B00?style=flat&logo=openjdk&logoColor=white) ![SQLite](https://img.shields.io/badge/SQLite-003B57?style=flat&logo=sqlite&logoColor=white) ![Markdown](https://img.shields.io/badge/Markdown-000000?style=flat&logo=markdown&logoColor=white)    

## Auteurs

- Groupe D111
- g58091 Salim Benseddiq
- g58497 Cédric Timmermans

## Description du Projet

Un utilisateur peut se connecter (création d'un compte si inexistant).  
Dans une nouvelle fenêtre, il peut importer une image pour en traduire le contenu ou consulter une traduction enregistrée.  
Enfin, une dernière fenêtre affiche l’image originale accompagnée de sa traduction.  
Les traductions peuvent être sauvegardées sous un nom de fichier.  

La base de données conserve la liste des fichiers enregistrés par l'utilisateur et associe chaque traduction à l'image d'origine.  

### Base de données
- **Table utilisateur** : (id, nom)  
- **Table fichiers traduits** : (id, utilisateur(id), nom, chemin du fichier traduit, nom du fichier original)  

## Diagramme de Classe

Le diagramme de classe ci-dessous illustre la structure du modèle de l'application.  

![Diagramme de classe](./images/classDiagram.svg)  

## Choix de l'Architecture

L'architecture retenue pour ce projet est _Model-View-Controller (MVC)_.  

## Plan de Tests Fonctionnels

Les tests fonctionnels du projet sont décrits ci-dessous :  

### Plan de test fonctionnel
| ID  | Test | Vue | Données d’entrée | Résultat attendu |
|-----|------|-----|------------------|------------------|
| T1  | Connexion avec un utilisateur existant | Login | Utilisateur : Jean  | Connexion réussie |
| T2  | Connexion avec un utilisateur inexistant | Login | Utilisateur : Toto  | Connexion réussie + création du compte |
| T3  | Sélection d'une langue et d'une image, puis traduction | Principale | Image : hello.png, langue : français | Affichage de l’image originale et de sa traduction |
| T4  | Aucune image ou langue sélectionnée avant traduction | Principale | / | Affichage d'un message d’erreur |
| T5  | Ouverture d'une traduction enregistrée | Principale | Fichier sauvegardé | Affichage de l’image originale et de sa traduction |
| T6  | Aucune sélection de fichier pour ouvrir une traduction | Principale | / | Affichage d'un message d’erreur |
| T7  | Retour à la page principale | Résultat | / | Redirection vers la page principale |
| T8  | Sauvegarde d'une traduction | Résultat | Nom du fichier | Le fichier est enregistré et un message de confirmation s'affiche |
| T9  | Tentative de sauvegarde sans nom de fichier | Résultat | / | Fichier non sauvegardé + message d'erreur |
| T10 | Tentative de sauvegarde avec un nom de fichier déjà existant | Résultat | Nom d’un fichier existant | Fichier non sauvegardé + message d'erreur |
| T11 | Tentative de sauvegarde avec des caractères non autorisés | Résultat | Nom contenant des caractères illégaux | Fichier non sauvegardé + message d'erreur |

## Calendrier Hebdomadaire des Tâches

### Semaine 1 - 6H
| Qui       | Description  |
|-----------|-------------|
| Tous      | Analyse du projet et conception du diagramme de classes. |
| Cédric    | Initialisation du dépôt Git et rédaction du README avec la description du projet. |
| Salim     | Élaboration du plan de test fonctionnel. |

### Semaine 2 - 6H
| Qui       | Description  |
|-----------|-------------|
| Tous      | Recherches techniques et validation des choix technologiques. |
| Cédric    | Intégration et configuration de l'API de traduction. |
| Salim     | Conception et mise en place de la base de données et du repository. |

### Semaine 3 - 6H
| Qui       | Description  |
|-----------|-------------|
| Tous      | Vérification de la cohérence entre les différentes parties du projet. |
| Cédric    | Intégration de SonarQube. |
| Salim     | Développement des classes métiers (model et utils) et intégration du module OCR. |

### Semaine 4 - 6H
| Qui       | Description  |
|-----------|-------------|
| Tous      | Développement et intégration du contrôleur principal. |
| Cédric    | Optimisation et finalisation du module OCR. |
| Salim     | Affinement de l'interface utilisateur et correction des premiers retours. |

### Semaine 5 - 6H
| Qui       | Description  |
|-----------|-------------|
| Tous      | Exécution et validation des tests fonctionnels définis précédemment. Correction des anomalies détectées lors des tests. |
| Cédric    |  |
| Salim     | Conception et implémentation des interfaces graphiques avec JavaFX. |

### Semaine 6 - 6H
| Qui       | Description  |
|-----------|-------------|
| Tous      | Finalisation correction des bugs et dépôt du projet. |
| Cédric    | Création de la vidéo présentant les principales fonctionnalités de l'application. |
| Salim     | Mise à jour du README.md avec la liste des éventuels bugs restants. |

## Installation et utilisation

Pour utiliser l'application, suivez les étapes suivantes :  

1. Clonez ce repository :  
   ```bash
   git clone https://git.esi-bru.be/58497/4-prj-1-d-d-111-58091-58497.git

2. Accédez au dossier du projet :
   ```bash
   cd 4-prj-1-d-d-111-58091-58497/TraductionOCR/
   ```

3. Démarrez le projet en exécutant la commande 
   ```bash
   mvn clean install
   mvn javafx:run
   ```


## Problèmes connus de l'application

Lors de la réalisation des tests fonctionnels, nous avons constatés les problèmes suivants : 

- ...

## Retrospective

Nous avons constaté les différences suivantes entre le diagramme de classes imaginés au départ et l'implémentation réalisée : 

- ...


## SonarQube

Un premier network docker
```docker network create sonar-network```

Un conteneur docker SQ
```docker run -d --name sonarqube --network sonar-network -p 9000:9000 sonarqube:lts-community```

Exécuter les tests avec Jacoco qui génère un rapport utilisé par SQ
```mvn jacoco:report```

Lancer l'analyse SQ avec la commande suivante.
Adapter le dossier source (pwd avec le path complet de \traductionOCR)
```docker run --rm --network sonar-network -v "${pwd}:/usr/src" -e SONAR_HOST_URL="http://sonarqube:9000" -e SONAR_TOKEN="sqa_fe00cdb97dc378e7bdb00bf68fb84ba42d2576ed" sonarsource/sonar-scanner-cli ```

Consulter le rapport SQ sur http://localhost:9000 (s'assurer que le conteneur docker SQ tourne)
