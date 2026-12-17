package core.eventHandler;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;

/**
 * Lightweight event bus managing listener registration and dispatching of {@link AbstractEvent} instances.
 */
public class EventHandler {

    private final Map<Class<? extends AbstractEvent>, Set<Object>> registry = new HashMap<>();

    /**
     * Dispatches an event to all listeners registered for its concrete event class.
     *
     * @param event event to broadcast (ignored if {@code null})
     */
    public void send(AbstractEvent event) {
        if (event == null) return;
        Set<Object> l = registry.get(event.getClass());
        if (l == null) return;
        for (Object o : l) {
            event.sendTo(o);
        }
    }

    /**
     * Registers a listener for a specific event type.
     *
     * @param whichEventType concrete event class to subscribe to
     * @param listener       listener instance to notify
     */
    public void registerListener(Class<? extends AbstractEvent> whichEventType, Object listener) {
        if (whichEventType == null || listener == null) return;
        Set<Object> set = registry.computeIfAbsent(whichEventType, k -> new CopyOnWriteArraySet<>());
        set.add(listener);
    }

    /**
     * Unregisters a listener from a specific event type.
     *
     * @param whichEventType concrete event class to unsubscribe from
     * @param listener       listener instance to remove
     */
    public void unregisterListener(Class<? extends AbstractEvent> whichEventType, Object listener) {
        if (whichEventType == null || listener == null) return;
        Set<Object> set = registry.get(whichEventType);
        if (set == null) return;
        set.remove(listener);
    }
}
