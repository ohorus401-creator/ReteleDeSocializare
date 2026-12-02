package main;

import controller.MainController;
import domain.CererePrietenie;
import domain.Prietenie;
import domain.Tuple;
import domain.Utilizator;
import exceptions.RepositoryException;
import exceptions.ValidationException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import repository.FriendsPagingRepository;
import repository.PagingRepository;
import repository.Repository;
import repository.RepositoryFactory;
import service.CererePrietenieService;
import service.PagingService;
import service.PrietenieService;
import service.ReteaService;
import service.UserService;
import validation.PrietenieValidator;
import validation.UserValidator;
import validation.Validator;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Entry point of the JavaFX application. It builds the services through the
 * factory and gives them to the controller.
 */
public class StartApplication extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        try {
            RepositoryFactory factory = new RepositoryFactory();

            UserValidator userValidator = new UserValidator();
            PrietenieValidator prietenieValidator = new PrietenieValidator();

            Repository<Long, Utilizator> repoUser = factory.createUtilizatorRepository(userValidator);
            Repository<Tuple<Long, Long>, Prietenie> repoPrietenie =
                    factory.createPrietenieRepository(prietenieValidator);

            UserService userService = new UserService(userValidator, repoUser, repoPrietenie);
            PrietenieService prietenieService = new PrietenieService(prietenieValidator, repoPrietenie, repoUser);
            ReteaService reteaService = new ReteaService(repoUser, repoPrietenie);
            prietenieService.removeOrphanFriendships();

            Optional<PagingRepository<Long, Utilizator>> pagingUsers =
                    factory.createUtilizatorPagingRepository(userValidator);
            Optional<FriendsPagingRepository> pagingFriends =
                    factory.createPrieteniePagingRepository(prietenieValidator);

            PagingService pagingService = null;
            if (pagingUsers.isPresent() && pagingFriends.isPresent()) {
                pagingService = new PagingService(pagingUsers.get(), pagingFriends.get());
            }

            Validator<CererePrietenie> cerereValidator = c -> {
                List<String> erori = new ArrayList<>();
                if (c.getFrom() == null || c.getTo() == null) {
                    erori.add("Id-urile nu pot fi nule!");
                }
                if (c.getStatus() == null) {
                    erori.add("Statusul nu poate fi nul!");
                }
                if (!erori.isEmpty()) {
                    throw new ValidationException(erori);
                }
            };

            Optional<Repository<Long, CererePrietenie>> repoCereri =
                    factory.createCererePrietenieRepository(cerereValidator);
            CererePrietenieService cerereService = null;
            if (repoCereri.isPresent()) {
                cerereService = new CererePrietenieService(repoCereri.get(), repoUser, repoPrietenie, prietenieService);
            }

            int pageSize = factory.getPageSize();

            FXMLLoader loader = new FXMLLoader(StartApplication.class.getResource("main-view.fxml"));
            Scene scene = new Scene(loader.load(), 600, 400);

            MainController controller = loader.getController();
            controller.setServices(userService, prietenieService, reteaService, pagingService, cerereService, pageSize);

            stage.setTitle("Retea de socializare");
            stage.setScene(scene);
            stage.show();
        } catch (RepositoryException e) {
            new Alert(Alert.AlertType.ERROR, e.getMessage()).show();
        }
    }

    /**
     * Launches the application.
     *
     * @param args the command line arguments, not used
     */
    public static void main(String[] args) {
        launch();
    }
}