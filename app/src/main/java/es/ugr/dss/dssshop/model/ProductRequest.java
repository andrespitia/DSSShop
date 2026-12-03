package es.ugr.dss.dssshop.model;



public class ProductRequest {
    private final String name;
    private final double price;
    private final String description;
    private final int stock;


    public ProductRequest(String name, double price, String description, int stock) {
        this.name = name;
        this.price = price;
        this.description = description;
        this.stock = stock;

    }
}