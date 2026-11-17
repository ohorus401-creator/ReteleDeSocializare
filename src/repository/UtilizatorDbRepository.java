package repository;

import domain.Utilizator;
import exceptions.RepositoryException;
import validation.Validator;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Repository that keeps the users in a PostgreSQL database.
 */
public class UtilizatorDbRepository implements Repository<Long, Utilizator>{
    private final Validator<Utilizator> validator;
    private final String url;
    private final String user;
    private final String password;

    /**
     * Creates the repository.
     *
     * @param validator validator used for the entities
     * @param url       the database url
     * @param user      the database user
     * @param password  the database password
     */
    public UtilizatorDbRepository(Validator<Utilizator> validator, String url, String user, String password) {
        this.validator = validator;
        this.user = user;
        this.url = url;
        this.password = password;
    }

    private RepositoryException translate(SQLException e, String operatie){
        String state = e.getSQLState();
        if (state != null && state.startsWith("08")){
            return new RepositoryException("Baza de date nu este disponibila!", e);
        }
        if (state != null && state.startsWith("23")) {
            return new RepositoryException("Operatia: " + operatie + " incalca o constangere a bazei de date! ", e);
        }
        return new RepositoryException("Eroare la " + operatie + ": " + e.getMessage(), e);
    }

    /**
     * {@inheritDoc}
     *
     * @throws RepositoryException if the database operation fails
     * @throws IllegalArgumentException if the id is null
     */
    @Override
    public Utilizator findOne(Long id){
        if( id == null ){
            throw new IllegalArgumentException("Eroare: Id ul este null!");
        }

        String sql = "SELECT * FROM users WHERE id = ?";
        try(Connection connection = DriverManager.getConnection(url, user, password);
            PreparedStatement statement = connection.prepareStatement(sql)){

            statement.setLong(1,id);

            try(ResultSet resultSet = statement.executeQuery()){

                if(resultSet.next()){
                    return new Utilizator(id, resultSet.getString("first_name"),
                            resultSet.getString("last_name"));
                }

                return null;

            }

        } catch ( SQLException e){
            throw translate(e, "findOne");
        }
    }

    /**
     * {@inheritDoc}
     *
     * @throws RepositoryException if the database operation fails
     */
    @Override
    public List<Utilizator> findAll() {

        String sql = "SELECT * FROM users ORDER BY id";
        List<Utilizator> lista = new ArrayList<>();

        try(Connection connection = DriverManager.getConnection(url, user, password);
            PreparedStatement statement = connection.prepareStatement(sql)){

            try(ResultSet resultSet = statement.executeQuery()){

                while(resultSet.next()){
                    Long id = resultSet.getLong("id");
                    String prenume = resultSet.getString("first_name");
                    String nume = resultSet.getString("last_name");

                    lista.add( new Utilizator(id, prenume, nume));
                }

                return lista;
            }

        }catch (SQLException e){
            throw translate(e, "findAll");
        }
    }

    /**
     * {@inheritDoc}
     *
     * @throws RepositoryException if the database operation fails
     * @throws IllegalArgumentException if the entity is null
     */
    @Override
    public Utilizator save(Utilizator entity) {
        if (entity == null){
            throw new IllegalArgumentException("Entitatea introdusa nu trebuie sa fie null!");
        }

        validator.validate(entity);

        String sql = "INSERT INTO users (first_name, last_name) VALUES (?,?)";

        try(Connection connection = DriverManager.getConnection(url, user, password);
            PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)){

            statement.setString(1, entity.getPrenume());
            statement.setString(2, entity.getNume());

            statement.executeUpdate();

            try(ResultSet keys = statement.getGeneratedKeys()){
                if (keys.next()) {
                    entity.setId(keys.getLong(1));
                }
            }

            return null;

        }catch (SQLException e){
            throw translate(e, "save");
        }
    }

    /**
     * {@inheritDoc}
     *
     * @throws RepositoryException if the database operation fails
     * @throws IllegalArgumentException if the id is null
     */
    @Override
    public Utilizator delete(Long id){
        if (id == null) {
            throw new IllegalArgumentException("Id ul nu poate fi null!");
        }

        Utilizator u = findOne(id);
        if(u == null){
            return null;
        }

        String sql = "DELETE FROM users WHERE id = ?";

        try(Connection connection = DriverManager.getConnection(url, user, password);
            PreparedStatement statement = connection.prepareStatement(sql)){

            statement.setLong(1, id);
            statement.executeUpdate();

            return u;

        } catch (SQLException e){
            throw translate(e, "delete");
        }

    }

    /**
     * {@inheritDoc}
     *
     * @throws RepositoryException if the database operation fails
     * @throws IllegalArgumentException if the entity or its id is null
     */
    @Override
    public Utilizator update(Utilizator entity){
        if (entity == null || entity.getId() == null) {
            throw new IllegalArgumentException("Entitatea nu poate fi null!");
        }

        validator.validate(entity);

        String sql = "UPDATE users SET first_name = ?, last_name = ? WHERE id = ?";

        try(Connection connection = DriverManager.getConnection(url, user, password);
            PreparedStatement statement = connection.prepareStatement(sql)){

            statement.setString(1, entity.getPrenume());
            statement.setString(2, entity.getNume());
            statement.setLong(3, entity.getId());

            int nr = statement.executeUpdate();

            if (nr == 0){
                return entity;
            } else{
                return null;
            }

        } catch (SQLException e){
            throw translate(e, "update");
        }
    }


}
