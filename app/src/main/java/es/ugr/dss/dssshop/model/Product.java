package es.ugr.dss.dssshop.model;

/**productos de la api/products*/
public class Product {
    private Long id;
    private String name;
    private double price;
    private String description;
    private Integer stock;
    private String imageUrl;

    public Long getId() { return id; }
    public String getName() { return name; }
    public double getPrice() { return price; }
    public String getDescription() { return description; }
    public int getStock() { return stock == null ? 0 : stock; }
    public String getImageUrl() { return imageUrl; }
}