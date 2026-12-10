package controller;

import domain.Utilizator;
import exceptions.InexistentIdException;
import exceptions.RepositoryException;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;
import service.*;
import util.observer.ChangeEvent;
import util.observer.Observer;
import util.paging.Page;

import java.io.IOException;
import java.util.Optional;

/**
 * Controller of the main window. It shows the users in a table, page by page.
 */
public class MainController implements Observer<ChangeEvent> {
    private UserService userService;
    private PrietenieService prietenieService;
    private ReteaService reteaService;
    private PagingService pagingService;
    private CererePrietenieService cerereService;
    private RaportService raportService;
    private int pageSize;

    private final ObservableList<Utilizator> model = FXCollections.observableArrayList();
    private int currentPage = 0;

    @FXML
    private TableView<Utilizator> usersTable;
    @FXML
    private TableColumn<Utilizator, Long> idColumn;
    @FXML
    private TableColumn<Utilizator, String> firstNameColumn;
    @FXML
    private TableColumn<Utilizator, String> lastNameColumn;
    @FXML
    private Button previousButton;
    @FXML
    private Button nextButton;
    @FXML
    private Label pageLabel;
    @FXML
    private Label statusLabel;

    /**
     * Binds the columns to the properties of the users. It is called by JavaFX
     * after the FXML file is loaded.
     */
    @FXML
    public void initialize() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        firstNameColumn.setCellValueFactory(new PropertyValueFactory<>("prenume"));
        lastNameColumn.setCellValueFactory(new PropertyValueFactory<>("nume"));
        usersTable.setItems(model);
    }

    /**
     * Gives the services to the controller and loads the first page.
     *
     * @param userService      service for the users
     * @param prietenieService service for the friendships
     * @param reteaService     service for the communities
     * @param pagingService    service for the paginated lists, or null if the persistence is not DATABASE
     * @param cerereService    service for the friend requests, or null if the persistence is not DATABASE
     * @param pageSize         the number of elements on a page
     */
    public void setServices(UserService userService, PrietenieService prietenieService,
                            ReteaService reteaService, PagingService pagingService,
                            CererePrietenieService cerereService, RaportService raportService, int pageSize) {
        this.userService = userService;
        this.prietenieService = prietenieService;
        this.reteaService = reteaService;
        this.pagingService = pagingService;
        this.cerereService = cerereService;
        this.raportService = raportService;
        this.pageSize = pageSize;
        userService.addObserver(this);
        //afiseaza prima pagina
        loadPage();
    }

    private void loadPage() {
        // daca tipul de persistenta nu e DATABASE
        if (pagingService == null) {
            previousButton.setDisable(true);
            nextButton.setDisable(true);
            pageLabel.setText("");
            statusLabel.setText("Paginarea este disponibila doar cu DATABASE.");
            return;
        }
        try {
            //cere service ului pagina <curentPage> cu <pageSize> elemente
            Page<Utilizator> page = pagingService.getUsersPage(currentPage, pageSize);
            //calculeaza numarul total de pagini, minim o pagina
            int totalPages = Math.max(1, pagingService.nrPagini(page.getTotalNumberOfElements(), pageSize));

            if (currentPage >= totalPages) {
                currentPage = totalPages - 1;
                page = pagingService.getUsersPage(currentPage, pageSize);
            }

            //populeaza tabelul cu elementele de pe pagina
            model.setAll(page.getElementsOnPage());

            pageLabel.setText("Pagina " + (currentPage + 1) + " din " + totalPages);
            //ascunde butonul inapoi daca nu mai sunt pagini
            previousButton.setDisable(currentPage == 0);
            //ascunde butonul inainte daca nu mai sunt pagini
            nextButton.setDisable(currentPage + 1 >= totalPages);
            statusLabel.setText("");
        } catch (RepositoryException | IllegalArgumentException e) {
            MessageAlert.showErrorMessage(owner(), e.getMessage());
        }
    }

    @Override
    public void update(ChangeEvent event) {
        loadPage();
    }

    /**
     * Goes to the previous page.
     */
    @FXML
    public void onPrevious() {
        if (currentPage > 0) {
            currentPage--;
            loadPage();
        }
    }

    /**
     * Goes to the next page.
     */
    @FXML
    public void onNext() {
        currentPage++;
        loadPage();
    }

    private Window owner() {
        // obtine fereastra curenta
        return usersTable.getScene() == null ? null : usersTable.getScene().getWindow();

    }

    /**
     * Opens the window used to add a new user.
     */
    @FXML
    public void onAdd() {
        showEditWindow(null);
    }

    /**
     * Opens the window used to edit the selected user.
     */
    @FXML
    public void onEdit() {
        Utilizator selected = usersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            MessageAlert.showErrorMessage(owner(), "Selecteaza mai intai un utilizator!");
            return;
        }
        showEditWindow(selected);
    }

    /**
     * Deletes the selected user, after the confirmation of the user.
     */
    @FXML
    public void onDelete() {
        Utilizator selected = usersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            MessageAlert.showErrorMessage(owner(), "Selecteaza mai intai un utilizator!");
            return;
        }

        //construieste un alert de comfirmare a decisiei
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Stergi utilizatorul " + selected.getPrenume() + " " + selected.getNume() + "?",
                ButtonType.YES, ButtonType.NO);
        //il leaga de fereastra principala
        confirm.initOwner(owner());

        //preia decizia din alerta
        Optional<ButtonType> answer = confirm.showAndWait();

        //daca raspunsul est yes, se sterge user ul
        if (answer.isPresent() && answer.get() == ButtonType.YES) {
            try {
                userService.removeUser(selected.getId());
            } catch (InexistentIdException | RepositoryException e) {
                MessageAlert.showErrorMessage(owner(), e.getMessage());
            }
        }
    }

    /**
     * Opens the window with the friends and the friend requests of the selected user.
     */
    @FXML
    public void onFriends() {
        Utilizator selected = usersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            MessageAlert.showErrorMessage(owner(), "Selecteaza mai intai un utilizator!");
            return;
        }
        if (pagingService == null || cerereService == null) {
            MessageAlert.showErrorMessage(owner(), "Prietenii si cererile sunt disponibile doar cu DATABASE!");
            return;
        }
        try {
            //porneste fereastra pentru cererile de prietenie
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/main/friends-view.fxml"));
            Scene scene = new Scene(loader.load());

            Stage stage = new Stage();
            stage.setTitle("Prieteni si cereri");
            stage.setScene(scene);

            //incarca controlerul pentru cereri de prietenie
            FriendsController controller = loader.getController();
            controller.setServices(pagingService, cerereService, selected, stage, pageSize);
            stage.show();
        } catch (IOException e) {
            MessageAlert.showErrorMessage(owner(), "Fereastra nu a putut fi deschisa: " + e.getMessage());
        }
    }

    private void showEditWindow(Utilizator user) {
        try {
            //incarca fereastra pentru editarea unui utilizator
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/main/edit-user-view.fxml"));
            Scene scene = new Scene(loader.load());

            Stage stage = new Stage();
            stage.setTitle(user == null ? "Adauga utilizator" : "Modifica utilizator");
            stage.initModality(Modality.WINDOW_MODAL);
            stage.initOwner(owner());
            stage.setScene(scene);

            //incarca controller ul pentru editare utilizator
            EditUserController controller = loader.getController();
            controller.setService(userService, stage, user);
            stage.show();
        } catch (IOException e) {
            MessageAlert.showErrorMessage(owner(), "Fereastra nu a putut fi deschisa: " + e.getMessage());
        }
    }

    @FXML
    public void onReports() {
        Utilizator selected = usersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            MessageAlert.showErrorMessage(owner(), "Selecteaza mai intai un utilizator!");
            return;
        }
        if (raportService == null) {
            MessageAlert.showErrorMessage(owner(), "Rapoartele sunt disponibile doar cu DATABASE!");
            return;
        }

        try{
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/main/reports-view.fxml"));
            Scene scene = new Scene(loader.load());

            Stage stage = new Stage();
            stage.setTitle("Rapoarte");
            stage.setScene(scene);

            //incarca controlerul pentru rapoarte
            ReportsController controller = loader.getController();
            controller.setServices(raportService, selected, stage);
            stage.show();
        } catch (IOException e){
            MessageAlert.showErrorMessage(owner(), "Fereastra nu a putut fi deschisa: " + e.getMessage());
        }
    }
}