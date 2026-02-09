package com.example.sto.models;

public class Request {
    private int id;
    private String client, car, service, status, visitDate, visitTime;
    private int price, userId;

    public Request(int id, String client, String car, String service, String status,
                   String visitDate, String visitTime, int price, int userId) {
        this.id = id;
        this.client = client;
        this.car = car;
        this.service = service;
        this.status = status;
        this.visitDate = visitDate;
        this.visitTime = visitTime;
        this.price = price;
        this.userId = userId;
    }

    public int getId() { return id; }
    public String getClient() { return client; }
    public String getCar() { return car; }
    public String getService() { return service; }
    public String getStatus() { return status; }
    public String getVisitDate() { return visitDate; }
    public String getVisitTime() { return visitTime; }
    public int getPrice() { return price; }
    public int getUserId() { return userId; }
}