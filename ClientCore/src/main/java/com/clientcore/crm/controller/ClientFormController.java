package com.clientcore.crm.controller;

import com.clientcore.crm.model.Client;
import com.clientcore.crm.model.ClientStatus;
import com.clientcore.crm.util.AlertUtil;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.net.URL;
import java.util.ResourceBundle;

public class ClientFormController implements Initializable {
    @FXML private TextField nameField, companyField, phoneField, amountField;
    @FXML private ComboBox<ClientStatus> statusCombo;

    private Client editingClient;
    private Stage dialogStage;
    private SaveCallback callback;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        statusCombo.setItems(FXCollections.observableArrayList(ClientStatus.values()));
        statusCombo.getSelectionModel().selectFirst(); // Выбираем первый по умолчанию
    }

    public void setDialogStage(Stage stage) {
        this.dialogStage = stage;
    }

    public void setCallback(SaveCallback callback) {
        this.callback = callback;
    }

    public void setClient(Client client) {
        this.editingClient = client;
        if (client != null) {
            nameField.setText(client.getName());
            companyField.setText(client.getCompany());
            phoneField.setText(client.getPhone());
            amountField.setText(String.valueOf(client.getDealAmount()));
            statusCombo.getSelectionModel().select(client.getStatus());
        }
    }

    @FXML
    private void saveClient() {
        String name = nameField.getText().trim();
        String company = companyField.getText().trim();
        String phone = phoneField.getText().trim();
        ClientStatus status = statusCombo.getValue();
        String amountStr = amountField.getText().trim();

        if (!validateInputs(name, company, phone, amountStr)) {
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountStr);
        } catch (NumberFormatException e) {
            AlertUtil.showError("Сумма должна быть числом");
            return;
        }

        if (editingClient == null) {
            editingClient = new Client(0, name, company, status, phone, amount);
        } else {
            editingClient.setName(name);
            editingClient.setCompany(company);
            editingClient.setPhone(phone);
            editingClient.setStatus(status);
            editingClient.setDealAmount(amount);
        }

        if (callback != null) {
            callback.onSave(editingClient);
        }

        AlertUtil.showInfo("Клиент «" + name + "» сохранён!");
        dialogStage.close();
    }

    @FXML
    private void cancel() {
        dialogStage.close();
    }

    private boolean validateInputs(String name, String company, String phone, String amountStr) {
        if (name.isEmpty() || name.length() < 2) {
            AlertUtil.showError("Имя обязательно и минимум 2 символа");
            nameField.requestFocus();
            return false;
        }
        if (company.isEmpty() || company.length() < 2) {
            AlertUtil.showError("Компания обязательна и минимум 2 символа!");
            companyField.requestFocus();
            return false;
        }
        if (phone.isEmpty() || !phone.matches("\\+?\\d{10,12}")) {
            AlertUtil.showError("Формат телефона некорректен");
            phoneField.requestFocus();
            return false;
        }
        if (amountStr.isEmpty()) {
            AlertUtil.showError("Сумма сделки обязательна");
            amountField.requestFocus();
            return false;
        }
        return true;
    }

    public interface SaveCallback {
        void onSave(Client client);
    }
}