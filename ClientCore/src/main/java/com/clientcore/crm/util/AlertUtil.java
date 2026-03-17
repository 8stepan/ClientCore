package com.clientcore.crm.util;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

public class AlertUtil {
    public static void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Ошибка");
        alert.setHeaderText("Ошибка ввода");
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void showInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Информация");
        alert.setHeaderText("Успешно");
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static boolean confirmDelete() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Подтверждение");
        alert.setHeaderText("Удалить клиента?");
        alert.setContentText("Это действие нельзя отменить");

        return alert.showAndWait().filter(ButtonType.OK::equals).isPresent();
    }

    public static void showAbout() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("О программе");
        alert.setHeaderText("ClientCore");
        alert.setContentText("""
            CRM для малого бизнеса
            Название: ClientCore
            Автор: Косарев Степан
            """);
        alert.showAndWait();
    }
}