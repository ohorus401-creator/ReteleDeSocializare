package service;

import domain.Utilizator;
import exceptions.RepositoryException;
import repository.FriendsPagingRepository;
import repository.PagingRepository;
import util.paging.Page;
import util.paging.Pageable;

public class PagingService {
    private final PagingRepository<Long, Utilizator> pagingRepository;
    private final FriendsPagingRepository friendsPagingRepository;

    public PagingService(PagingRepository<Long, Utilizator> pagingRepository, FriendsPagingRepository friendsPagingRepository) {
        this.pagingRepository = pagingRepository;
        this.friendsPagingRepository = friendsPagingRepository;
    }

    /**
     * Computes the number of pages needed for the given number of elements.
     *
     * @param total    the total number of elements
     * @param pageSize the number of elements on a page
     * @return the number of pages, rounded up
     */
    public int nrPagini(long total, int pageSize){
        return (int) (( total + pageSize - 1) / pageSize);
    }

    /**
     * Returns the requested page of users.
     *
     * @param pageNumber the number of the page, starting from 0
     * @param pageSize   the number of users on a page
     * @return the users on the page and the total number of users
     * @throws IllegalArgumentException if the page number is negative or the page size is not positive
     * @throws RepositoryException      if the database operation fails
     */
    public Page<Utilizator> getUsersPage(int pageNumber, int pageSize){
        Pageable pageable = new Pageable(pageNumber, pageSize);

        return pagingRepository.findAllOnPage(pageable);
    }

    /**
     * Returns the requested page of friends of an given user.
     *
     * @param userID the id of the user
     * @param pageNumber the number of the page, starting from 0
     * @param pageSize   the number of users on a page
     * @return the users on the page and the total number of friends
     * @throws IllegalArgumentException if the page number is negative or the page size is not positive; if the id is null
     * @throws RepositoryException      if the database operation fails
     */
    public Page<Utilizator> getFriendsPage(Long userID, int pageNumber, int pageSize){
        Pageable pageable = new Pageable(pageNumber, pageSize);

        return friendsPagingRepository.findFriendsOnPage(userID, pageable);
    }

}
