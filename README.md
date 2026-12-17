# Game Snake

## Préréquis

Installer Java 

## Compilation 


```bash 
# Se mettre dans le dossier snake/src du projet dans le terminale
cd src 
```
et ensuite taper 
```bash
#Supprimer les fichiers .class
find . -name "*.class" -type f -delete
# Compiler le code
javac Main.java
```
## Exécution 
et ensuite entrer
```bash 
# Exécuter le programme
java Main
```
## Séance 3 : Pattern retenus

2. A la question 2. le pattern retenu est Fabrique abstraite.

4. A la question 4. le pattern retenu est Stratégie

## Règles de jeu

Les règles du jeu Snake multijoueur que l’on propose d’implémenter dans ce projet sont les suivantes
:
1. L’environnement est constitué d’un plateau constitué de cases libres et éventuellement de
cases de murs indestructibles. Une vue du plateau est présentée sur la figure 1.
2.  un agent snake est toujours composé d’une tête. Il peut aussi avoir des éléments de corps
qui le suivent.
3. Chaque tête d’agent snake sans corps se déplace d’une case à chaque tour dans la direction
de son choix.
4. Chaque tête d’agent snake possédant un corps se déplace d’une case à chaque tour dans une
direction qui ne peut jamais être l’opposée de la direction précédente.
5. Si un agent sort du plateau, il revient de l’autre côté car le plateau est sous la forme d’un
tore (cette situation intervient s’il n’y a pas de murs sur les côtés ou bien si un agent à la
possibilité de traverser les murs sans être éliminé).
6. Si la tête d’un agent snake se retrouve sur la position d’un mur ou bien de son propre corps,
il est directement éliminé.
7. Si la tête d’un agent snake se retrouve sur la position d’un autre snake (tête ou corps), celui
qui est de plus grande taille fait disparaître l’autre.
8. En cas de collision entre deux snakes de même taille, les deux snakes sont simultanément
éliminés.
9. Si la tête d’un agent snake se retrouve sur une pomme, son corps grandit d’une unité.
10. A chaque fois qu’un item est mangé par un agent, un nouvel item apparaît sur une case
libre : il s’agit d’un item spécial dans 25 % des cas, et d’une pomme dans les 75 % restants.
11. Un agent snake peut obtenir cet objet bonus en se déplaçant dessus. Il y a trois objets bonus
différents :
    * **a.** la balle jaune, rendant le snake malade pendant 20 tours de jeu. Lorsque le snake est malade, il ne peut plus manger de pommes ni d’items. Dans ce cas, s’il passe sur une pomme, celle-ci reste sur place.
    *  **b.** la balle violette, rendant le snake invincible pendant 20 tours de jeu. Lorsque le snake est invincible, il ne peut pas être mangé par un autre snake. De plus il n’est pas éliminé s’il rencontre un mur et peut traverser ce mur. En cas de collision avec un snake non invincible, le snake invincible survit et l’autre est éliminé.
    *  **c.** la boîte mystère, qui fait un effet aléatoire, correspondant à l’effet de la balle jaune ou de la balle violette.
12. Le jeu s’arrête si tous les agents snake sont éliminés du plateau
