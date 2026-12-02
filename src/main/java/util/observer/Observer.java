package util.observer;

/**
 * Observer that is notified when an observable changes.
 *
 * @param <E> the type of the event
 */
public interface Observer<E> {

    /**
     * Called when the observable sends an event.
     *
     * @param event the event that happened
     */
    void update(E event);
}