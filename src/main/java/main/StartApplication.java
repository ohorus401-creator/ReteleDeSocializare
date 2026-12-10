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
import service.*;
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
            //Repository factory
            RepositoryFactory factory = new RepositoryFactory();

            //Validatoare
            UserValidator userValidator = new UserValidator();
            PrietenieValidator prietenieValidator = new PrietenieValidator();

            //Utilizator si prietenie repositories facute pe baza repo factory
            Repository<Long, Utilizator> repoUser =
                    factory.createUtilizatorRepository(userValidator);
            Repository<Tuple<Long, Long>, Prietenie> repoPrietenie =
                    factory.createPrietenieRepository(prietenieValidator);

            //Creearea service urilor pentru Utilizator, Prietenie si Retea
            UserService userService = new UserService(userValidator, repoUser, repoPrietenie);
            PrietenieService prietenieService = new PrietenieService(prietenieValidator, repoPrietenie, repoUser);
            ReteaService reteaService = new ReteaService(repoUser, repoPrietenie);

            //Eliminarea prieteniilor orfane, daca acestea exista, valabil pentru modurile
            //de persistenta MEMORY si FILE
            prietenieService.removeOrphanFriendships();

            //Creearea repository lor de paging pentru Utilizator si Prietenie, daca tipul
            // de persistenta este DATABASE.
            Optional<PagingRepository<Long, Utilizator>> pagingUsers =
                    factory.createUtilizatorPagingRepository(userValidator);
            Optional<FriendsPagingRepository> pagingFriends =
                    factory.createPrieteniePagingRepository(prietenieValidator);

            //Daca cele doua repository uri de paging exista, se creeaza service ul
            //Altfel acesta ramane cu valoarea null, pentru a putea fi transmis controller ului
            PagingService pagingService = null;
            if (pagingUsers.isPresent() && pagingFriends.isPresent()) {
                pagingService = new PagingService(pagingUsers.get(), pagingFriends.get());
            }

            //Validator pentru cererile de prietenie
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

            //Creeaza optional Repository ul de cereri de prietenie, daca tipul de
            //persistenta este DATABASE
            Optional<Repository<Long, CererePrietenie>> repoCereri =
                    factory.createCererePrietenieRepository(cerereValidator);

            //Daca s a creat repository ul pentru cereri de prietenie, se creeaza si service ul
            //Altfel service ul are valoarea null, pentru a putea fi transmis mai departe
            CererePrietenieService cerereService = null;
            RaportService raportService = null;
            if (repoCereri.isPresent()) {
                cerereService = new CererePrietenieService(repoCereri.get(), repoUser, repoPrietenie, prietenieService);
                raportService = new RaportService(repoUser,repoPrietenie,repoCereri.get());
            }

            //Citeste dimensiunea paginii din config.properties
            int pageSize = factory.getPageSize();

            FXMLLoader loader = new FXMLLoader(StartApplication.class.getResource("main-view.fxml"));
            Scene scene = new Scene(loader.load(), 600, 400);

            MainController controller = loader.getController();
            controller.setServices(userService, prietenieService,
                    reteaService, pagingService, cerereService, raportService, pageSize);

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