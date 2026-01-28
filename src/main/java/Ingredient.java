import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

@Getter
@Setter
public class Ingredient {
    private Integer id;
    private String name;
    private CategoryEnum category;
    private Double price;
    private List<StockMovement> stockMovementList;




    public Ingredient() {
    }

    public Ingredient(Integer id) {
        this.id = id;
    }

    public Ingredient(Integer id, String name, CategoryEnum category, Double price) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
    }



    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Ingredient that = (Ingredient) o;
        return Objects.equals(id, that.id) && Objects.equals(name, that.name) && category == that.category && Objects.equals(price, that.price);
    }

    public Double getStockValueAt(Instant t) {
        if (stockMovementList == null || stockMovementList.isEmpty()) {
            return 0.0;
        }
         double stock = getInitialStock();

        for (StockMovement movement : stockMovementList) {
            if (movement.getCreationDateTime().isBefore(t) ||
                movement.getCreationDateTime().equals(t)) {
                if ("IN".equals(movement.getType())) {
                    stock += movement.getQuantity();
                } else if ("OUT".equals(movement.getType())) {
                    stock -= movement.getQuantity();
                }
            }
        }
        return stock;
    }

    private Double getInitialStock() {
        // Ces valeurs viennent du PDF
        switch (this.name) {
            case "Laitue": return 5.0;
            case "Tomate": return 4.0;
            case "Poulet": return 10.0;
            case "Chocolat": return 3.0;
            case "Beurre": return 2.5;
            default: return 0.0;
        }
    }


    @Override
    public int hashCode() {
        return Objects.hash(id, name, category, price);
    }

    @Override
     public String toString() {
        return "Ingredient{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", category=" + category +
                ", price=" + price +
                '}';
    }
}
