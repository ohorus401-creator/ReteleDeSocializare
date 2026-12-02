package util.observer;

/**
 * Event sent to the observers after the data was changed.
 */
public class ChangeEvent {
    private final ChangeEventType type;

    /**
     * Creates the event.
     *
     * @param type the kind of change
     */
    public ChangeEvent(ChangeEventType type) {
        this.type = type;
    }

    /**
     * Returns the kind of change.
     *
     * @return the type of the event
     */
    public ChangeEventType getType() {
        return type;
    }
}