package core.eventHandler;

import java.util.EventObject;

/**
 * Base class for domain events dispatched through an {@link EventHandler}.
 */
public abstract class AbstractEvent extends EventObject {
    private static final long serialVersionUID = -693549131041202966L;

    /**
     * Creates an event originating from the given source object.
     *
     * @param source object that emitted the event
     */
    protected AbstractEvent(Object source) {
        super(source);
    }

    /**
     * Dispatches this event to a registered listener target.
     *
     * @param target listener object registered for this event type
     */
    public abstract void sendTo(Object target);
}
