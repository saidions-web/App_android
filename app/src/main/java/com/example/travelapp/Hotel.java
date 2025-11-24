package com.example.travelapp;

public class Hotel {
    private String id;
    private String name;
    private String city;
    private String description;
    private String imageUrl;
    private String price;
    private int stars;

    public Hotel() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getPrice() { return price; }
    public void setPrice(String price) { this.price = price; }

    public double getPriceAsDouble() {
        if (price == null || price.trim().isEmpty()) {
            return 0.0;
        }
        try {
            String cleanPrice = price.replaceAll("[^0-9.]", "").trim();
            return Double.parseDouble(cleanPrice);
        } catch (NumberFormatException e) {
            android.util.Log.w("Hotel", "Prix invalide pour " + name + ": " + price + " → 0.0");
            return 0.0;
        }
    }

    public int getStars() { return stars; }
    public void setStars(int stars) { this.stars = stars; }
}
