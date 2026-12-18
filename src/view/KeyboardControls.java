package view;

import java.awt.event.ActionEvent;
import java.util.function.Consumer;
import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.KeyStroke;
import utils.AgentAction;

/** Installe des raccourcis Swing qui transmettent les actions au contrôleur. */
final class KeyboardControls {
    private KeyboardControls() {
    }

    static void bind(JComponent component, Consumer<AgentAction> actionConsumer) {
        bind(component, "UP", "snake-up", AgentAction.MOVE_UP, actionConsumer);
        bind(component, "W", "snake-up-w", AgentAction.MOVE_UP, actionConsumer);
        bind(component, "DOWN", "snake-down", AgentAction.MOVE_DOWN, actionConsumer);
        bind(component, "S", "snake-down-s", AgentAction.MOVE_DOWN, actionConsumer);
        bind(component, "LEFT", "snake-left", AgentAction.MOVE_LEFT, actionConsumer);
        bind(component, "A", "snake-left-a", AgentAction.MOVE_LEFT, actionConsumer);
        bind(component, "RIGHT", "snake-right", AgentAction.MOVE_RIGHT, actionConsumer);
        bind(component, "D", "snake-right-d", AgentAction.MOVE_RIGHT, actionConsumer);
    }

    private static void bind(JComponent component, String keyStroke, String actionName,
            AgentAction action, Consumer<AgentAction> actionConsumer) {
        component.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
            .put(KeyStroke.getKeyStroke(keyStroke), actionName);
        component.getActionMap().put(actionName, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                actionConsumer.accept(action);
            }
        });
    }
}
