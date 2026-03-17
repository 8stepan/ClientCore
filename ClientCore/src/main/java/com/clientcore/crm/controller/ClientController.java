package com.clientcore.crm.controller;

import com.clientcore.crm.model.Client;
import com.clientcore.crm.model.ClientStatus;
import com.clientcore.crm.repository.ClientRepository;
import com.clientcore.crm.util.AlertUtil;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.net.URL;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class ClientController implements Initializable {
    @FXML private TableView<Client> tableView;
    @FXML private TableColumn<Client, Integer> colId;
    @FXML private TableColumn<Client, String> colName;
    @FXML private TableColumn<Client, String> colCompany;
    @FXML private TableColumn<Client, ClientStatus> colStatus;
    @FXML private TableColumn<Client, String> colPhone;
    @FXML private TableColumn<Client, Double> colAmount;

    @FXML private TextField searchField;
    @FXML private ComboBox<ClientStatus> statusFilter;

    private ClientRepository repository;
    private ObservableList<Client> allClients;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        repository = new ClientRepository();
        allClients = repository.getClients();

        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colCompany.setCellValueFactory(new PropertyValueFactory<>("company"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));
        colAmount.setCellValueFactory(new PropertyValueFactory<>("dealAmount"));

        tableView.setItems(allClients);

        statusFilter.setItems(FXCollections.observableArrayList(ClientStatus.values()));

        searchField.textProperty().addListener((obs, old, newValue) -> filterClients());

        tableView.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                editClient();
            }
        });
    }

    @FXML private void addClient() {
        showEditDialog(new Client(0, "", "", ClientStatus.ACTIVE, "", 0));
    }

    @FXML private void editClient() {
        Client selected = tableView.getSelectionModel().getSelectedItem();
        if (selected != null) {
            showEditDialog(selected);
        }
    }

    @FXML private void deleteClient() {
        Client selected = tableView.getSelectionModel().getSelectedItem();
        if (selected != null && AlertUtil.confirmDelete()) {
            allClients.remove(selected);
            repository.saveToFile();
            AlertUtil.showInfo("Клиент удалён");
        }
    }

    @FXML private void filterClients() {
        String search = searchField.getText().toLowerCase();
        ClientStatus status = statusFilter.getValue();

        allClients.setAll(repository.getClients().stream()
                .filter(c -> c.getName().toLowerCase().contains(search) ||
                        c.getCompany().toLowerCase().contains(search))
                .filter(c -> status == null || c.getStatus() == status)
                .collect(Collectors.toList()));
    }

    private void showEditDialog(Client client) {
        TextInputDialog nameDialog = new TextInputDialog(client.getName());
        nameDialog.setTitle("Имя клиента");
        nameDialog.setHeaderText("Введите имя:");

        nameDialog.showAndWait().ifPresent(name -> {
            if (validateName(name)) {
                client.setName(name);

                TextInputDialog phoneDialog = new TextInputDialog(client.getPhone());
                phoneDialog.setTitle("Телефон");
                phoneDialog.setHeaderText("Введите телефон:");

                phoneDialog.showAndWait().ifPresent(phone -> {
                    if (validatePhone(phone)) {
                        client.setPhone(phone);
                        client.setCompany("ООО Клиент" + client.getId());
                        client.setDealAmount(Math.random() * 100000 + 1000);

                        if (client.getId() == 0) {
                            client.setId(repository.generateId());
                            repository.getClients().add(client);
                        }

                        repository.saveToFile();
                        AlertUtil.showInfo("Клиент сохранён");
                        filterClients();
                    } else {
                        AlertUtil.showError("Телефон должен содержать только цифры");
                    }
                });
            } else {
                AlertUtil.showError("Имя не может быть пустым (минимум 2 символа)");
            }
        });
    }

    private boolean validateName(String name) {
        return name != null && !name.trim().isEmpty() && name.trim().length() >= 2;
    }

    private boolean validatePhone(String phone) {
        return phone != null && phone.matches("\\+?\\d{10,12}");
    }
}