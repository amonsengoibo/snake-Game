# Snake : état d'avancement et choix

Ce document reprend les consignes de la séance 3 du sujet PDF et décrit l'implémentation actuelle. La stratégie Dijkstra, d'abord reportée, a depuis été implémentée à la demande.

## Architecture retenue

Le modèle reste séparé de l'affichage et des commandes :

- `SnakeGame` initialise le modèle et orchestre l'ordre des opérations d'un tour.
- `ItemManager` traite la collecte, les effets et l'apparition des items.
- `CollisionResolver` détermine les serpents éliminés ; `SnakeGame` applique ces résultats à ses listes de modèle et d'affichage.
- `Snake` contient l'état d'un agent : positions ordonnées de la tête vers la queue, dernière direction, comportement et états.
- `BehaviourSnake` représente l'interface Strategy. Chaque comportement décide comment le serpent choisit et exécute son action.
- `SnakeFactory` et `FactoryProvider` sélectionnent les types concrets et leur associent leur comportement.
- `ControllerSnakeGame` relie le modèle aux vues existantes `PanelSnakeGame`, `ViewSnakeGame` et `ViewCommand`.
- `TestMouvementSnake`, dans le package `test`, lance ce contrôleur avec le type `sequence`.

Les composants des patterns sont rangés dans des sous-paquets dédiés, sans y déplacer les classes clientes : `model.strategy` contient l'interface et les comportements, `model.factory` contient `SnakeFactory`, ses implémentations et `FactoryProvider`, `model.observer` contient `Observable` et `Observer`, et `view.state` contient les états de `ViewCommand`. `ViewCommand` reste dans `view`, tandis que les classes Snake créées par les factories restent dans `model`.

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

Après le déplacement, `SnakeGame.takeTurn()` délègue à `ItemManager` le traitement des items sous les têtes. Un serpent malade n'en consomme aucun, laissant l'item sur le plateau. Une pomme fait grandir le serpent via `Snake.eat()`. La balle jaune active la maladie, la balle violette active l'invincibilité, et la boîte mystère choisit l'un de ces deux effets au hasard. Chaque effet dure 20 tours. Après chaque pomme consommée, `ItemManager` tire au sort si un bonus apparaît sur une case libre ; `pitem` vaut 25 % dans cette implémentation. Consommer un item spécial ne déclenche pas l'apparition d'un autre. Les trois types spéciaux ont la même probabilité d'être choisis lorsque le tirage réussit. En complément, si aucun item ne reste après le traitement du tour et des collisions, une pomme est créée sur une case libre afin que les serpents aient toujours quelque chose à récolter.

Les états et durées sont portés par `Snake` et synchronisés dans `FeaturesSnake`, dont les booléens sont déjà utilisés par la vue pour afficher les effets. Le décompte diminue au début des tours ; un effet ramassé pendant un tour reste donc actif pour la résolution des collisions de ce tour et pour les tours suivants jusqu'à son expiration.

Après les déplacements et la collecte des items, `CollisionResolver` détermine les éliminations. Un serpent normal est éliminé s'il touche un mur ou son propre corps. Entre deux serpents, la règle de taille détermine lequel est éliminé (ou élimine les deux en cas d'égalité) ; l'invincibilité annule uniquement l'élimination du serpent protégé. Ainsi, si le plus petit est invincible, le plus grand n'est pas éliminé et les deux restent à leurs positions après déplacement. Le PDF ne précise pas de règle de rebond ou de séparation pour ce cas de chevauchement. L'invincibilité permet aussi de traverser les murs, mais ne protège pas de l'auto-collision.

`CollisionResolver` renvoie un masque d'élimination aligné sur la liste des serpents. `SnakeGame` retire ensuite les serpents et leurs fiches d'affichage en ordre inverse pour conserver l'alignement des indices. La partie se termine quand la liste est vide. Les positions des têtes sont comparées par coordonnées, pas par identité d'objets `Position`.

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

## Fonctionnalités déjà réalisées

- En mode `keyboard`, un tour nécessite une action utilisateur : `Step` sans action est ignoré et `Play` attend dans le thread du jeu. `Pause` interrompt cette attente ; les autres stratégies conservent leur cadence habituelle.
- `Game.step()` vérifie les conditions de fin avant et après chaque tour. Dès que tous les serpents sont éliminés ou que le nombre maximal de tours est atteint, le jeu arrête son exécution et appelle `gameOver()` une seule fois. La vérification après le tour couvre aussi les pas manuels ; la vérification avant le tour couvre une partie déjà terminée ou une limite atteinte avant le prochain pas.
- Chargement d'un plateau depuis un fichier de layout, avec murs, positions de départ des serpents et items initiaux.
- Interface Swing organisée selon MVC, commandes play/pause/step/restart et suivi des changements avec Observer.
- Déplacements Random, Sequence et Dijkstra ; déplacement torique et suivi du corps ; interdiction du demi-tour pour un serpent avec un corps.
- Croissance après consommation d'une pomme.
- Items spéciaux : maladie et invincibilité pendant 20 tours, boîte mystère avec l'un de ces deux effets au hasard, et apparition d'un bonus sur une case libre après une pomme consommée avec `pitem = 25 %`.
- Élimination par mur, auto-collision et collision avec un autre serpent ; arbitrage par taille, égalité et invincibilité ; fin de partie quand tous les serpents sont éliminés.
- Patterns Strategy, Factory, Observer et State, avec leurs composants rangés dans les sous-paquets dédiés.
- Réinitialisation du jeu et limite maximale de tours.

## Fonctionnalités restant à faire ou limites connues

- Ajouter des fichiers de test manuels pour les déplacements, les collisions, les effets de 20 tours, l'apparition aléatoire des items et la réinitialisation. `TestMouvementSnake` est une démonstration Swing, pas une suite de tests automatisés.
- Améliorer Dijkstra pour planifier en tenant compte du corps du serpent et des autres serpents ; actuellement, ces collisions sont traitées après le déplacement.
- Ajouter le mode choisi pour le TP 5 : choisir le layout avec une liste déroulante et contrôler un serpent au clavier. Ces fonctions sont détaillées dans la to-do list en fin de document.
- Le score, les vies, les niveaux et les nouveaux types d'items restent des extensions possibles, mais ne font pas partie des deux choix retenus pour le TP 5.
- Améliorer l'extensibilité des factories et des effets d'items : `FactoryProvider` et `ItemManager` utilisent encore des `switch` à mettre à jour lorsqu'on ajoute un type.

## Évolutions après la séance 3

Les règles de collisions, éliminations, effets spéciaux et fin de partie des séances suivantes ont été ajoutées à la demande de l'utilisateur. Elles dépassent le périmètre initial de la séance 3, mais suivent les règles actualisées dans `README.md`.

Pour le TP 5, l'utilisateur a retenu deux extensions : le choix du layout depuis une liste déroulante et le contrôle au clavier d'un serpent. Les exemples du sujet concernant le score, les vies ou les niveaux ne sont pas retenus pour le moment.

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
- [x] Déplacement des composants Strategy, Factory, Observer et State dans leurs sous-paquets dédiés, avec mise à jour des déclarations et imports.
- [x] Extraction de la gestion des items dans `ItemManager` et de la détection des éliminations dans `CollisionResolver`, en gardant `SnakeGame` comme orchestrateur.
- [x] Arrêt immédiat de la partie après un tour qui satisfait une condition de fin, avec un seul appel à `gameOver()` jusqu'à la prochaine initialisation.
- [x] Réapparition garantie d'une pomme lorsque le plateau ne contient plus aucun item, en choisissant une case libre après le déplacement et la résolution des éliminations.
- [x] Ajout de `KeyboardSnake`, de sa factory et de `BehaviourKeyboard`, avec transmission des actions par `KeyboardActionBuffer` sans dépendance Swing dans le modèle.
- [x] Liaison des flèches et de WASD dans les fenêtres de jeu et de commande, ainsi que du lanceur manuel `test.TestKeyboardSnake` sur `aloneNoWall.lay`.
- [x] En mode clavier uniquement, empêcher le compteur et les autres agents d'avancer sans action du joueur ; l'attente de `Play` est interruptible par `Pause`.

### Étapes ultérieures du sujet, hors séance 3

- [x] À la demande de l'utilisateur : règles de collision avec murs, auto-collision et autres serpents ; effets de maladie et d'invincibilité ; boîte mystère ; apparition probabiliste d'un bonus après consommation d'une pomme ; fin de partie si tous les serpents sont éliminés.
- [ ] Selon les choix du projet en séance 5 : stratégies plus avancées, mode interactif, score, niveaux ou autres extensions.

## Points faibles

### 1. Non-respect des principes SOLID

#### Points à améliorer
Dans l’ensemble, **SOLID est partiellement respecté**, mais pas encore de façon cohérente partout. Le fait d’avoir des sous-paquets par pattern aide à s’y retrouver ; à lui seul, il ne garantit pas SOLID.

| Principe | État actuel |
|---|---|
| **S — Responsabilité unique** | Les règles d'items et de collisions sont isolées dans `ItemManager` et `CollisionResolver`. `SnakeGame` orchestre toujours le tour et synchronise les fiches affichées. |
| **O — Ouvert/fermé** | Le pattern Strategy permet d’ajouter des comportements, mais [FactoryProvider.java](/home/etud/Bureau/M1_INFO/design_pattern/projet/snake/src/model/factory/FactoryProvider.java) doit être modifié pour chaque nouveau type de serpent. `ItemManager` a aussi un `switch` pour les effets des items. |
| **L — Substitution de Liskov** | Rien ne montre de violation évidente : les serpents concrets héritent de [Snake.java](/home/etud/Bureau/M1_INFO/design_pattern/projet/snake/src/model/Snake.java). C’est toutefois à vérifier si les sous-classes commencent à modifier les règles attendues par `Snake`. |
| **I — Ségrégation des interfaces** | Plutôt bien respecté : [BehaviourSnake.java](/home/etud/Bureau/M1_INFO/design_pattern/projet/snake/src/model/strategy/BehaviourSnake.java) et les interfaces Observer ont des rôles ciblés. Petit bémol : `SnakeFactory` demande à chaque factory deux variantes de création, avec une version utilisant `Position` et une autre `FeaturesSnake`. |
| **D — Inversion des dépendances** | Partiellement respecté : `Snake` utilise l’abstraction `BehaviourSnake`, et `Game` les interfaces Observer. `SnakeGame` dépend encore du `FactoryProvider` statique ; `ItemManager` dépend du `InputMap` concret. |

L'extraction de `ItemManager` et `CollisionResolver` réduit déjà les responsabilités de `SnakeGame`. Les points suivants à traiter, si souhaité, sont l'extensibilité des factories et des effets, puis l'inversion des dépendances autour du `FactoryProvider`.

#### Solutions

1. **Responsabilité unique — extraction réalisée**
`SnakeGame` reste le chef d'orchestre d'un tour : décrément des effets, déplacements, appel à `ItemManager`, appel à `CollisionResolver`, suppression des serpents éliminés et synchronisation des fiches affichées. Cette séparation évite que la classe du jeu porte aussi les détails des règles de placement d'items et de résolution des collisions.

`CollisionResolver` renvoie un masque d'indices au lieu de modifier directement les collections du jeu. `SnakeGame` peut ainsi retirer à la fois le serpent et sa fiche d'affichage, en ordre inverse ; cela évite de décaler les indices et d'associer une fiche au mauvais serpent. `ItemManager` travaille sur les listes courantes du modèle, ce qui garde le rendu et l'état du jeu synchronisés.


2. **Ouvert/fermé — amélioration restante**
Remplacer à terme le `switch` de `FactoryProvider` par un registre de fabriques et celui de `ItemManager` par des handlers ou stratégies d'effet enregistrés. L'ajout d'un type pourrait alors se faire sans modifier les sélecteurs existants.

3. **Substitution de Liskov — à surveiller**
Les sous-classes actuelles n'ont pas de contrat spécialisé qui semble contredire `Snake`. Il faudra conserver les préconditions de déplacement, de croissance et d'états si un type concret redéfinit ces méthodes.

4. **Ségrégation des interfaces — amélioration possible**
`SnakeFactory` expose les créations à partir d'une `Position` et d'un `FeaturesSnake`. Si certains clients n'utilisent qu'une forme, ces méthodes pourraient être séparées ou remplacées par une seule entrée de création.

5. **Inversion des dépendances — amélioration restante**
Injecter une factory dans `SnakeGame` au lieu d'appeler directement le `FactoryProvider` statique. Si la logique de carte évolue, `ItemManager` pourrait aussi recevoir une abstraction de plateau plutôt que l'`InputMap` concret.

## To-do list pour la suite

### TP 5 — fonctionnalités choisies

- [x] Ajouter dans l'interface Snake une liste déroulante avec les layouts disponibles ; le layout initial est présélectionné.
- [x] Relier le choix du layout au contrôleur et au modèle ; le changement arrête la partie en cours, réinitialise le jeu et redimensionne/rafraîchit la vue avec le nouveau plateau.
- [x] Ajouter `BehaviourKeyboard`, compatible avec `BehaviourSnake` et Strategy ; il consomme les actions transmises par un tampon sans dépendance Swing.
- [x] Relier les flèches et WASD au comportement via les vues et le contrôleur, sans placer de logique Swing dans le modèle.
- [x] Le tampon n'accepte qu'une action en attente à la fois ; `BehaviourKeyboard` ne déplace le serpent qu'une fois par tour et valide la direction avec `Snake.isLegalMove()`.
- [ ] Vérifier le redémarrage avec le layout sélectionné et les déplacements au clavier pendant les modes pas-à-pas et automatique.

Le lanceur manuel `test.TestKeyboardSnake` utilise `../layouts/aloneNoWall.lay` et le type `keyboard`. Depuis `src`, lancer `java -cp ../bin test.TestKeyboardSnake` après compilation. Il affiche un parcours manuel couvrant le changement de layout, les déplacements avec `Step` et `Play`, puis le redémarrage sur le layout choisi. Les flèches ou WASD déposent une action ; `Step` ne passe pas le tour sans action, et `Play` attend une action dans le thread du jeu avant de faire avancer un tour. `Pause` interrompt cette attente. Une direction opposée au dernier déplacement d'un serpent avec un corps est rejetée par `Snake.isLegalMove()`.

### Vérifications et améliorations ultérieures

- [ ] Ajouter des fichiers de test manuels pour les règles des séances 3 et 4, la réinitialisation, le choix du layout et le contrôle clavier.
- [ ] Améliorer éventuellement Dijkstra pour éviter le corps du serpent et les autres serpents pendant la planification.
- [ ] Reprendre les améliorations SOLID listées plus haut si l'ajout de comportements ou d'items rend les `switch` difficiles à maintenir.
- [ ] N'ajouter score, vies, niveaux ou nouveaux items que si ces extensions sont choisies ultérieurement.
