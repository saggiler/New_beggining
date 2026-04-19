package org.example;

import java.util.List;

public class AirportService {

    private final AirportRepository repository;

    public AirportService(AirportRepository repository) {
        this.repository = repository;
    }

    public List<Airport> getAll() {
        return repository.findAll();
    }

    public Airport getByCode(String code) {
        return repository.findByCode(code);
    }

    public void create(Airport airport) {
        repository.save(airport);
    }

    public void update(String code, Airport airport) {
        repository.update(code, airport);
    }

    public void delete(String code) {
        System.out.println("SERVICE DELETE = " + code);
        repository.delete(code);
    }
}