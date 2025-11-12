package com.smartcampus.models;

public class Resource {
    private final int id;
    private final String name;
    private final String description;
    private final int totalQuantity;
    private final int availableQuantity;

    public Resource(int id, String name, String description, int totalQuantity, int availableQuantity) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.totalQuantity = totalQuantity;
        this.availableQuantity = availableQuantity;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public int getTotalQuantity() {
        return totalQuantity;
    }

    public int getAvailableQuantity() {
        return availableQuantity;
    }
}

