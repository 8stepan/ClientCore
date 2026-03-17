package com.clientcore.crm.repository;

import com.clientcore.crm.model.Client;
import com.clientcore.crm.model.ClientStatus;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.io.*;

public class ClientRepository {
    private final ObservableList<Client> clients = FXCollections.observableArrayList();
    private final File file;
    private int nextId = 1;

    public ClientRepository() {
        file = new File("src/main/resources/com/clientcore/crm/data/clients.csv");
        file.getParentFile().mkdirs();
        loadFromFile();
    }

    public ObservableList<Client> getClients() {
        return clients;
    }

    public void loadFromFile() {
        clients.clear();
        if (!file.exists()) {
            saveToFile();
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            reader.lines().skip(1).forEach(line -> {
                String[] parts = line.split(",", 6);
                if (parts.length == 6) {
                    try {
                        Client client = new Client(
                                Integer.parseInt(parts[0].trim()),
                                parts[1].trim(), parts[2].trim(),
                                ClientStatus.valueOf(parts[3].trim()),
                                parts[4].trim(), Double.parseDouble(parts[5].trim())
                        );
                        clients.add(client);
                        nextId = Math.max(nextId, client.getId() + 1);
                    } catch (Exception e) {
                        System.out.println("Ошибка чтения строки: " + line);
                    }
                }
            });
        } catch (IOException e) {
            System.out.println("Ошибка загрузки: " + e.getMessage());
        }
    }

    public void saveToFile() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            writer.write("id,name,company,status,phone,dealAmount\n");
            for (Client c : clients) {
                writer.write(String.format("%d,\"%s\",\"%s\",\"%s\",\"%s\",%.2f\n",
                        c.getId(), c.getName(), c.getCompany(), c.getStatus().name(),
                        c.getPhone(), c.getDealAmount()));
            }
        } catch (IOException e) {
            System.out.println("Ошибка сохранения: " + e.getMessage());
        }
    }

    public int generateId() {
        return nextId++;
    }
}