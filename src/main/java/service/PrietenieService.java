package service;

import domain.Prietenie;
import domain.Tuple;
import domain.Utilizator;
import exceptions.DuplicateEntityException;
import exceptions.InexistentIdException;
import exceptions.RepositoryException;
import exceptions.ValidationException;
import repository.Repository;
import validation.Validator;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

/**
 * Service that manages the friendships between users.
 */
public class PrietenieService {
    private final Validator<Prietenie> validator;
    private final Repository<Tuple<Long, Long>, Prietenie> repoPrietenie;
    private final Repository<Long, Utilizator> repoUser;

    /**
     * Creates the main.java.service.
     *
     * @param validator validator used for the friendships
     * @param repoPrietenie main.java.repository of the friendships
     * @param repoUser main.java.repository of the users
     */
    public PrietenieService(Validator<Prietenie> validator, Repository<Tuple<Long,Long>, Prietenie> repoPrietenie, Repository<Long, Utilizator> repoUser) {
        this.validator = validator;
        this.repoPrietenie = repoPrietenie;
        this.repoUser = repoUser;
    }

    private void exista(Long id){
        Optional.ofNullable(repoUser.findOne(id))
                .orElseThrow( () -> new InexistentIdException("Utilizatorul cu id ul " + id + " nu exista!") );
    }

    /**
     * Adds a friendship between two registered users.
     * @param id1 the id of the first user
     * @param id2 the id of the second user
     * @throws ValidationException if the ids are null, not positive or equal
     * @throws InexistentIdException if one of the users doesn't exist
     * @throws DuplicateEntityException if the friendship already exists
     * @throws RepositoryException if saving the friendship fails
     */
    public void addFriendship(Long id1, Long id2){
        Prietenie p = new Prietenie(id1, id2, LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES));
        validator.validate(p);

        exista(id1);
        exista(id2);

        if( repoPrietenie.save(p) != null ){
            throw new DuplicateEntityException("Prietenia dintre cei 2 utilizatori este deja inregistrata!");
        }
    }

    /**
     * Deletes a friendship between two users.
     * @param id1 the id of the first user
     * @param id2 the id of the second user
     * @throws ValidationException if the ids are null, not positive or equal
     * @throws InexistentIdException if one of the users or the friendship does not exist
     * @throws RepositoryException if updating the storage fails
     */
    public void removeFriendship(Long id1, Long id2){
        Prietenie p = new Prietenie(id1, id2, LocalDateTime.now());
        validator.validate(p);

        exista(id1);
        exista(id2);

        Optional.ofNullable(repoPrietenie.delete(p.getId()))
                .orElseThrow(() -> new InexistentIdException("Prietenia nu exista!"));
    }

    /**
     * Removes every friendship that refers to a user who does not exist.
     * Meant to be called once at startup, after both repositories are loaded.
     *
     * @throws RepositoryException if updating the storage fails
     */
    public void removeOrphanFriendships() {
        repoPrietenie.findAll().stream()
                .filter(p -> repoUser.findOne(p.getIdUser1()) == null || repoUser.findOne(p.getIdUser2()) == null)
                .forEach(p -> { repoPrietenie.delete(p.getId());}
                );
    }

    /**
     * Returns all the friendships.
     * @return a list with all the friendships
     */
    public List<Prietenie> getAllFriendships(){
        return repoPrietenie.findAll();
    }
}
