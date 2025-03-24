# Traducteur

![Java](https://img.shields.io/badge/Java-ED8B00?style=flat&logo=openjdk&logoColor=white) ![SQLite](https://img.shields.io/badge/SQLite-003B57?style=flat&logo=sqlite&logoColor=white) ![Markdown](https://img.shields.io/badge/Markdown-000000?style=flat&logo=markdown&logoColor=white)    

## Auteurs

- Groupe D111
- g58091 Salim Benseddiq
- g58497 Cédric Timmermans

## Description du Projet

Un utilisateur se connecte (création de l'utilisateur s'il n'existe pas).
Dans une nouvelle fenêtre il peut sélectionner une image et traduire le contenu ou reprendre une traduction déjà faite.
Dans une dernière fenêtre, l'image originale est affichée avec sa traduction. 
La traduction peut être sauvée avec un nom de fichier.

La base de données sauvegarde la liste des fichiers sauvés par l'utilisateur et associe chaque traduction à l'image originale.

Base de données
1 table utiliateur (id, nom)
1 table fichiers traduits (id, user(utilisateur(id)), nom, lien fichier traduit, nom fichier original)


## Diagramme de Classe

Le diagramme de classe ci-dessous illustre la structure du modèle de l'application. 

![Diagramme de classe](./images/diagramme_classe.png)

## Choix de l'Architecture

L'architecture retenue pour ce projet est _model-view-controller_. 


## Plan de Tests Fonctionnels

Les tests fonctionnels élémentaires pour le projet sont les suivants :

- ...

## Calendrier Hebdomadaire des Tâches

### Semaine 1 - 6H

| Qui       | Description  
|--         | --
|Tous       | Analyse du projet. Diagramme de classe.
|Cédric     | Initialisation de Git. Plan de test fonctionnels.
|Salim      | Diagramme de classe. 

### Semaine 2 - 6H

| Qui       | Description  
|--         | --
|Alice      | Implémentation de la partie OCR
|Bob        | Implémentation de la base de données


### Semaine 3 - 6H
### Semaine 4 - 6H
### Semaine 5 - 6H
### Semaine 6 - 6H

...


## Installation et utilisation

Pour utiliser l'application, suivez les étape suivantes : 

1. Clonez ce repository :
   ```bash
   git clone ...
   ```

2. Démarrez le projet en exécutant la commande 
   ```bash
   mvn ...
   ```


## Problèmes connus de l'application

Lors de la réalisation des tests fonctionnels, nous avons constatés les problèmes suivants : 

- ...

## Retrospective

Nous avons constaté les différences suivantes entre le diagramme de classes imaginés au départ et l'implémentation réalisée : 

- ...


