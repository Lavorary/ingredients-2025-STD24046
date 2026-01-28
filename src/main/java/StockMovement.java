import java.time.Instant;
import java.util.Objects;

public class StockMovement {
    private Integer id;
    private Ingredient ingredient;
    private Double quantity;
    private String type;
    private String unit;
    private Instant creationDateTime;

    public StockMovement() {
    }

    public StockMovement(Integer id, Ingredient ingredient, Double quantity, String type, String unit, Instant creationDateTime) {
        this.id = id;
        this.ingredient = ingredient;
        this.quantity = quantity;
        this.type = type;
        this.unit = unit;
        this.creationDateTime = creationDateTime;
    }

    // Getters et Setters
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Ingredient getIngredient() {
        return ingredient;
    }

    public void setIngredient(Ingredient ingredient) {
        this.ingredient = ingredient;
    }

    public Double getQuantity() {
        return quantity;
    }

    public void setQuantity(Double quantity) {
        this.quantity = quantity;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public Instant getCreationDateTime() {
        return creationDateTime;
    }

    public void setCreationDateTime(Instant creationDateTime) {
        this.creationDateTime = creationDateTime;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        StockMovement that = (StockMovement) o;
        return Objects.equals(id, that.id) &&
               Objects.equals(ingredient, that.ingredient) &&
               Objects.equals(quantity, that.quantity) &&
               Objects.equals(type, that.type) &&
               Objects.equals(unit, that.unit) &&
               Objects.equals(creationDateTime, that.creationDateTime);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, ingredient, quantity, type, unit, creationDateTime);
    }

    @Override
    public String toString() {
        return "StockMovement{" +
                "id=" + id +
                ", ingredient=" + (ingredient != null ? ingredient.getName() : "null") +
                ", quantity=" + quantity +
                ", type='" + type + '\'' +
                ", unit='" + unit + '\'' +
                ", creationDateTime=" + creationDateTime +
                '}';
    }
}