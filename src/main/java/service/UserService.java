package service;

import domain.Prietenie;
import domain.Tuple;
import domain.Utilizator;
import exceptions.InexistentIdException;
import exceptions.RepositoryException;
import exceptions.ValidationException;
import repository.Repository;
import exceptions.DuplicateEntityException;
import util.observer.ChangeEvent;
import util.observer.ChangeEventType;
import util.observer.Observable;
import util.observer.Observer;
import validation.Validator;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * Service that manages the users of the network.
 */
public class UserService implements Observable<ChangeEvent> {
    private final Validator<Utilizator> validator;
    private final Repository<Long, Utilizator> repoUser;
    private final Repository<Tuple<Long, Long>, Prietenie> repoPrietenie;
    //Declara lista de observeri
    private final List<Observer<ChangeEvent>> observers = new ArrayList<>();

    /**
     * Creates the service.
     *
     * @param validator     validator used for the users
     * @param repoUser      repository of the users
     * @param repoPrietenie repository of the friendships
     */
    public UserService(Validator<Utilizator> validator,  Repository<Long, Utilizator> repoUser, Repository<Tuple<Long, Long>, Prietenie> repoPrietenie){
        this.validator = validator;
        this.repoUser = repoUser;
        this.repoPrietenie = repoPrietenie;
    }

    /**
     * Adds a new user.
     *
     * @param prenume the first name of the user
     * @param nume the last name of the user
     * @return the id given by the storage to the new user.
     * @throws ValidationException if the user data is not valid
     * @throws DuplicateEntityException if the storage reports that the user already exists
     * @throws RepositoryException if saving the user fails
     */
    public Long addUser(String prenume, String nume){
        Utilizator user = new Utilizator(null, prenume, nume);

        validator.validate(user);
        Utilizator exist = repoUser.save(user);
        if (exist != null){
            throw new DuplicateEntityException("ID ul utilizatorului exista deja in sistem!");
        }

        notifyObservers(new ChangeEvent(ChangeEventType.ADD));
        return user.getId();
    }

    /**
     * Removes the user with the given id, together with all of their friendships.
     *
     * @param id the id of the user to remove
     * @throws InexistentIdException if no user has the given id
     * @throws RepositoryException   if updating the storage fails
     */
    public void removeUser(Long id){

        Optional.ofNullable(repoUser.delete(id))
                .orElseThrow(() -> new InexistentIdException("Nu exista un user salvat cu acest id in sistem!"));

        repoPrietenie.findAll().stream()
                .filter(p -> Objects.equals(p.getIdUser1(), id) || Objects.equals(p.getIdUser2(), id))
                .forEach(p -> repoPrietenie.delete(p.getId()));

        notifyObservers(new ChangeEvent(ChangeEventType.DELETE));
    }

    /**
     * Returns all the users.
     * @return a list with all the users
     */
    public List<Utilizator> getAllUsers(){
        return repoUser.findAll();
    }

    /**
     * Finds a user by id
     * @param id the id of the user
     * @return the user, or null if it does not exist
     */
    public Optional<Utilizator> findAfterId(Long id){
        return Optional.ofNullable(repoUser.findOne(id));
    }

    /**
     * Finds all the users that satisfy a given condition
     * @param criteriu  the condition a user must satisfy
     * @return a list with all the users that satisfy the given condition
     */
    public List<Utilizator> cautaUtilizatori(Predicate<Utilizator> criteriu){
        return repoUser.findAll(criteriu);
    }

    @Override
    public void addObserver(Observer<ChangeEvent> observer) {
        observers.add(observer);
    }

    @Override
    public void removeObserver(Observer<ChangeEvent> observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers(ChangeEvent event) {
        observers.forEach(observer -> observer.update(event));
    }

    /**
     * Updates the names of an existing user.
     *
     * @param id      the id of the user
     * @param prenume the new first name
     * @param nume    the new last name
     * @throws ValidationException   if the new data is not valid
     * @throws InexistentIdException if no user has the given id
     * @throws RepositoryException   if updating the user fails
     */
    public void updateUser(Long id, String prenume, String nume) {
        Utilizator user = new Utilizator(id, prenume, nume);
        validator.validate(user);
        if (repoUser.update(user) != null) {
            throw new InexistentIdException("Nu exista un user salvat cu acest id in sistem!");
        }
        notifyObservers(new ChangeEvent(ChangeEventType.UPDATE));
    }
}
