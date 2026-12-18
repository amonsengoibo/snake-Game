package model.strategy;

import utils.AgentAction;

/** Tampon sans dépendance Swing pour transmettre une action au serpent clavier. */
public class KeyboardActionBuffer {
    private AgentAction pendingAction;

    /** Accepte au plus une action en attente ; les répétitions sont ignorées. */
    public synchronized boolean submit(AgentAction action) {
        if (action == null || pendingAction != null) {
            return false;
        }
        pendingAction = action;
        notifyAll();
        return true;
    }

    public synchronized AgentAction consume() {
        AgentAction action = pendingAction;
        pendingAction = null;
        return action;
    }

    public synchronized boolean hasPendingAction() {
        return pendingAction != null;
    }

    /** Attend une action sans bloquer l'interface Swing. */
    public synchronized void awaitAction() throws InterruptedException {
        while (pendingAction == null) {
            wait();
        }
    }

    public synchronized void clear() {
        pendingAction = null;
    }
}
