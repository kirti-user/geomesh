package com.kirti.geomesh.model;

public class PoiRecord {

    private Long id;
    private String name;
    private String category;
    private boolean wheelchairAccessible;
    private double latitude;
    private double longitude;
    private double distanceMeters;

    public PoiRecord() {
    }

    public PoiRecord(Long id, String name, String category, boolean wheelchairAccessible,
                     double latitude, double longitude, double distanceMeters) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.wheelchairAccessible = wheelchairAccessible;
        this.latitude = latitude;
        this.longitude = longitude;
        this.distanceMeters = distanceMeters;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public boolean isWheelchairAccessible() {
        return wheelchairAccessible;
    }

    public void setWheelchairAccessible(boolean wheelchairAccessible) {
        this.wheelchairAccessible = wheelchairAccessible;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public double getDistanceMeters() {
        return distanceMeters;
    }

    public void setDistanceMeters(double distanceMeters) {
        this.distanceMeters = distanceMeters;
    }
}
