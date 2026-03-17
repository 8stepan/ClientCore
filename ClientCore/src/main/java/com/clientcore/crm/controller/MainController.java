package com.clientcore.crm.controller;

import com.clientcore.crm.model.Client;
import com.clientcore.crm.model.ClientStatus;
import com.clientcore.crm.repository.ClientRepository;
import com.clientcore.crm.util.AlertUtil;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class MainController implements Initializable {
    @FXML private TabPane tabPane;
    @FXML private Label statsLabel;
    @FXML private Label detailedStatsLabel;

    @FXML private TableView<Client> tableView;
    @FXML private TableColumn<Client, Integer> colId, dealColId;
    @FXML private TableColumn<Client, String> colName, colCompany, colPhone, dealColClient, dealColCompany, dealColPhone;
    @FXML private TableColumn<Client, ClientStatus> colStatus, dealColStatus;
    @FXML private TableColumn<Client, Double> colAmount, dealColAmount;
    @FXML private TextField searchField, dealSearchField;

    @FXML private TableView<Client> dealsTableView;
    @FXML private CheckBox activeDealsOnly;
    @FXML private Label dealsStatsLabel;

    private ClientRepository repository;
    private ObservableList<Client> allClients;
    private ObservableList<Client> originalClients;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        repository = new ClientRepository();

        originalClients = FXCollections.observableArrayList();
        allClients = FXCollections.observableArrayList();
        loadClientsFromRepository();

        setupTableColumns();
        setupDealsTableColumns();

        tableView.setItems(allClients);
        dealsTableView.setItems(FXCollections.observableArrayList());

        searchField.textProperty().addListener((obs, old, newValue) -> filterClients());
        dealSearchField.textProperty().addListener((obs, old, newValue) -> filterDeals());
        activeDealsOnly.selectedProperty().addListener((obs, old, newValue) -> filterDeals());

        tableView.setOnMouseClicked(this::handleTableClick);
        updateStats();

        tabPane.getSelectionModel().selectedItemProperty().addListener((obs, oldTab, newTab) -> {
            if ("statsTab".equals(newTab.getId())) {
                updateStats();
            }
        });
    }

    private void setupTableColumns() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colCompany.setCellValueFactory(new PropertyValueFactory<>("company"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));
        colAmount.setCellValueFactory(new PropertyValueFactory<>("dealAmount"));
    }

    private void setupDealsTableColumns() {
        dealColId.setCellValueFactory(new PropertyValueFactory<>("id"));
        dealColClient.setCellValueFactory(new PropertyValueFactory<>("name"));
        dealColCompany.setCellValueFactory(new PropertyValueFactory<>("company"));
        dealColAmount.setCellValueFactory(new PropertyValueFactory<>("dealAmount"));
        dealColStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        dealColPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));
    }

    @FXML private void addClient() {
        showClientForm(null);
    }

    @FXML private void editClient() {
        Client selected = tableView.getSelectionModel().getSelectedItem();
        if (selected != null) {
            showClientForm(selected);
        } else {
            AlertUtil.showError("Выберите клиента для редактирования");
        }
    }

    @FXML private void deleteClient() {
        Client selected = tableView.getSelectionModel().getSelectedItem();
        if (selected != null && AlertUtil.confirmDelete()) {
            repository.getClients().remove(selected);
            repository.saveToFile();
            loadClientsFromRepository();
            updateStats();
            filterDeals();
            AlertUtil.showInfo("Клиент удалён");
        } else if (selected == null) {
            AlertUtil.showError("Выберите клиента для удаления");
        }
    }

    @FXML private void handleAbout() {
        AlertUtil.showAbout();
    }

    private void handleTableClick(MouseEvent event) {
        if (event.getClickCount() == 2) {
            editClient();
        }
    }

    private void loadClientsFromRepository() {
        originalClients.setAll(repository.getClients());
        allClients.setAll(originalClients);
    }

    private void filterClients() {
        String search = searchField.getText().toLowerCase();

        if (search.isEmpty()) {
            allClients.setAll(originalClients);
        } else {
            allClients.setAll(originalClients.stream()
                    .filter(c -> c.getName().toLowerCase().contains(search) ||
                            c.getCompany().toLowerCase().contains(search))
                    .collect(Collectors.toCollection(FXCollections::observableArrayList)));
        }
    }

    private void filterDeals() {
        String search = dealSearchField.getText().toLowerCase();
        boolean activeOnly = activeDealsOnly.isSelected();

        ObservableList<Client> filteredDeals = originalClients.stream()
                .filter(c -> c.getDealAmount() > 0)
                .filter(c -> activeOnly ? c.getStatus() == ClientStatus.ACTIVE : true)
                .filter(c -> c.getName().toLowerCase().contains(search) ||
                        c.getCompany().toLowerCase().contains(search))
                .collect(Collectors.toCollection(FXCollections::observableArrayList));

        dealsTableView.setItems(filteredDeals);
        dealsStatsLabel.setText(String.format("Сделок: %d", filteredDeals.size()));
    }

    private void showClientForm(Client client) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/clientcore/crm/view/client-form.fxml"));
            Parent root = loader.load();

            ClientFormController controller = loader.getController();
            Stage dialogStage = new Stage();
            controller.setDialogStage(dialogStage);

            if (client == null) {
                controller.setCallback(newClient -> {
                    newClient.setId(repository.generateId());
                    repository.getClients().add(newClient);
                    repository.saveToFile();
                    loadClientsFromRepository();
                    updateStats();
                    filterClients();
                    filterDeals();
                    AlertUtil.showInfo("Клиент добавлен!");
                });
                dialogStage.setTitle("Добавить клиента");
            } else {
                controller.setClient(client);
                controller.setCallback(savedClient -> {
                    repository.saveToFile();
                    loadClientsFromRepository();
                    updateStats();
                    filterClients();
                    filterDeals();
                    AlertUtil.showInfo("Клиент обновлён!");
                });
                dialogStage.setTitle("Редактировать клиента");
            }

            Scene dialogScene = new Scene(root, 450, 400);
            dialogScene.getStylesheets().add(getClass().getResource("/com/clientcore/crm/css/style.css").toExternalForm());
            dialogStage.setScene(dialogScene);
            dialogStage.setResizable(false);
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(tableView.getScene().getWindow());
            dialogStage.showAndWait();

        } catch (IOException e) {
            AlertUtil.showError("Ошибка открытия формы: " + e.getMessage());
        }
    }

    private void updateStats() {
        int totalClients = originalClients.size();
        int totalDeals = (int) originalClients.stream().filter(c -> c.getDealAmount() > 0).count();
        double avgAmount = originalClients.stream()
                .mapToDouble(Client::getDealAmount).filter(a -> a > 0).average().orElse(0);
        long activeCount = originalClients.stream().filter(c -> c.getStatus() == ClientStatus.ACTIVE).count();

        statsLabel.setText(String.format("Клиентов: %d | Сделок: %d | Ср.сумма: %.0f₽ | Активных: %.0f%%",
                totalClients, totalDeals, avgAmount, totalClients > 0 ? (double) activeCount / totalClients * 100 : 0));

        if (detailedStatsLabel != null) {
            detailedStatsLabel.setText(String.format("Всего записей: %d | Средний чек: %.0f₽", totalClients, avgAmount));
        }
    }
}