package repository;

import domain.Prietenie;
import domain.Tuple;
import domain.Utilizator;
import exceptions.RepositoryException;
import validation.Validator;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Repository that keeps the friendships in a PostgreSQL database.
 */
public class PrietenieDbRepository implements Repository<Tuple<Long,Long>, Prietenie> {
    private final Validator<Prietenie> validator;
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
    public PrietenieDbRepository(Validator<Prietenie> validator, String url, String user, String password) {
        this.validator = validator;
        this.url = url;
        this.user = user;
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
    public Prietenie findOne(Tuple<Long, Long> id) {

        if (id == null) {
            throw new IllegalArgumentException("Id ul nu poate fi nul!");
        }
        String sql = "SELECT * FROM friendships WHERE id1 = ? AND id2 = ?";

        Long id1 = id.getE1();
        Long id2 = id.getE2();

        try(Connection connection = DriverManager.getConnection(url, user, password);
            PreparedStatement statement = connection.prepareStatement(sql)){

            statement.setLong(1, id1);
            statement.setLong(2, id2);

            try(ResultSet resultSet = statement.executeQuery()){
                if(resultSet.next()) {
                    return new Prietenie(id1, id2, resultSet.getTimestamp("friends_from")
                            .toLocalDateTime());
                }
            }

            return null;

        } catch (SQLException e){
            throw translate(e, "findOne");
        }

    }

    /**
     * {@inheritDoc}
     *
     * @throws RepositoryException if the database operation fails
     */
    @Override
    public List<Prietenie> findAll() {

        String sql = "SELECT * FROM friendships ORDER BY id1, id2";
        List<Prietenie> lista = new ArrayList<>();

        try(Connection connection = DriverManager.getConnection(url, user, password);
            PreparedStatement statement = connection.prepareStatement(sql)){

            try(ResultSet resultSet = statement.executeQuery()){
                while(resultSet.next()){
                    Long id1 = resultSet.getLong("id1");
                    Long id2 = resultSet.getLong("id2");
                    LocalDateTime data = resultSet.getTimestamp("friends_from")
                            .toLocalDateTime();

                    lista.add(new Prietenie(id1, id2, data));
                }
            }

        return lista;

        } catch (SQLException e){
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
    public Prietenie save(Prietenie entity) {
        if (entity == null) {
            throw new IllegalArgumentException("Entitatea nu poate fi null!");
        }

        validator.validate(entity);

        if(findOne(entity.getId()) != null){
            return entity;
        }

        String sql = "INSERT INTO friendships (id1,id2,friends_from) VALUES(?,?,?)";

        try(Connection connection = DriverManager.getConnection(url, user, password);
            PreparedStatement statement = connection.prepareStatement(sql)){

            statement.setLong(1,entity.getIdUser1());
            statement.setLong(2, entity.getIdUser2());
            statement.setTimestamp(3, Timestamp.valueOf(entity.getData()));

            statement.executeUpdate();

            return null;

        } catch (SQLException e){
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
    public Prietenie delete(Tuple<Long, Long> id) {
        if (id == null){
            throw new IllegalArgumentException("Id ul nu trebuie sa fie null!");
        }

        Prietenie p = findOne(id);
        if( p == null){
            return null;
        }

        String sql = "DELETE FROM friendships WHERE id1 = ? AND id2 = ?";

        try(Connection connection = DriverManager.getConnection(url, user, password);
            PreparedStatement statement = connection.prepareStatement(sql)){

            statement.setLong(1, id.getE1());
            statement.setLong(2, id.getE2());

            statement.executeUpdate();

            return p;

        } catch (SQLException e){
            throw translate(e, "delete");
        }
    }


    /**
     * {@inheritDoc}
     *
     * @throws RepositoryException if the database operation fails
     * @throws IllegalArgumentException if the entity is null
     */
    @Override
    public Prietenie update(Prietenie entity){
        if (entity == null) {
            throw new IllegalArgumentException("Entitatea nu poate fi null!");
        }

        validator.validate(entity);

        String sql = "UPDATE friendships SET friends_from= ? WHERE id1 = ? AND id2 = ?";

        try(Connection connection = DriverManager.getConnection(url, user, password);
            PreparedStatement statement = connection.prepareStatement(sql)){

            statement.setTimestamp(1,Timestamp.valueOf(entity.getData()));
            statement.setLong(2, entity.getIdUser1());
            statement.setLong(3, entity.getIdUser2());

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
