/**
 * Represents a menu item, including its name, price, and preparation time
 * 
 * @author David Solyom (dsolyom)
 * @version November 12, 2026
 */
public class FoodItem {
    private String name;
    private double price;
    private int preparationTime;
    
    /**
     * Creates a FoodItem object and initializes fields
     * @param name
     * @param price
     * @param preparationTime
     */
    public FoodItem(String name, double price, int preparationTime) {
        setName(name);
        setPrice(price);
        setPreparationTime(preparationTime);
    }

    /**
     * Returns the name of the FoodItem
     * @return the name of the FoodItem
     */
    public String getName() {
        return name;
    }

    /**
     * 
     * @param name
     */
    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                "Food item name cannot be empty");
        }
        this.name = name;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        if (price < 0 || Double.isNaN(price)
            || Double.isInfinite(price)) {
            throw new IllegalArgumentException("Price cannot be negative");
        }
        this.price = price;
    }

    public int getPreparationTime() {
        return preparationTime;
    }

    public void setPreparationTime(int preparationTime) {
        if (preparationTime < 0) {
            throw new IllegalArgumentException(
                "Preparation time cannot be negative");
        }
        this.preparationTime = preparationTime;
    }
}