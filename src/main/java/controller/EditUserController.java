package controller;

import domain.Utilizator;
import exceptions.DuplicateEntityException;
import exceptions.InexistentIdException;
import exceptions.RepositoryException;
import exceptions.ValidationException;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import service.UserService;

/**
 * Controller of the window used to add or edit a user.
 */
public class EditUserController {
    @FXML
    private Label idLabel;
    @FXML
    private TextField firstNameField;
    @FXML
    private TextField lastNameField;

    private UserService service;
    private Stage stage;
    private Utilizator user;

    /**
     * Gives the service and the user to the controller.
     *
     * @param service the service for the users
     * @param stage   the window of this controller
     * @param user    the user to edit, or null when a new user is added
     */
    public void setService(UserService service, Stage stage, Utilizator user) {
        this.service = service;
        this.stage = stage;
        this.user = user;
        if (user != null) {
            idLabel.setText("Id: " + user.getId());
            firstNameField.setText(user.getPrenume());
            lastNameField.setText(user.getNume());
        } else {
            idLabel.setText("Utilizator nou (id-ul este dat de stocare)");
        }
    }

    /**
     * Saves the user and closes the window if the data is valid.
     */
    @FXML
    public void onSave() {
        String prenume = firstNameField.getText().trim();
        String nume = lastNameField.getText().trim();
        try {
            if (user == null) {
                service.addUser(prenume, nume);
            } else {
                service.updateUser(user.getId(), prenume, nume);
            }
            stage.close();
        } catch (ValidationException | DuplicateEntityException | InexistentIdException
                 | RepositoryException | IllegalArgumentException e) {
            MessageAlert.showErrorMessage(stage, e.getMessage());
        }
    }

    /**
     * Closes the window without saving.
     */
    @FXML
    public void onCancel() {
        stage.close();
    }
}