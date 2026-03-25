package com.example.cinefast;

public class Snack {
    String posterLink;
    String name;
    String description;
    int price;
    int quantity;

    public String getPosterLink() {
        return posterLink;
    }

    public void setPosterLink(String posterLink) {
        this.posterLink = posterLink;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getPrice() {
        return price;
    }

    public void setPrice(int price) {
        this.price = price;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public Snack(String posterLink, String name, String description, int price, int quantity) {
        this.posterLink = posterLink;
        this.name = name;
        this.description = description;
        this.price = price;
        this.quantity = quantity;
    }
}
