package service;

import domain.CererePrietenie;
import domain.Prietenie;
import domain.StatusCerere;
import domain.Tuple;
import domain.Utilizator;
import exceptions.DuplicateEntityException;
import exceptions.InexistentIdException;
import exceptions.RepositoryException;
import exceptions.ValidationException;
import repository.Repository;
import util.observer.ChangeEvent;
import util.observer.ChangeEventType;
import util.observer.Observable;
import util.observer.Observer;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service that manages the friend requests between users.
 */
public class CererePrietenieService implements Observable<ChangeEvent> {
    private final Repository<Long, CererePrietenie> repoCereri;
    private final Repository<Long, Utilizator> repoUser;
    private final Repository<Tuple<Long, Long>, Prietenie> repoPrietenie;
    private final PrietenieService prietenieService;
    private final List<Observer<ChangeEvent>> observers = new ArrayList<>();

    /**
     * Creates the service.
     *
     * @param repoCereri       repository of the friend requests
     * @param repoUser         repository of the users
     * @param repoPrietenie    repository of the friendships
     * @param prietenieService service used to save the friendship when a request is approved
     */
    public CererePrietenieService(Repository<Long, CererePrietenie> repoCereri,
                                  Repository<Long, Utilizator> repoUser,
                                  Repository<Tuple<Long, Long>, Prietenie> repoPrietenie,
                                  PrietenieService prietenieService) {
        this.repoCereri = repoCereri;
        this.repoUser = repoUser;
        this.repoPrietenie = repoPrietenie;
        this.prietenieService = prietenieService;
    }

    //verifica daca utilizatorul exista
    private void exista(Long id) {
        Optional.ofNullable(repoUser.findOne(id))
                .orElseThrow(() -> new InexistentIdException("Utilizatorul cu id ul " + id + " nu exista!"));
    }

    //verifica daca exista o cerere de prietenie intre 2 useri a si b
    private boolean implicaPerechea(CererePrietenie c, Long a, Long b) {
        return (c.getFrom().equals(a) && c.getTo().equals(b))
                || (c.getFrom().equals(b) && c.getTo().equals(a));
    }

    /**
     * Sends a friend request. The request is saved with the status PENDING.
     *
     * @param from the id of the user who sends the request
     * @param to   the id of the user who receives the request
     * @throws IllegalArgumentException if one of the ids is null
     * @throws ValidationException      if the user sends the request to himself
     * @throws InexistentIdException    if one of the users does not exist
     * @throws DuplicateEntityException if the users are already friends or a PENDING request
     *                                  already exists between them, in any direction
     * @throws RepositoryException      if saving the request fails
     */
    public void sendRequest(Long from, Long to) {
        if (from == null || to == null) {
            throw new IllegalArgumentException("Id-urile nu pot fi nule!");
        }
        if (from.equals(to)) {
            throw new ValidationException(List.of("Nu poti trimite o cerere catre tine insuti!"));
        }
        exista(from);
        exista(to);

        Tuple<Long, Long> pereche = new Tuple<>(Math.min(from, to), Math.max(from, to));
        if (repoPrietenie.findOne(pereche) != null) {
            throw new DuplicateEntityException("Utilizatorii sunt deja prieteni!");
        }

        //verificam daca exista deja o cerere de prietenie initiata de unul dintre cei 2 useri
        boolean existaPending = repoCereri.findAll().stream()
                .anyMatch(c -> c.getStatus() == StatusCerere.PENDING && implicaPerechea(c, from, to));

        if (existaPending) {
            throw new DuplicateEntityException("Exista deja o cerere in asteptare intre cei doi utilizatori!");
        }

        repoCereri.save(new CererePrietenie(null, from, to, StatusCerere.PENDING, LocalDateTime.now()));
        notifyObservers(new ChangeEvent(ChangeEventType.ADD));
    }

    /**
     * Answers a request. Only the receiver can answer, and only once. If the request
     * is approved, the friendship is saved.
     *
     * @param requestId   the id of the request
     * @param responderId the id of the user who answers
     * @param accept      true to approve the request, false to reject it
     * @throws InexistentIdException    if the request does not exist
     * @throws ValidationException      if the user is not the receiver or the request was already answered
     * @throws DuplicateEntityException if the friendship already exists
     * @throws RepositoryException      if updating the request fails
     */
    public void respond(Long requestId, Long responderId, boolean accept) {
        CererePrietenie cerere = Optional.ofNullable(repoCereri.findOne(requestId))
                .orElseThrow(() -> new InexistentIdException("Cererea nu exista!"));

        //plasa de siguranata, in orice caz
        if (!cerere.getTo().equals(responderId)) {
            throw new ValidationException(List.of("Doar destinatarul poate raspunde la cerere!"));
        }
        if (cerere.getStatus() != StatusCerere.PENDING) {
            throw new ValidationException(List.of("Cererea a primit deja un raspuns!"));
        }

        //adauga prietenia daca raspunsul e approved
        if (accept) {
            prietenieService.addFriendship(cerere.getFrom(), cerere.getTo());
        }
        //se sedeaza statusul cererii
        cerere.setStatus(accept ? StatusCerere.APPROVED : StatusCerere.REJECTED);

        //se actualizeza statusul cererii in repository
        repoCereri.update(cerere);
        //se notifica schimbarea
        notifyObservers(new ChangeEvent(ChangeEventType.UPDATE));
    }

    /**
     * Returns the requests received by a user, the newest first.
     *
     * @param userId the id of the receiver
     * @return the requests sent to the user
     * @throws RepositoryException if reading the requests fails
     */
    public List<CererePrietenie> getReceivedRequests(Long userId) {
        return repoCereri.findAll().stream()
                .filter(c -> c.getTo().equals(userId))
                .sorted(Comparator.comparing(CererePrietenie::getDate).reversed())
                .collect(Collectors.toList());
    }

    /** {@inheritDoc} */
    @Override
    public void addObserver(Observer<ChangeEvent> observer) {
        observers.add(observer);
    }

    /** {@inheritDoc} */
    @Override
    public void removeObserver(Observer<ChangeEvent> observer) {
        observers.remove(observer);
    }

    /** {@inheritDoc} */
    @Override
    public void notifyObservers(ChangeEvent event) {
        observers.forEach(observer -> observer.update(event));
    }
}