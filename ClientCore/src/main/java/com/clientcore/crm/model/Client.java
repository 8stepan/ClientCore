package com.clientcore.crm.model;

import javafx.beans.property.*;

public class Client {
    private final IntegerProperty id = new SimpleIntegerProperty();
    private final SimpleStringProperty name = new SimpleStringProperty();
    private final SimpleStringProperty company = new SimpleStringProperty();
    private final ObjectProperty<ClientStatus> status = new SimpleObjectProperty<>();
    private final SimpleStringProperty phone = new SimpleStringProperty();
    private final SimpleDoubleProperty dealAmount = new SimpleDoubleProperty();

    public Client() {}

    public Client(int id, String name, String company, ClientStatus status,
                  String phone, double dealAmount) {
        setId(id);
        setName(name);
        setCompany(company);
        setStatus(status);
        setPhone(phone);
        setDealAmount(dealAmount);
    }

    public int getId() { return id.get(); }
    public void setId(int id) { this.id.set(id); }

    public String getName() { return name.get(); }
    public void setName(String name) { this.name.set(name); }

    public String getCompany() { return company.get(); }
    public void setCompany(String company) { this.company.set(company); }

    public ClientStatus getStatus() { return status.get(); }
    public void setStatus(ClientStatus status) { this.status.set(status); }

    public String getPhone() { return phone.get(); }
    public void setPhone(String phone) { this.phone.set(phone); }

    public double getDealAmount() { return dealAmount.get(); }
    public void setDealAmount(double dealAmount) { this.dealAmount.set(dealAmount); }
}