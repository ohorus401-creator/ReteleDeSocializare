import domain.Prietenie;
import domain.Tuple;
import domain.Utilizator;
import exceptions.RepositoryException;
import exceptions.ValidationException;
import repository.*;
import service.PagingService;
import service.PrietenieService;
import service.ReteaService;
import service.UserService;
import ui.ConsoleUI;
import validation.PrietenieValidator;
import validation.UserValidator;
import validation.Validator;

import java.util.List;
import java.util.Optional;

/**
 * Entry point of the application. It creates the repositories through the
 * factory, builds the services and starts the console interface.
 */
public class Main {
    /**
     * Starts the application.
     *
     * @param args the command line arguments, not used
     */
    public static void main(String[] args) {
        try {
            RepositoryFactory factory = new RepositoryFactory();

            Validator<Utilizator> regula = u -> {
                if(u.getNume().equals((u.getPrenume())))
                    throw new ValidationException((List.of("Numele si prenumele nu pot fi identice!")));
            };

            Validator<Utilizator> userValidator = new UserValidator().andThen(regula);
            PrietenieValidator prietenieValidator = new PrietenieValidator();

            Optional<PagingRepository<Long, Utilizator>> pagingUsers = factory.createUtilizatorPagingRepository(userValidator);
            Optional<FriendsPagingRepository> pagingFriends = factory.createPrieteniePagingRepository(prietenieValidator);

            PagingService pagingService = null;

            if(pagingUsers.isPresent() && pagingFriends.isPresent()){
                pagingService = new PagingService(pagingUsers.get(), pagingFriends.get());
            }

            int pageSize = factory.getPageSize();

            Repository<Long, Utilizator> repoUser = factory.createUtilizatorRepository(userValidator);
            Repository<Tuple<Long, Long>, Prietenie> repoPrietenie = factory.createPrietenieRepository(prietenieValidator);

            UserService userService = new UserService(userValidator, repoUser, repoPrietenie);
            PrietenieService prietenieService = new PrietenieService(prietenieValidator, repoPrietenie, repoUser);
            ReteaService reteaService = new ReteaService(repoUser, repoPrietenie);

            prietenieService.removeOrphanFriendships();

            ConsoleUI ui = new ConsoleUI(userService, prietenieService, reteaService, pagingService, pageSize);
            ui.runUi();
        } catch (RepositoryException e) {
            System.err.println("Eroare la initializarea aplicatiei: " + e.getMessage());
        } catch (UnsupportedOperationException e) {
            System.err.println("Tipul de persistenta ales nu este implementat inca: " + e.getMessage());
        }
    }
}