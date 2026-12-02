package controller;

import domain.CererePrietenie;
import domain.StatusCerere;
import domain.Utilizator;
import exceptions.DuplicateEntityException;
import exceptions.InexistentIdException;
import exceptions.RepositoryException;
import exceptions.ValidationException;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import service.CererePrietenieService;
import service.PagingService;
import util.observer.ChangeEvent;
import util.observer.Observer;
import util.paging.Page;

import java.time.LocalDateTime;

/**
 * Controller of the window that shows the friends and the received friend requests
 * of the current user, and sends new requests.
 */
public class FriendsController implements Observer<ChangeEvent> {
    @FXML
    private Label titleLabel;
    @FXML
    private TableView<Utilizator> friendsTable;
    @FXML
    private TableColumn<Utilizator, Long> friendIdColumn;
    @FXML
    private TableColumn<Utilizator, String> friendFirstNameColumn;
    @FXML
    private TableColumn<Utilizator, String> friendLastNameColumn;
    @FXML
    private Button friendsPreviousButton;
    @FXML
    private Button friendsNextButton;
    @FXML
    private Label friendsPageLabel;
    @FXML
    private TableView<CererePrietenie> requestsTable;
    @FXML
    private TableColumn<CererePrietenie, Long> requestIdColumn;
    @FXML
    private TableColumn<CererePrietenie, Long> requestFromColumn;
    @FXML
    private TableColumn<CererePrietenie, StatusCerere> requestStatusColumn;
    @FXML
    private TableColumn<CererePrietenie, LocalDateTime> requestDateColumn;
    @FXML
    private TextField inviteField;

    private final ObservableList<Utilizator> friendsModel = FXCollections.observableArrayList();
    private final ObservableList<CererePrietenie> requestsModel = FXCollections.observableArrayList();

    private PagingService pagingService;
    private CererePrietenieService cerereService;
    private Utilizator currentUser;
    private Stage stage;
    private int pageSize;
    private int friendsPage = 0;

    /**
     * Binds the columns to the properties of the entities. It is called by JavaFX
     * after the FXML file is loaded.
     */
    @FXML
    public void initialize() {
        friendIdColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        friendFirstNameColumn.setCellValueFactory(new PropertyValueFactory<>("prenume"));
        friendLastNameColumn.setCellValueFactory(new PropertyValueFactory<>("nume"));
        friendsTable.setItems(friendsModel);

        requestIdColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        requestFromColumn.setCellValueFactory(new PropertyValueFactory<>("from"));
        requestStatusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        requestDateColumn.setCellValueFactory(new PropertyValueFactory<>("date"));
        requestsTable.setItems(requestsModel);
    }

    /**
     * Gives the services to the controller and loads the data.
     *
     * @param pagingService service for the paginated lists
     * @param cerereService service for the friend requests
     * @param currentUser   the user whose friends and requests are shown
     * @param stage         the window of this controller
     * @param pageSize      the number of friends on a page
     */
    public void setServices(PagingService pagingService, CererePrietenieService cerereService,
                            Utilizator currentUser, Stage stage, int pageSize) {
        this.pagingService = pagingService;
        this.cerereService = cerereService;
        this.currentUser = currentUser;
        this.stage = stage;
        this.pageSize = pageSize;

        titleLabel.setText("Utilizator curent: " + currentUser.getPrenume() + " " + currentUser.getNume()
                + " (id " + currentUser.getId() + ")");
        cerereService.addObserver(this);
        stage.setOnHidden(event -> cerereService.removeObserver(this));
        reload();
    }

    private void reload() {
        try {
            Page<Utilizator> page = pagingService.getFriendsPage(currentUser.getId(), friendsPage, pageSize);
            int totalPages = Math.max(1, pagingService.nrPagini(page.getTotalNumberOfElements(), pageSize));

            if (friendsPage >= totalPages) {
                friendsPage = totalPages - 1;
                page = pagingService.getFriendsPage(currentUser.getId(), friendsPage, pageSize);
            }

            friendsModel.setAll(page.getElementsOnPage());
            friendsPageLabel.setText("Pagina " + (friendsPage + 1) + " din " + totalPages);
            friendsPreviousButton.setDisable(friendsPage == 0);
            friendsNextButton.setDisable(friendsPage + 1 >= totalPages);

            requestsModel.setAll(cerereService.getReceivedRequests(currentUser.getId()));
        } catch (RepositoryException | IllegalArgumentException e) {
            MessageAlert.showErrorMessage(stage, e.getMessage());
        }
    }

    /** {@inheritDoc} */
    @Override
    public void update(ChangeEvent event) {
        reload();
    }

    /**
     * Goes to the previous page of friends.
     */
    @FXML
    public void onFriendsPrevious() {
        if (friendsPage > 0) {
            friendsPage--;
            reload();
        }
    }

    /**
     * Goes to the next page of friends.
     */
    @FXML
    public void onFriendsNext() {
        friendsPage++;
        reload();
    }

    /**
     * Sends a friend request from the current user to the user with the typed id.
     */
    @FXML
    public void onSend() {
        try {
            Long to = Long.parseLong(inviteField.getText().trim());
            cerereService.sendRequest(currentUser.getId(), to);
            inviteField.clear();
            MessageAlert.showMessage(stage, Alert.AlertType.INFORMATION, "Cerere trimisa",
                    "Friendship-ul se adauga doar dupa ce utilizatorul invitat accepta cererea.");
        } catch (NumberFormatException e) {
            MessageAlert.showErrorMessage(stage, "Id invalid: trebuie sa fie un numar!");
        } catch (ValidationException | DuplicateEntityException | InexistentIdException
                 | RepositoryException | IllegalArgumentException e) {
            MessageAlert.showErrorMessage(stage, e.getMessage());
        }
    }

    /**
     * Approves the selected request.
     */
    @FXML
    public void onAccept() {
        respond(true);
    }

    /**
     * Rejects the selected request.
     */
    @FXML
    public void onReject() {
        respond(false);
    }

    private void respond(boolean accept) {
        CererePrietenie selected = requestsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            MessageAlert.showErrorMessage(stage, "Selecteaza mai intai o cerere!");
            return;
        }
        try {
            cerereService.respond(selected.getId(), currentUser.getId(), accept);
        } catch (ValidationException | DuplicateEntityException | InexistentIdException
                 | RepositoryException | IllegalArgumentException e) {
            MessageAlert.showErrorMessage(stage, e.getMessage());
        }
    }
}