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
import jakarta.persistence.OneToMany;


@Entity
public class DisplayItem extends CatalogItem {
    
    @OneToMany(cascade = CascadeType.ALL)
    @JoinColumn(name = "parent_id")
    private List<CatalogItem> ingredients = new LinkedList<>();

    private List<Integer> ingredientAmounts = new LinkedList<>();

    public DisplayItem() {}

    public DisplayItem(String name, MonetaryAmount price, Metric metric) {
        super(name, price, metric);
    }

    public void addIngredients(CatalogItem ingredient, Integer amount) {
        ingredients.add(ingredient);
        ingredientAmounts.add(amount);
        setPrice(calculatePrice());
    }

    private MonetaryAmount calculatePrice() {
        List<MonetaryAmount> ingredientPrices = new LinkedList<>();
        for(int i = 0; i < ingredients.size(); i++) {
            ingredientPrices.add(ingredients.get(i).getPrice().multiply(ingredientAmounts.get(i)));
            //ingredients.get(i).
        }

        MonetaryAmount sum = ingredientPrices.stream().reduce(MonetaryFunctions::sum).orElse(ZERO_EURO);
        return sum;
    }

}
