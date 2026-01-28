import java.util.List;
import java.util.Objects;

public class Dish {
    private int id;
    private Double sellingPrice; //
    private String name;
    private DishTypeEnum dishType;
    private List<DishIngredient> dishIngredients;

    public Dish() {
    }

    public Dish(Integer id, String name, DishTypeEnum dishType, List<DishIngredient> dishIngredients) {
        this.id = id;
        this.name = name;
        this.dishType = dishType;
        this.dishIngredients = dishIngredients;
    }

    // Getters et Setters
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }


    public Double getSellingPrice() {
        return sellingPrice;
    }


    public void setSellingPrice(Double sellingPrice) {
        this.sellingPrice = sellingPrice;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public DishTypeEnum getDishType() {
        return dishType;
    }

    public void setDishType(DishTypeEnum dishType) {
        this.dishType = dishType;
    }


    public List<DishIngredient> getDishIngredients() {
        return dishIngredients;
    }


    public void setDishIngredients(List<DishIngredient> dishIngredients) {
        this.dishIngredients = dishIngredients;
    }


    public List<Ingredient> getIngredients() {
        if (dishIngredients == null) {
            return List.of();
        }
        return dishIngredients.stream()
                .map(DishIngredient::getIngredient)
                .toList();
    }

    public Double getDishCost() {
        if (dishIngredients == null || dishIngredients.isEmpty()) {
            return 0.0;
        }

        double totalCost = 0.0;
        for (DishIngredient dishIngredient : dishIngredients) {
            if (dishIngredient.getIngredient() == null ||
                dishIngredient.getIngredient().getPrice() == null ||
                dishIngredient.getQuantityRequired() == null) {
                throw new RuntimeException("Données incomplètes pour le calcul du coût");
            }
            totalCost += dishIngredient.getIngredient().getPrice() * dishIngredient.getQuantityRequired();
        }
        return totalCost;
    }


    public Double getGrossMargin() {
        if (sellingPrice == null) {
            throw new RuntimeException("Le prix de vente est nul, impossible de calculer la marge");
        }
        Double cost = getDishCost();
        return sellingPrice - cost;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Dish dish = (Dish) o;
        return Objects.equals(id, dish.id) &&
               Objects.equals(sellingPrice, dish.sellingPrice) &&
               Objects.equals(name, dish.name) &&
               dishType == dish.dishType &&
               Objects.equals(dishIngredients, dish.dishIngredients);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, sellingPrice, name, dishType, dishIngredients);
    }

    @Override
    public String toString() {
        return "Dish{" +
                "id=" + id +
                ", sellingPrice=" + sellingPrice +
                ", name='" + name + '\'' +
                ", dishType=" + dishType +
                ", dishIngredients=" + dishIngredients +
                '}';
    }
}