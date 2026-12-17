# Séance 3 — Snake : état d'avancement et choix

Ce document reprend les consignes de la séance 3 du sujet PDF et décrit l'implémentation actuelle. La stratégie Dijkstra, d'abord reportée, a depuis été implémentée à la demande.

## Architecture retenue

Le modèle reste séparé de l'affichage et des commandes :

- `SnakeGame` contient les serpents, les fiches d'affichage, les items et la logique d'un tour.
- `Snake` contient l'état d'un agent : positions ordonnées de la tête vers la queue, dernière direction, comportement et états.
- `BehaviourSnake` représente l'interface Strategy. Chaque comportement décide comment le serpent choisit et exécute son action.
- `SnakeFactory` et `FactoryProvider` sélectionnent les types concrets et leur associent leur comportement.
- `ControllerSnakeGame` relie le modèle aux vues existantes `PanelSnakeGame`, `ViewSnakeGame` et `ViewCommand`.
- `TestMouvementSnake`, dans le package `test`, lance ce contrôleur avec le type `sequence`.

Le type de serpent par défaut reste `random`. Le constructeur de `ControllerSnakeGame` accepte aussi un type explicite, par exemple `sequence`. Le contrôleur ne contient pas la logique de déplacement.

Les factories ont une surcharge de création qui reçoit le `SnakeGame` courant. Les comportements Random et Sequence n'en ont pas besoin et utilisent les méthodes historiques. La factory Dijkstra transmet ce contexte à `BehaviourDijkstra`, qui en a besoin pour lire les murs et les pommes.

## Déplacement et choix des actions

### Positions du serpent

La première entrée de `Snake.positions` est la tête ; la dernière est la queue. Pour avancer, `Snake.move()` mémorise l'ancienne position de la queue, calcule la nouvelle tête, puis fait avancer les segments en partant de la queue. Les positions des segments sont copiées pour éviter que plusieurs parties du corps partagent le même objet mutable.

Les coordonnées de la tête utilisent `Math.floorMod`. Quand elle quitte un bord, elle réapparaît donc de l'autre côté du plateau, conformément au déplacement torique demandé.

### Actions légales

`Snake.isLegalMove()` refuse une action nulle. Un serpent d'une seule case peut choisir librement sa direction. Un serpent avec un corps ne peut pas prendre immédiatement la direction opposée à son dernier mouvement. `Snake.move()` met à jour le champ `lastAction` et la valeur correspondante de `FeaturesSnake`, pour que la validation du prochain tour et l'affichage utilisent la même direction.

### Comportement aléatoire

`BehaviourRandomSnake` construit la liste des directions légales puis en choisit une. Ce choix évite de tirer plusieurs directions invalides avant d'en obtenir une valable.

`ThreadLocalRandom.current()` est utilisé pour le tirage : il évite de créer un nouvel objet `Random` à chaque tour et convient à un choix de direction sans besoin cryptographique. La liste étant déjà filtrée, le tirage choisit directement une action autorisée.

### Items, effets et collisions

Après le déplacement, `SnakeGame.takeTurn()` regarde l'item sur la case de la tête. Un serpent malade n'en consomme aucun, laissant l'item sur le plateau. Une pomme fait grandir le serpent via `Snake.eat()`. La balle jaune active la maladie, la balle violette active l'invincibilité, et la boîte mystère choisit l'un de ces deux effets au hasard. Chaque effet dure 20 tours. Après chaque item consommé, le modèle crée un item sur une case libre : 25 % de chance d'un item spécial, sinon une pomme. Les trois types spéciaux ont la même probabilité d'être choisis.

Les états et durées sont portés par `Snake` et synchronisés dans `FeaturesSnake`, dont les booléens sont déjà utilisés par la vue pour afficher les effets. Le décompte diminue au début des tours ; un effet ramassé pendant un tour reste donc actif pour la résolution des collisions de ce tour et pour les tours suivants jusqu'à son expiration.

Après les déplacements et la collecte des items, `SnakeGame` résout les collisions. Un serpent normal est éliminé s'il touche un mur ou son propre corps. Entre deux serpents non invincibles, le plus grand survit et élimine le plus petit ; deux serpents de même taille sont éliminés simultanément. Pour rendre l'immunité concrète et éviter deux serpents superposés, lorsqu'un serpent invincible entre en collision avec un serpent non invincible, l'invincible survit et l'autre est éliminé. Deux serpents invincibles survivent à leur collision. L'invincibilité protège des murs et des autres serpents, mais pas de l'auto-collision.

Les serpents éliminés sont retirés ensemble des listes de modèle et d'affichage, en ordre inverse pour conserver l'alignement des indices. La partie se termine quand la liste est vide. Les positions des têtes sont comparées par coordonnées, pas par identité d'objets `Position`.

## Type Sequence et démonstration MVC

`SequenceSnake` est un type concret de `Snake`. Sa factory installe `BehaviourSequence`, conformément au pattern Strategy. `FactoryProvider` expose ce type sous le nom `sequence`.

La séquence de démonstration suit un rectangle de 10 cases vers la droite, 4 vers le bas, 10 vers la gauche, puis 4 vers le haut. Elle est conçue pour `layouts/aloneNoWall.lay` : depuis le serpent situé en `(4,2)`, elle atteint la pomme située en `(14,6)`, puis recommence le parcours. La stratégie ignore une action si elle est illégale et borne le nombre d'essais à la longueur de sa séquence.

Le lanceur `src/test/TestMouvementSnake.java` utilise `SwingUtilities.invokeLater` et construit `ControllerSnakeGame` avec le layout de démonstration et le type `sequence`. L'affichage passe donc par les composants MVC déjà présents, et les boutons de commande permettent de faire un pas ou de lancer le jeu.

## Stratégie Dijkstra

Cette section rassemble les choix d'implémentation et les bugs qu'ils évitent. Le code concerné se trouve principalement dans `BehaviourDijkstra`, avec l'injection du modèle par `SnakeFactory`, `DijkstraSnakeFactory` et `SnakeGame`.

### Objectif et déroulement d'un tour

À chaque appel à `executeMove()`, le comportement cherche la pomme atteignable la plus proche depuis la tête actuelle. Il exécute seulement la première action du chemin. Au tour suivant, il recalcule le chemin avec les positions et items actuels.

Le recalcul évite de suivre jusqu'au bout un ancien chemin après que la pomme visée a été mangée ou que l'état du jeu a changé. Quand aucune pomme n'est atteignable, la stratégie choisit une action légale qui ne mène pas dans un mur. Sans contexte de jeu, elle n'a pas accès aux pommes ni aux murs et utilise alors une action légale de secours.

### Représentation du graphe

- Chaque case est une position possible de la tête.
- Chaque action (`UP`, `DOWN`, `LEFT`, `RIGHT`) crée une transition vers la case voisine.
- Les transitions coûtent toutes 1, car chaque action correspond à un déplacement d'une case.
- `Math.floorMod` relie les bords opposés, conformément au plateau torique.
- Une case murale est ignorée pendant l'exploration.
- Le but de recherche est toute case contenant une `APPLE`. Le premier but extrait de la file est la pomme atteignable au coût minimal.

### État directionnel

Une case seule ne suffit pas à représenter l'état de recherche : les déplacements permis dépendent aussi de la dernière direction. L'identifiant d'état combine donc `(x, y, direction)`, avec cinq variantes par case : les quatre directions d'arrivée et `AUCUNE_DIRECTION`.

Cette représentation permet à Dijkstra d'écarter un demi-tour depuis chaque état lorsque le serpent possède un corps. Un serpent d'une seule case conserve la règle du modèle et peut changer librement de direction. Sans cette dimension directionnelle, deux chemins qui arrivent sur la même case mais avec des directions différentes seraient confondus ; l'algorithme pourrait alors éliminer un chemin valide ou en conserver un qui impose un demi-tour.

### File de priorité et distances

La file est déclarée `PriorityQueue<NoeudRecherche>`. Chaque nœud contient la position, la direction d'arrivée, la distance cumulée et l'identifiant de l'état. Un `Comparator` trie les nœuds par distance puis par identifiant pour départager les distances égales.

Les distances sont initialisées à `Integer.MAX_VALUE`, à l'exception de l'état de départ qui vaut zéro. Une transition met à jour une distance uniquement si elle propose un coût plus faible. Lorsqu'un ancien nœud reste dans la file après une amélioration, le contrôle `courant.distance != distances[courant.idEtat]` l'ignore.

### Première action du chemin

Un tableau mémorise la première action nécessaire pour atteindre chaque état. Lors de la première transition depuis le départ, l'action courante devient la première action. Pour les transitions suivantes, le nœud propage cette même action. Une fois la cible atteinte, le serpent n'a donc besoin d'exécuter qu'un seul pas ; il n'est pas nécessaire de conserver tout le chemin.

### Contexte fourni par les factories

Le comportement a besoin de lire les pommes, les murs et les dimensions du jeu. `SnakeFactory` propose donc des surcharges qui reçoivent le `SnakeGame`. Les méthodes par défaut transmettent les créations Random et Sequence à leurs méthodes existantes. `DijkstraSnakeFactory` redéfinit les surcharges contextualisées pour construire `BehaviourDijkstra(snake, game)`. `SnakeGame.addSnake()` appelle cette création contextualisée.

Ce choix garde la dépendance à l'environnement dans le modèle et la factory. Le contrôleur et les vues n'interviennent pas dans le calcul du chemin.

### Bugs évités par ces choix

| Choix | Bug évité |
|---|---|
| `PriorityQueue<NoeudRecherche>` au lieu d'une `PriorityQueue` brute | Évite l'avertissement de type safety et l'ajout accidentel d'un objet qui n'est pas un nœud de recherche. |
| Distance stockée dans `NoeudRecherche` et comparateur explicite | Évite de trier les positions selon `Position.cout_distance`, qui était toujours à zéro et n'était pas renseigné. La classe `Position` ne prétend donc plus être naturellement ordonnée par un coût Dijkstra. |
| Identifiant entier calculé depuis `(x, y, direction)` | Évite d'utiliser `Position` comme clé de `HashMap` ou de `HashSet` alors que son `equals(Position)` ne redéfinit pas `equals(Object)` et qu'elle ne fournit pas `hashCode()`. |
| État `(x, y, direction)` | Évite de fusionner des arrivées ayant des actions suivantes différentes et de violer la règle du demi-tour. |
| Distances à `Integer.MAX_VALUE` et relaxation seulement si le coût baisse | Évite de considérer les cases non visitées comme déjà atteintes et limite les réinsertions inutiles dans la file. |
| Vérification des nœuds périmés extraits de la file | Évite d'explorer à nouveau une entrée dont la distance a été améliorée depuis son insertion. |
| Recherche parmi les pommes actuellement présentes, à chaque tour | Évite de garder une cible déjà consommée ou devenue obsolète. |
| Nombre d'essais de secours borné et liste finie d'actions | Évite une boucle infinie si aucune direction légale n'est disponible. |
| Contexte fourni par les factories, avec surcharge par défaut | Permet à Dijkstra de lire la carte tout en gardant Random et Sequence compatibles avec le contrat existant de `SnakeFactory`. |

### Limites connues de Dijkstra

Dijkstra ne modélise pas le corps du serpent ni les autres serpents comme obstacles ; le modèle résout ces collisions après le déplacement. Un serpent malade ne planifie pas de route vers une pomme qu'il ne peut pas manger. Un serpent invincible peut inclure les murs dans ses chemins et les traverser. Si aucune pomme n'est atteignable, la stratégie tente un mouvement légal ; si aucun n'existe, elle reste immobile.

Depuis `src`, compilation et lancement :

```bash
javac -d ../bin test/TestMouvementSnake.java
java -cp ../bin test.TestMouvementSnake
```

Les chemins d'images, d'icônes et de layout du projet sont relatifs au dossier `src`, d'où cette consigne sur le dossier courant.

## Évolutions après la séance 3

Les règles de collisions, éliminations, effets spéciaux et fin de partie des séances suivantes ont été ajoutées à la demande de l'utilisateur. Elles dépassent le périmètre initial de la séance 3, mais suivent les règles actualisées dans `README.md`.

La limite de tours générique a été ajustée pour arrêter le jeu après exactement `maxTurn` tours : le test utilise `currentTurn >= maxTurn`, car `currentTurn` compte les tours déjà joués.

Le serpent Sequence reste le comportement déterministe utilisé par le lanceur MVC `TestMouvementSnake`. Dijkstra peut aussi être sélectionné comme type dans `ControllerSnakeGame`.

## Vérification

Toutes les sources, y compris `Main` et le lanceur MVC, compilent avec `javac -d /tmp/snake-build $(find src -name '*.java' -print)`. Un contrôle du modèle sans interface a parcouru 14 tours avec le type Dijkstra et confirmé que la tête atteint `(14,6)`, que la taille du serpent passe à 2 et que la pomme est retirée. L'interface Swing n'a pas été lancée pendant cette vérification ; elle doit être démarrée dans une session de bureau avec les ressources du projet présentes.

## Liste des tâches et attribution

Les attributions ci-dessous sont établies d'après l'historique de nos échanges et l'état des fichiers ; elles ne constituent pas une analyse de l'historique Git.

### Travail déjà réalisé par l'utilisateur

- [x] Mise en place initiale du projet Java et de son organisation en packages.
- [x] Architecture générale `Game`, l'observateur, les contrôleurs, les vues Swing et le chargement des layouts.
- [x] Modèle initial de `Snake`, `FeaturesSnake`, `FeaturesItem`, ainsi que les actions et couleurs partagées.
- [x] Premiers comportements et factories, dont le comportement aléatoire, et décision d'utiliser Strategy et une fabrique pour créer les serpents.
- [x] Squelette de la stratégie Dijkstra et volonté de la développer séparément.
- [x] Règles du jeu ajoutées au README et échanges sur la réinitialisation.

### Travail effectué à la demande de l'utilisateur

- [x] Correction du déplacement du corps : les segments suivent l'ancienne position du segment précédent.
- [x] Synchronisation de la dernière action et application de la règle de demi-tour aux serpents avec un corps.
- [x] Croissance à la queue après consommation d'une pomme et retrait de cette pomme dans `SnakeGame`.
- [x] Sélection aléatoire uniquement parmi les actions légales avec `ThreadLocalRandom`.
- [x] Ajout du type `SequenceSnake`, de `BehaviourSequence` et de `SequenceSnakeFactory`, puis enregistrement dans `FactoryProvider`.
- [x] Ajout de la sélection du type de serpent dans `SnakeGame` et `ControllerSnakeGame`, tout en gardant `random` comme valeur par défaut.
- [x] Déplacement de `TestMouvementSnake` dans le package `test` et branchement sur les vues MVC existantes.
- [x] Correction de la limite maximale de tours pour ne pas exécuter un tour de trop.
- [x] Implémentation de Dijkstra vers la pomme atteignable la plus proche, avec murs, plateau torique, contrainte de direction et premier mouvement du chemin.
- [x] Création de ce document d'explication et de suivi.

### Étapes ultérieures du sujet, hors séance 3

- [x] À la demande de l'utilisateur : règles de collision avec murs, auto-collision et autres serpents ; effets de maladie et d'invincibilité ; boîte mystère ; apparition d'un nouvel item après collecte ; fin de partie si tous les serpents sont éliminés.
- [ ] Selon les choix du projet en séance 5 : stratégies plus avancées, mode interactif, score, niveaux ou autres extensions.
