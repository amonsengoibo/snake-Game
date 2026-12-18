package model;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import utils.FeaturesItem;
import utils.ItemType;
import utils.Position;

/** Gère la collecte, les effets et l'apparition des items du jeu. */
public class ItemManager {

    private static final double P_ITEM = 0.25;
    private static final int DUREE_EFFET_TOURS = 20;

    private final InputMap inputMap;

    public ItemManager(InputMap inputMap) {
        if (inputMap == null) {
            throw new IllegalArgumentException("La carte ne peut pas être null");
        }
        this.inputMap = inputMap;
    }

    /** Traite au plus un item sous la tête de chaque serpent non malade. */
    public void processItems(List<Snake> snakes, List<FeaturesItem> items) {
        for (Snake snake : snakes) {
            if (snake.isSick()) {
                continue;
            }

            Position head = snake.getPositions().get(0);
            FeaturesItem consumedItem = findItemAt(items, head);
            if (consumedItem == null) {
                continue;
            }

            ItemType consumedType = consumedItem.getItemType();
            applyEffect(snake, consumedType);
            items.remove(consumedItem);
            if (consumedType == ItemType.APPLE) {
                maybeSpawnBonus(snakes, items);
            }
        }
    }

    /** Replace le dernier item consommé par une pomme sur une case disponible. */
    public void ensureCollectibleAvailable(List<Snake> snakes, List<FeaturesItem> items) {
        if (!items.isEmpty()) {
            return;
        }

        ArrayList<Position> freePositions = findFreePositions(snakes, items);
        if (freePositions.isEmpty()) {
            return;
        }

        Position position = freePositions.get(ThreadLocalRandom.current().nextInt(freePositions.size()));
        items.add(new FeaturesItem(position.getX(), position.getY(), ItemType.APPLE));
    }

    private FeaturesItem findItemAt(List<FeaturesItem> items, Position position) {
        for (FeaturesItem item : items) {
            if (item.getX() == position.getX() && item.getY() == position.getY()) {
                return item;
            }
        }
        return null;
    }

    private void applyEffect(Snake snake, ItemType itemType) {
        switch (itemType) {
            case APPLE:
                snake.eat();
                break;
            case SICK_BALL:
                snake.becomeSick(DUREE_EFFET_TOURS);
                break;
            case INVINCIBILITY_BALL:
                snake.becomeInvincible(DUREE_EFFET_TOURS);
                break;
            case BOX:
                if (ThreadLocalRandom.current().nextBoolean()) {
                    snake.becomeSick(DUREE_EFFET_TOURS);
                } else {
                    snake.becomeInvincible(DUREE_EFFET_TOURS);
                }
                break;
            default:
                throw new IllegalArgumentException("Type d'item inconnu : " + itemType);
        }
    }

    private void maybeSpawnBonus(List<Snake> snakes, List<FeaturesItem> items) {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        if (random.nextDouble() >= P_ITEM) {
            return;
        }

        ArrayList<Position> freePositions = findFreePositions(snakes, items);

        if (freePositions.isEmpty()) {
            return;
        }

        Position position = freePositions.get(random.nextInt(freePositions.size()));
        ItemType bonus = chooseSpecialItem(random);
        items.add(new FeaturesItem(position.getX(), position.getY(), bonus));
    }

    private ArrayList<Position> findFreePositions(List<Snake> snakes, List<FeaturesItem> items) {
        ArrayList<Position> freePositions = new ArrayList<>();
        boolean[][] walls = inputMap.get_walls();

        for (int x = 0; x < inputMap.getSizeX(); x++) {
            for (int y = 0; y < inputMap.getSizeY(); y++) {
                if (!walls[x][y] && !occupiedBySnake(snakes, x, y)
                        && !occupiedByItem(items, x, y)) {
                    freePositions.add(new Position(x, y));
                }
            }
        }
        return freePositions;
    }

    private boolean occupiedBySnake(List<Snake> snakes, int x, int y) {
        for (Snake snake : snakes) {
            for (Position position : snake.getPositions()) {
                if (position.getX() == x && position.getY() == y) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean occupiedByItem(List<FeaturesItem> items, int x, int y) {
        for (FeaturesItem item : items) {
            if (item.getX() == x && item.getY() == y) {
                return true;
            }
        }
        return false;
    }

    private ItemType chooseSpecialItem(ThreadLocalRandom random) {
        ItemType[] specialItems = {
            ItemType.BOX,
            ItemType.SICK_BALL,
            ItemType.INVINCIBILITY_BALL
        };
        return specialItems[random.nextInt(specialItems.length)];
    }
}
