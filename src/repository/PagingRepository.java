package repository;

import domain.Entity;
import exceptions.RepositoryException;
import util.paging.Page;
import util.paging.Pageable;

/**
 * Interface for repositories that can return their entities one page at a time.
 *
 * @param <ID> the type of the id of the entity
 * @param <E> the type of the entity
 */
public interface PagingRepository<ID, E extends Entity<ID>> extends Repository<ID, E> {

    /**
     * Returns the requested page of entities, ordered by id.
     *
     * @param pageable the number and the size of the requested page
     * @return the entities on the page and the total number of entities;
     *         if the page is after the last one, the list on the page is empty
     * @throws RepositoryException if the database operation fails
     */
    Page<E> findAllOnPage(Pageable pageable);

}
