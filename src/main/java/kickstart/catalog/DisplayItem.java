package kickstart.catalog;

import static org.salespointframework.core.Currencies.ZERO_EURO;
import java.util.LinkedList;
import java.util.List;
import javax.money.MonetaryAmount;
import org.javamoney.moneta.function.MonetaryFunctions;
import org.salespointframework.quantity.Metric;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;


@Entity
public class DisplayItem extends CatalogItem {
    
    @ManyToMany(cascade = CascadeType.ALL)
    @JoinTable(
        name = "display_item_catalog_items",
        joinColumns = @JoinColumn(name = "display_item_id"),
        inverseJoinColumns = @JoinColumn(name = "catalog_item_id")
    )
    private List<CatalogItem> ingredients = new LinkedList<>();

    private List<Integer> ingredientAmounts = new LinkedList<>();

    public DisplayItem() {}

    public DisplayItem(String name, Metric metric) {
        super(name, ZERO_EURO, metric);
        addCategory("displayItem");
    }

    public void addIngredient(CatalogItem ingredient, Integer amount) {
        ingredients.add(ingredient);
        ingredientAmounts.add(amount);
        setPrice(calculatePrice());
    }

    private MonetaryAmount calculatePrice() {
        List<MonetaryAmount> ingredientPrices = new LinkedList<>();
        for(int i = 0; i < ingredients.size(); i++) {
            ingredientPrices.add(ingredients.get(i).getPrice().multiply(ingredientAmounts.get(i)));
        }

        MonetaryAmount sum = ingredientPrices.stream().reduce(MonetaryFunctions::sum).orElse(ZERO_EURO);
        return sum;
    }

    @Override
    public String printIngredients() {
        StringBuilder s = new StringBuilder();
        ingredients.forEach(ingredient -> {
            s.append(ingredient.getName() + ", ");
        });

        s.replace(s.length() - 2, s.length(), "");
        return s.toString();
    }

}
