package model.strategy;

import java.util.Arrays;
import java.util.Comparator;
import java.util.PriorityQueue;

import model.DijkstraSnake;
import model.SnakeGame;
import utils.AgentAction;
import utils.FeaturesItem;
import utils.ItemType;
import utils.Position;

/**
 * Stratégie Dijkstra qui cherche la pomme atteignable la plus proche.
 * Le calcul est refait à chaque tour, puis seul le premier déplacement
 * du chemin trouvé est exécuté.
 */
public class BehaviourDijkstra implements BehaviourSnake {

    private static final AgentAction[] ACTIONS = {
        AgentAction.MOVE_UP,
        AgentAction.MOVE_DOWN,
        AgentAction.MOVE_RIGHT,
        AgentAction.MOVE_LEFT
    };

    // Chaque case est représentée avec cinq états possibles :
    // une arrivée depuis chaque direction, ou une direction initiale absente.
    private static final int DIRECTIONS_PAR_CASE = 5;
    private static final int AUCUNE_DIRECTION = 4;

    private DijkstraSnake snake;
    private final SnakeGame game;

    /** Utilisé pour un serpent créé sans contexte de jeu : il n'a pas de cible. */
    public BehaviourDijkstra(DijkstraSnake snake) {
        this(snake, null);
    }

    /** Le jeu fournit la carte et les items à la stratégie. */
    public BehaviourDijkstra(DijkstraSnake snake, SnakeGame game) {
        if (snake == null) {
            throw new IllegalArgumentException("Le serpent ne peut pas être null");
        }
        this.snake = snake;
        this.game = game;
    }

    public void setSnake(DijkstraSnake snake) {
        if (snake == null) {
            throw new IllegalArgumentException("Le serpent ne peut pas être null");
        }
        this.snake = snake;
    }

    @Override
    public void executeMove() {
        AgentAction prochaineAction = trouverPremiereActionVersPomme();

        // S'il n'y a pas de pomme atteignable, le serpent continue par une
        // action légale qui ne mène pas dans un mur, si le contexte est connu.
        if (prochaineAction == null) {
            prochaineAction = choisirActionDeSecours();
        }

        if (prochaineAction != null) {
            snake.move(prochaineAction);
        }
    }

    private AgentAction trouverPremiereActionVersPomme() {
        // Sans contexte de jeu, la stratégie ne connaît ni les murs ni les pommes.
        if (game == null || game.getFeatures_items() == null || snake.isSick()) {
            return null;
        }

        int largeur = game.getSizeX();
        int hauteur = game.getSizeY();
        if (largeur <= 0 || hauteur <= 0) {
            return null;
        }

        int nombreEtats = largeur * hauteur * DIRECTIONS_PAR_CASE;
        int[] distances = new int[nombreEtats];
        AgentAction[] premiereAction = new AgentAction[nombreEtats];
        Arrays.fill(distances, Integer.MAX_VALUE);

        // Les noeuds de la file sont ordonnés par distance cumulée.
        PriorityQueue<NoeudRecherche> file = new PriorityQueue<>(
            Comparator.comparingInt((NoeudRecherche noeud) -> noeud.distance)
                      .thenComparingInt(noeud -> noeud.idEtat)
        );

        Position tete = snake.getPositions().get(0);
        int directionInitiale = idDirection(snake.getLastAction());
        int idDepart = idEtat(tete.getX(), tete.getY(), directionInitiale, largeur);
        distances[idDepart] = 0;
        file.add(new NoeudRecherche(
            tete.getX(), tete.getY(), directionInitiale, 0, idDepart
        ));

        boolean[][] murs = game.get_walls();
        boolean serpentAvecCorps = snake.getPositions().size() > 1;

        while (!file.isEmpty()) {
            NoeudRecherche courant = file.poll();

            // Une meilleure route a pu être ajoutée après ce noeud.
            if (courant.distance != distances[courant.idEtat]) {
                continue;
            }

            // Dijkstra garantit que le premier item pomme extrait est le plus proche.
            if (courant.distance > 0 && estUnePomme(courant.x, courant.y)) {
                return premiereAction[courant.idEtat];
            }

            AgentAction directionPrecedente = actionDepuisId(courant.direction);
            for (AgentAction action : ACTIONS) {
                // Un serpent avec un corps ne peut pas revenir immédiatement
                // sur la case d'où il vient.
                if (serpentAvecCorps && estOpposee(action, directionPrecedente)) {
                    continue;
                }

                Position prochainePosition = prochainePosition(
                    courant.x, courant.y, action, largeur, hauteur
                );

                // Un serpent invincible peut traverser les murs.
                if (!snake.isInvincible() && estUnMur(murs, prochainePosition)) {
                    continue;
                }

                int prochaineDirection = idDirection(action);
                int prochainId = idEtat(
                    prochainePosition.getX(),
                    prochainePosition.getY(),
                    prochaineDirection,
                    largeur
                );
                int nouvelleDistance = courant.distance + 1;

                if (nouvelleDistance < distances[prochainId]) {
                    distances[prochainId] = nouvelleDistance;

                    // La première action est propagée depuis le départ ;
                    // les suivantes ne servent qu'à explorer le graphe.
                    premiereAction[prochainId] = courant.distance == 0
                        ? action
                        : premiereAction[courant.idEtat];

                    file.add(new NoeudRecherche(
                        prochainePosition.getX(),
                        prochainePosition.getY(),
                        prochaineDirection,
                        nouvelleDistance,
                        prochainId
                    ));
                }
            }
        }

        // Aucune pomme n'est atteignable avec les transitions autorisées.
        return null;
    }

    private boolean estUnePomme(int x, int y) {
        if (snake.isSick()) {
            return false;
        }
        for (FeaturesItem item : game.getFeatures_items()) {
            if (item.getItemType() == ItemType.APPLE
                    && item.getX() == x
                    && item.getY() == y) {
                return true;
            }
        }
        return false;
    }

    private boolean estUnMur(boolean[][] murs, Position position) {
        return murs != null
            && position.getX() < murs.length
            && position.getY() < murs[position.getX()].length
            && murs[position.getX()][position.getY()];
    }

    private Position prochainePosition(
            int x, int y, AgentAction action, int largeur, int hauteur) {
        switch (action) {
            case MOVE_UP:
                y--;
                break;
            case MOVE_DOWN:
                y++;
                break;
            case MOVE_LEFT:
                x--;
                break;
            case MOVE_RIGHT:
                x++;
                break;
            default:
                throw new IllegalArgumentException("Action inconnue : " + action);
        }

        // Le plateau est torique : chaque voisin passe par floorMod.
        return new Position(Math.floorMod(x, largeur), Math.floorMod(y, hauteur));
    }

    private AgentAction choisirActionDeSecours() {
        // Sans carte, privilégie la direction courante puis les autres actions.
        AgentAction derniereAction = snake.getLastAction();
        if (derniereAction != null && actionSecoursLegale(derniereAction)) {
            return derniereAction;
        }

        for (AgentAction action : ACTIONS) {
            if (actionSecoursLegale(action)) {
                return action;
            }
        }
        return null;
    }

    private boolean actionSecoursLegale(AgentAction action) {
        if (!snake.isLegalMove(action)) {
            return false;
        }
        if (game == null) {
            return true;
        }
        return snake.isInvincible()
            || !estUnMur(game.get_walls(), snake.getNextHeadPosition(action));
    }

    private boolean estOpposee(AgentAction action, AgentAction direction) {
        if (direction == null) {
            return false;
        }
        switch (direction) {
            case MOVE_UP:
                return action == AgentAction.MOVE_DOWN;
            case MOVE_DOWN:
                return action == AgentAction.MOVE_UP;
            case MOVE_LEFT:
                return action == AgentAction.MOVE_RIGHT;
            case MOVE_RIGHT:
                return action == AgentAction.MOVE_LEFT;
            default:
                return false;
        }
    }

    private int idEtat(int x, int y, int direction, int largeur) {
        return ((y * largeur + x) * DIRECTIONS_PAR_CASE) + direction;
    }

    private int idDirection(AgentAction action) {
        if (action == null) {
            return AUCUNE_DIRECTION;
        }
        switch (action) {
            case MOVE_UP:
                return 0;
            case MOVE_DOWN:
                return 1;
            case MOVE_RIGHT:
                return 2;
            case MOVE_LEFT:
                return 3;
            default:
                return AUCUNE_DIRECTION;
        }
    }

    private AgentAction actionDepuisId(int direction) {
        switch (direction) {
            case 0:
                return AgentAction.MOVE_UP;
            case 1:
                return AgentAction.MOVE_DOWN;
            case 2:
                return AgentAction.MOVE_RIGHT;
            case 3:
                return AgentAction.MOVE_LEFT;
            default:
                return null;
        }
    }

    @Override
    public String toString() {
        return "Dijkstra Behaviour";
    }

    /** Entrée typée et immuable de la file de priorité. */
    private static final class NoeudRecherche {
        private final int x;
        private final int y;
        private final int direction;
        private final int distance;
        private final int idEtat;

        private NoeudRecherche(
                int x, int y, int direction, int distance, int idEtat) {
            this.x = x;
            this.y = y;
            this.direction = direction;
            this.distance = distance;
            this.idEtat = idEtat;
        }
    }
}
