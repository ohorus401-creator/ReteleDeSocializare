package repository;

import domain.Utilizator;
import exceptions.RepositoryException;
import util.paging.Page;
import util.paging.Pageable;

/**
 * Repository that can return the friends of a user one page at a time.
 */
public interface FriendsPagingRepository {

    /**
     * Returns the requested page of friends of the given user, ordered by id.
     *
     * @param userId   the id of the user whose friends are listed
     * @param pageable the number and the size of the requested page
     * @return the friends on the page and the total number of friends of the user;
     *         if the page is after the last one, or the user has no friends,
     *         the list on the page is empty
     * @throws IllegalArgumentException if the id is null
     * @throws RepositoryException      if the database operation fails
     */
    Page<Utilizator> findFriendsOnPage(Long userId, Pageable pageable);
}