package es.ugr.dss.dssshop.model;


public class Warehouse {
    private Long id;
    private String name;
    private String address;
    private double latitude;
    private double longitude;
    private String openingHours;

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getAddress() { return address; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    public String getOpeningHours() { return openingHours; }
}