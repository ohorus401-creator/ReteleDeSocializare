package util.observer;

/**
 * Object that notifies its observers when something changes.
 *
 * @param <E> the type of the events it sends
 */
public interface Observable<E> {

    /**
     * Adds an observer.
     *
     * @param observer the observer to add
     */
    void addObserver(Observer<E> observer);

    /**
     * Removes an observer.
     *
     * @param observer the observer to remove
     */
    void removeObserver(Observer<E> observer);

    /**
     * Sends the event to all the observers.
     *
     * @param event the event to send
     */
    void notifyObservers(E event);
}