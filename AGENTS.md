# AGENTS.md

## Vue d'ensemble
- Projet : Snake — Java, Swing
- Objectif : 
    - Finir le projet 
    - Donner ce qui est demandé dans l'énoncé
    - Après avoir ce qui est demandé s'amuser à ajouter des idées 
    - Appliquer les principes SOLID et les design pattern

## Structure du dépôt
- `src/` : code applicatif
- `explication.md` : Explication des choix d'implémentation de Codex

## Commandes essentielles

- Suppression des .class :`find . -name "*.class" -type f -delete`
- Compilation : `javac Main.java`
- exécution : `java Main`
- Tests : 
    - Compilation : `javac -d ../bin test/TestMouvementSnake.java`
    - Exécution : `java -cp ../bin test.TestMouvementSnake`


## Règles et limites et zones sensibles
- Ne jamais modifier sans mon accord : AGENTS.md
- Validation avant fin de tâche : exécuter les commandes de lint et de tests et corriger les échecs.
- Si il y ambiguité me demander avant de prendre une initiative
- Suivre scrupuleusement les patterns déjà implémentés
- Ne pas s'écarter de ce que dit l'énoncé si une de mes demandes s'écarte de l'énoncé fais le moi savoir avant de répondre à la demande  
- Consigner dans explication.md à chaque fin de tâches les choix, les bugs évitées avec ces choix, la liste des tâches effectuées.