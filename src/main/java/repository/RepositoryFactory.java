package repository;

import domain.CererePrietenie;
import domain.Prietenie;
import domain.Tuple;
import domain.Utilizator;
import exceptions.RepositoryException;
import validation.Validator;

import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Properties;
import java.util.function.Supplier;

/**
 * Factory that creates the repositories of the application.
 * It is the only class that knows the main.java.repository types.
 * The type of persistence and its parameters are read from config.properties.
 */
public class RepositoryFactory {
    private Properties prop = loadConfig();

    private Properties loadConfig(){
        Properties prop = new Properties();
        String path = "src/main/resources/config.properties";
        try(FileReader fisier = new FileReader(path, StandardCharsets.UTF_8)){
            prop.load(fisier);
        } catch (IOException e) {
            throw new RepositoryException("Eroare la citirea din fisierul: " + path ,e);
        }

        return prop;
    }

    private RepositoryType getType(){
        String text = getValue("repository.type");

        try {
            return RepositoryType.valueOf(text.trim());
        } catch (IllegalArgumentException e){
            throw new RepositoryException("Valorile permise sunt: MEMORY, FILE, DATABASE.\nValoarea introdusa: " + text, e);
        }
    }

    private String getValue(String key){
        String text = prop.getProperty(key);

        if (text == null){
            throw new RepositoryException("Cheia " + key + " lipseste din config.properties!");
        }

        return text.trim();
    }

    /**
     * Returns the page size read from the configuration.
     *
     * @return the page size read from the configuration
     * @throws RepositoryException if the key is missing or is not an integer.
     */
    public int getPageSize(){
        String size = getValue("page.size");

        try{
            return Integer.parseInt(size);
        } catch (NumberFormatException e){
            throw new RepositoryException("Dimensiunea paginii trebuie sa fie un numar intreg!", e);
        }
    }

    /**
     * Creates the main.java.repository of the users, for the configured persistence type.
     * @param validator validator used for the users
     * @return the main.java.repository of the users
     * @throws RepositoryException if the configuration file cannot be read,
     *                             a required key is missing or the persistence type is unknown
     */
    public Repository<Long, Utilizator> createUtilizatorRepository(Validator<Utilizator> validator){
        RepositoryType type = getType();
        Map<RepositoryType, Supplier<Repository<Long, Utilizator>>> repos = new HashMap<>();
        repos.put(RepositoryType.MEMORY, InMemoryRepository::new);
        repos.put(RepositoryType.FILE, () -> new UtilizatorFileRepository(getValue("file.utilizatori"), validator));
        repos.put(RepositoryType.DATABASE, () -> new UtilizatorDbRepository(validator,
                getValue("db.url"),getValue("db.user"),getValue("db.password")));

        return Optional.ofNullable(repos.get(type))
                .orElseThrow( () -> new RepositoryException("Tip de persistenta necunoscut: " + type))
                .get();
    }

    /**
     * Creates the paging main.java.repository for users
     *
     * @param validator validator used for users
     * @return empty if the persistence type isn't DATABASE
     * @throws RepositoryException if the persistence type is unknown
     */
    public Optional<PagingRepository<Long, Utilizator>> createUtilizatorPagingRepository(Validator<Utilizator> validator){
        RepositoryType type = getType();

        if (type != RepositoryType.DATABASE){
            return Optional.empty();

        }

        return Optional.of(new UtilizatorDbRepository(validator,
                getValue("db.url"),getValue("db.user"),getValue("db.password")));

    }

    /**
     * Creates the main.java.repository of the friendships, for the configured persistence type.
     *
     * @param validator validator used for the friendships
     * @return the main.java.repository of the friendships
     * @throws RepositoryException if the configuration file cannot be read,
     *                             a required key is missing or the persistence type is unknown
     */
    public Repository<Tuple<Long,Long>, Prietenie> createPrietenieRepository(Validator<Prietenie> validator){
        RepositoryType type = getType();
        Map<RepositoryType, Supplier<Repository<Tuple<Long,Long>, Prietenie>>> repos = new HashMap<>();

        repos.put(RepositoryType.MEMORY, InMemoryRepository::new);
        repos.put(RepositoryType.FILE, () -> new PrietenieFileRepository(getValue("file.prietenii"), validator));
        repos.put(RepositoryType.DATABASE, () -> new PrietenieDbRepository(validator,
                getValue("db.url"),getValue("db.user"),getValue("db.password")));

        return Optional.ofNullable(repos.get(type))
                .orElseThrow( () -> new RepositoryException("Tip de persistenta necunoscut: " + type))
                .get();
    }

    /**
     * Creates the paging main.java.repository for friendships
     *
     * @param validator validator used for friendship
     * @return empty if the persistence type isn't DATABASE
     * @throws RepositoryException if the persistence type is unknown
     */
    public Optional<FriendsPagingRepository> createPrieteniePagingRepository(Validator<Prietenie> validator){
        RepositoryType type = getType();

        if (type != RepositoryType.DATABASE){
            return Optional.empty();

        }

        return Optional.of(new PrietenieDbRepository(validator,
                getValue("db.url"),getValue("db.user"),getValue("db.password")));

    }

    /**
     * Creates the repository of the friend requests. It exists only for the DATABASE persistence.
     *
     * @param validator validator used for the requests
     * @return an empty Optional if the persistence type is not DATABASE
     * @throws RepositoryException if the configuration is wrong or a required key is missing
     */
    public Optional<Repository<Long, CererePrietenie>> createCererePrietenieRepository(
            Validator<CererePrietenie> validator) {
        if (getType() != RepositoryType.DATABASE) {
            return Optional.empty();
        }
        return Optional.of(new CererePrietenieDbRepository(validator,
                getValue("db.url"), getValue("db.user"), getValue("db.password")));
    }

}
