package repository;

import domain.Entity;
import exceptions.RepositoryException;
import exceptions.ValidationException;
import validation.Validator;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * Repository that keeps the entities in memory and also in a text file, one
 * entity per line. The data is loaded at creation and the file is rewritten
 * after every successful save, update or delete.
 *
 * @param <ID> the type of the id of the entities
 * @param <E>  the type of the entities
 */
public abstract class AbstractFileRepository<ID, E extends Entity<ID>> extends InMemoryRepository<ID, E> {
    private final String fileName;
    private final Validator<E> validator;
    /**
     * Converts a line of the file to an entity.
     *
     * @param line a line of the file
     * @return the entity described by the line
     * @throws RepositoryException if the line has a wrong format
     */
    protected abstract E extractEntity(String line);
    /**
     * Converts an entity to a line of the file.
     *
     * @param entity the entity to convert
     * @return the line that represents the entity
     */
    protected abstract String createEntityAsString(E entity);

    /**
     * Creates the main.java.repository and loads the entities from the file. If the file
     * does not exist, the main.java.repository starts empty. Invalid lines are reported
     * and skipped.
     *
     * @param fileName  the name of the file
     * @param validator validator applied to the entities read from the file
     * @throws RepositoryException if the file exists but cannot be read
     */
    public AbstractFileRepository(String fileName, Validator<E> validator) {
        this.fileName = fileName;
        this.validator = validator;
        loadFromFile();
    }

    private void saveOnFile(){
        List<String> linii = findAll().stream().map(this::createEntityAsString).collect(Collectors.toList());
        try{
            Files.write(Paths.get(fileName), linii, StandardCharsets.UTF_8);
        } catch (IOException e){
            throw new RepositoryException("Eroare la scrierea in fisierul " + fileName, e);
        }
    }

    private List<String> readLines(){
        try(Stream<String> stream = Files.lines(Paths.get(fileName), StandardCharsets.UTF_8)) {
            return  stream.collect(Collectors.toList());
        } catch (NoSuchFileException e){
            //mising file: start with an empty main.java.repository
            return Collections.emptyList();
        } catch (IOException e){
            throw new RepositoryException("Eroare la citirea fisierului: " + fileName, e);
        }
    }

    private void loadLines(int nrLinie, String linie){
        try{
            E entity = extractEntity(linie);
            validator.validate(entity);
            if (super.save(entity) != null) {
                System.err.println(fileName + ", linia " + nrLinie + ": id duplicat");
            }
        } catch (ValidationException | RepositoryException e) {
            System.err.println(fileName + ", linia " + nrLinie + ": " + e.getMessage());
        }
    }

    private  void loadFromFile(){
        List<String> linii = readLines();
        IntStream.range(0, linii.size())
                .filter(i -> !linii.get(i).isBlank())
                .forEach(i -> loadLines(i + 1, linii.get(i)));
    }


    /**
     * {@inheritDoc}
     *
     * @throws RepositoryException if rewriting the file fails
     */
    @Override
    public E save(E entity){
        E result = super.save(entity);
        if ( result == null ){
            saveOnFile();
        }
        return result;
    }

    /**
     * {@inheritDoc}
     *
     * @throws RepositoryException if rewriting the file fails
     */
    @Override
    public E delete(ID id){
        E result = super.delete(id);
        if ( result != null ){
            saveOnFile();
        }
        return result;
    }

    /**
     * {@inheritDoc}
     *
     * @throws RepositoryException if rewriting the file fails
     */
    @Override
    public E update(E entity){
        E result = super.update(entity);
        if (result == null){
            saveOnFile();
        }
        return result;
    }

}

