package model;

import model.observer.Observable;
import model.observer.Observer;
import java.util.ArrayList;
import java.util.List;

public abstract class Game implements Runnable, Observable{
    
    private Thread thread;
    protected int currentTurn; // qui permettra de compter le nombre de tours courant du jeu.
    private int maxTurn; // dont la valeur est prédéfinie au moment de la création du jeu via le constructeur de Game.
    private volatile boolean isRunning; // qui permet de savoir si le jeu a été mis en pause ou pas.
    private boolean gameFinished;
    private long speed;
    private List<Observer> observers = new ArrayList<>();

    public Game(int maxTurn){

        System.out.println("Appel au constructeur de Gameh");
        this.maxTurn = maxTurn;
        this.speed = 500;

    }

    public void launch(){
        if(thread != null && thread.isAlive()) return ;
        isRunning = true;
        thread = new Thread(this);
        thread.setDaemon(true);
        thread.start();
    }
    
    /*
        Méthode qui initialise le jeu en remettant le compteur du nombre
        de tours currentTurn à zéro, met isRunning à la valeur true et appelle la méthode
        abstraite void initializeGame(), non implémentée pour l’instant. Elle sera implémentée
        par les classes concrètes qui héritent de Game.
     */
    public void init(){
        
        System.out.println("Iinitialisation du jeu");
        currentTurn = 0;
        gameFinished = false;
        isRunning = true;
        initializeGame();
        notifyObservers();
    }

    public boolean maxTurnExceeds(){
        // currentTurn compte les tours déjà joués : à maxTurn, il ne faut
        // pas lancer un tour supplémentaire.
        return currentTurn >= maxTurn;
    }


    /*
        Méthode qui incrémente le compteur de tours du jeu et effectue
        un seul tour du jeu en appelant la méthode abstraite void takeTurn() si le jeu n’est
        pas terminé. Pour savoir si le jeu est terminé, on appelera la méthode abstraite boolean
        isGameOver() et on vérifiera si le nombre maximum de tours est atteint. Si le jeu est
        terminé, elle doit mettre le booléen isRunning à la valeur false puis faire appel à la
        méthode abstraite void gameOver() et qui permettra d’afficher un message de fin du
        jeu.
    */
    public void step(){
        if (gameFinished) {
            return ;
        }

        if (maxTurnExceeds() || isGameOver()) {
            finishGame();
            return ;
        }

        if (!isStepReady()) {
            return;
        }
        
        takeTurn();
        currentTurn++;

        // Vérifie aussi l'état produit par ce tour : une élimination du dernier
        // serpent ou l'atteinte de la limite arrête immédiatement la partie.
        if (maxTurnExceeds() || isGameOver()) {
            finishGame();
        } else {
            notifyObservers();
        }
    }

    private void finishGame() {
        if (gameFinished) {
            return;
        }
        gameFinished = true;
        isRunning = false;
        gameOver();
        notifyObservers();
    }
    /*
        Méthode qui met en pause le jeu en mettant le flag booléen isRunning à false.
    */
    public void pause(){
        Thread worker = thread;
    
        isRunning = false;
        
        if(worker == null ){
            return;
        }
        worker.interrupt();
        System.out.println("Le jeu est mis en pause");

        try { 
            worker.join();
        }catch(InterruptedException e){
            Thread.currentThread().interrupt();
            throw new IllegalStateException(
                "the error come from pause() in the class Game : impossible d'attendre l'arrêt du jeu", 
                e
            );
            
        }
        if (thread == worker){
            thread = null;
        }
    }

    /*
        Méthode qui lance le jeu en pas à pas avec la méthode step() tant que le flag booléen isRunning reste à true.
    */
    public void run(){
        
        System.out.println("Début du jeu :");
        while(isRunning){
            if (maxTurnExceeds() || isGameOver()) {
                step();
                break;
            }

            try {
                awaitStepReady();
            } catch (InterruptedException interrupted) {
                if (!isRunning) {
                    break;
                }
                continue;
            }
            if (!isRunning) {
                break;
            }

            step();
            if (!isRunning) {
                break;
            }
            try {
                Thread.sleep(speed);
            }catch(InterruptedException i){
                System.out.println("Un problème avec Thread Sleep");
                if(!isRunning){
                    break;
                }
            }
        }
    }

    /** Permet à certains jeux de refuser un pas manuel tant qu'il manque une action. */
    protected boolean isStepReady() {
        return true;
    }

    /** Point d'attente utilisé uniquement par le thread de jeu automatique. */
    protected void awaitStepReady() throws InterruptedException {
        // Par défaut, les jeux n'ont pas besoin d'attendre une action utilisateur.
    }
    
    public void play(){
        isRunning = true;
        launch();
        notifyObservers();
    }
    public void setSpeed(long speed){
        this.speed = speed;
    }
    public void addObserver(Observer obs){
        observers.add(obs);
    }
    public void deleteObserver(Observer obs){
        observers.remove(obs);
    }
    public void notifyObservers(){
        for(int i = 0; i < observers.size(); i++){
            observers.get(i).update(this, currentTurn);
        }
    }

    public void reinitialize(){
        init();
    }
    
    public abstract void  initializeGame();
    
    public abstract void takeTurn();

    // vérifie si le nombre maximum de tours est atteint
    public abstract boolean isGameOver(); 

    //affichage d'un message de fin de jeu 
    public abstract void gameOver(); 
}
