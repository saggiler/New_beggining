package org.example;

public class Airport {
    private final String code;
    private final String name;
    private final String city;
    private final Double longitude;
    private final Double latitude;
    private final String timezone;

    public Airport(String code, String name, String city, Double longitude, Double latitude, String timezone) {
        this.code = code;
        this.name = name;
        this.city = city;
        this.longitude = longitude;
        this.latitude = latitude;
        this.timezone = timezone;


    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public String getCity() {
        return city;
    }

    public Double getLongitude() {
        return longitude;
    }

    public Double getLatitude() {
        return latitude;
    }

    public String getTimezone() {
        return timezone;
    }
}
