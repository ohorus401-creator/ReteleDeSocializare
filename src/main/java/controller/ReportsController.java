package controller;

import domain.Utilizator;
import exceptions.RepositoryException;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.stage.Stage;
import report.*;
import service.RaportService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Controller of the reports windows.
 */
public class ReportsController {
    private RaportService raportService;
    private Utilizator currentUser;
    private Stage stage;
    private final ObservableList<UserStat> topModel = FXCollections.observableArrayList();
    private final ObservableList<HistoryEntry> historyModel = FXCollections.observableArrayList();
    private final ObservableList<Suggestions> suggestionsModel = FXCollections.observableArrayList();

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    //Top Utilizatori
    @FXML
    private Spinner<Integer> topSpinner;
    @FXML
    private TableView<UserStat> topTable;
    @FXML
    private TableColumn<UserStat, String> topLastNameColumn;
    @FXML
    private TableColumn<UserStat, String> topFirstNameColumn;
    @FXML
    private TableColumn<UserStat, Long> topCountColumn;

    //Istoric utilizator
    @FXML
    private DatePicker datePicker1;
    @FXML
    private DatePicker datePicker2;
    @FXML
    private TableView<HistoryEntry> historyTable;
    @FXML
    private TableColumn<HistoryEntry, String> historyDateColumn;
    @FXML
    private TableColumn<HistoryEntry, String> historyTypeColumn;
    @FXML
    private TableColumn<HistoryEntry, Long> historyIDAltColumn;
    @FXML
    private TableColumn<HistoryEntry, String> historyStatusColumn;

    //Sugestii de prietenie
    @FXML
    private TableView<Suggestions> suggestionTable;
    @FXML
    private TableColumn<Suggestions, String> suggLastNameColumn;
    @FXML
    private TableColumn<Suggestions, String> suggFirstNameColumn;
    @FXML
    private TableColumn<Suggestions, Long> suggCountColumn;

    //Statistici
    @FXML
    private PieChart statsPieChart;
    @FXML
    private BarChart<String, Number> statsBarChart;

    /**
     * Set up the table colums and the spinener
     */
    @FXML
    public void initialize(){
        //Top Utilizatori
        topSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1,50,5));
        topLastNameColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().user().getNume()));
        topFirstNameColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().user().getPrenume()));
        topCountColumn.setCellValueFactory(cell ->
                new SimpleObjectProperty<>(cell.getValue().nrPrieteni()));
        topTable.setItems(topModel);

        //Istoric utilizator
        historyDateColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().data().format(FORMAT)));
        historyTypeColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().tip()));
        historyIDAltColumn.setCellValueFactory(cell ->
                new SimpleObjectProperty<>(cell.getValue().idAlt()));
        historyStatusColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().status()));
        historyTable.setItems(historyModel);

        //Sugestii de prietenie
        suggLastNameColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().user().getNume()));
        suggFirstNameColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().user().getPrenume()));
        suggCountColumn.setCellValueFactory(cell ->
                new SimpleObjectProperty<>(cell.getValue().prieteniComuni()));
        suggestionTable.setItems(suggestionsModel);

    }

    /**
     * Sets the services and the current user, then loads the suggestions
     * and the statistics automatically.
     *
     * @param raportService the service that computes the reports
     * @param selected the user for whom the reports are made
     * @param stage the window of the reports, used as owner of the alerts
     */
    public void setServices(RaportService raportService, Utilizator selected, Stage stage) {
        this.raportService = raportService;
        this.currentUser = selected;
        this.stage = stage;
        onSuggestions();
        onStats();
    }

    /**
     *Shows the top users by number of friends.
     *
     * @param actionEvent the event of the button
     */
    @FXML
    private void onTop(ActionEvent actionEvent) {
        try{
            int n = topSpinner.getValue();
            List<UserStat> rezultat = raportService.topUtilizatori(n);

            if (rezultat.isEmpty()){
                topModel.clear();
                MessageAlert.showErrorMessage(stage, "Nu exista utilizatori inregistrati!");
                return;
            }
            topModel.setAll(rezultat);

        }catch (RepositoryException e){
            MessageAlert.showErrorMessage(stage, e.getMessage());
        }
    }

    /**
     * Shows the history of the current user between the two chosen dates, including
     * the last day. If a date is missing, the period is invalid or the report is empty,
     * an alert is shown.
     *
     * @param actionEvent the event of the button
     */
    @FXML
    private void onHistory(ActionEvent actionEvent) {
        try{
            LocalDate fromDate = datePicker1.getValue();
            LocalDate toDate = datePicker2.getValue();

            if(fromDate == null || toDate == null){
                MessageAlert.showErrorMessage(stage, "Data de start/final lipseste!");
                return;
            }

            if(fromDate.isAfter(toDate)){
                MessageAlert.showErrorMessage(stage, "Data de inceput este dupa data de sfarsit!");
                return;
            }

            LocalDateTime from = fromDate.atStartOfDay();
            LocalDateTime to = toDate.plusDays(1).atStartOfDay();

            List<HistoryEntry> rezultat = raportService.istoric(currentUser.getId(), from, to);

            if(rezultat.isEmpty()){
                historyModel.clear();
                MessageAlert.showErrorMessage(stage, "Nu au fost inregistrate cereri de prietenie sau prietenii!");
                return;
            }
            historyModel.setAll(rezultat);

        } catch (RepositoryException e){
            MessageAlert.showErrorMessage(stage, e.getMessage());
        }
    }

    /**
     * Shows the friend suggestions of the current user.
     */
    @FXML
    private void onSuggestions() {
        try{
            suggestionsModel.setAll(raportService.sugestii(currentUser.getId()));

        } catch (RepositoryException e){
            MessageAlert.showErrorMessage(stage, e.getMessage());
        }
    }

    /**
     * Shows the number of requests for each status in the pie chart and the number
     * of new friendships for each month in the bar chart.
     */
    @FXML
    private void onStats(){
        try{
            statsPieChart.getData().setAll(
                    raportService.cereriPerStatus().stream()
                            .map(s -> new PieChart.Data(s.status().name(), s.nr()))
                            .toList());

            XYChart.Series<String, Number> serie = new XYChart.Series<>();

            serie.getData().setAll(
                    raportService.prieteniiPerLuna().stream()
                            .map(m -> new XYChart.Data<String, Number>(
                                    m.luna().toString(), m.nr()))
                            .toList());

            statsBarChart.getData().setAll(serie);

        } catch (RepositoryException e){
            MessageAlert.showErrorMessage(stage, e.getMessage());
        }
    }
}
