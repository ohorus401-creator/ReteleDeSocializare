package domain;

import java.time.LocalDateTime;

/**
 * A friend request sent from one user to another.
 */
public class CererePrietenie extends Entity<Long> {
    private final Long from;
    private final Long to;
    private StatusCerere status;
    private final LocalDateTime date;

    /**
     * Creates a friend request.
     *
     * @param id     the id of the request, null before it is saved
     * @param from   the id of the user who sends the request
     * @param to     the id of the user who receives the request
     * @param status the status of the request
     * @param date   the date and time when the request was sent
     */
    public CererePrietenie(Long id, Long from, Long to, StatusCerere status, LocalDateTime date) {
        setId(id);
        this.from = from;
        this.to = to;
        this.status = status;
        this.date = date;
    }

    /**
     * Returns the id of the sender.
     *
     * @return the id of the user who sent the request
     */
    public Long getFrom() {
        return from;
    }

    /**
     * Returns the id of the receiver.
     *
     * @return the id of the user who received the request
     */
    public Long getTo() {
        return to;
    }

    /**
     * Returns the status.
     *
     * @return the status of the request
     */
    public StatusCerere getStatus() {
        return status;
    }

    /**
     * Changes the status.
     *
     * @param status the new status
     */
    public void setStatus(StatusCerere status) {
        this.status = status;
    }

    /**
     * Returns the date.
     *
     * @return the date and time when the request was sent
     */
    public LocalDateTime getDate() {
        return date;
    }
}