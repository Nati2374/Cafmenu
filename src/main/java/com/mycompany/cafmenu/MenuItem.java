package com.mycompany.cafmenu;

// ============================================================================
// CORE UI CONTAINER: PLAIN OLD JAVA OBJECT (POJO) MEMORY MODEL
// - Holds database data structural representations within the JVM stack wrapper.
// - Acts as the primary anchor for all dynamic views and child panels.
// ============================================================================
public class MenuItem {
    private int id;
    private String name;
    private String category;
    private double price;
    private String description;
    private String size;
    private String imageName;

    public MenuItem(int id, String name, String category, double price, String description, String size, String imageName) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
        this.description = description;
        this.size = size;
        this.imageName = imageName;
    }

    // Getters
    public int getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public double getPrice() { return price; }
    public String getDescription() { return description; }
    public String getSize() { return size; }
    public String getImageName() { return imageName; }
}