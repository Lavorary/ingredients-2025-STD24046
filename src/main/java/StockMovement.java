import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.Objects;

@Getter
@Setter
public class StockMovement {
    private Integer id;
    private Ingredient ingredient;
    private Double quantity;
    private movement_type type;
    private String unit;
    private Instant creationDateTime;

    public StockMovement() {
    }


    public StockMovement(Integer id, Ingredient ingredient, Double quantity, String unit, Instant creationDateTime) {
        this.id = id;
        this.ingredient = ingredient;
        this.quantity = quantity;

        this.unit = unit;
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