package RestaurantSystem;

public class MenuItem {
    private String name;
    private String category;
    private double price;

    private String description;
    private String imageFile;

    public MenuItem(String name, String category, double price, String description, String imageFile) {
        this.name = name;
        this.category = category;
        this.price = price;
        this.description = description;
        this.imageFile = imageFile;
    }

    public MenuItem(String name, String category, double price, String description) {
        this(name, category, price, description, null);
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public double getPrice() {
        return price;
    }

    public String getDescription() {
        return description;
    }

    public String getImageFile() {
        return imageFile;
    }

    @Override
    public String toString() {
        return name + " - $" + price;
    }
}
