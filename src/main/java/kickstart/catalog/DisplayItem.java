package kickstart.catalog;

import static org.salespointframework.core.Currencies.ZERO_EURO;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import javax.money.MonetaryAmount;
import org.javamoney.moneta.function.MonetaryFunctions;
import org.salespointframework.quantity.Metric;
import org.salespointframework.quantity.Quantity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import kickstart.inventory.Ingredient;;

/**
 * This class describes a meal. It is the composite node in the
 * composite structure. Items of this class are stored in the Catalog
 * and tagged with the catagory "displayItem".
 */
@Entity
public class DisplayItem extends CatalogItem {
    /**
     * This saves 0 to n references to Objects of type {@link Ingredient}.
     * In order to let multiple meals reference the same {@link Ingredient},
     * a {@link ManyToMany} annotation is used.
     */
    @ManyToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JoinTable(name = "display_item_catalog_items", joinColumns = @JoinColumn(name = "display_item_id"), inverseJoinColumns = @JoinColumn(name = "catalog_item_id"))
    private List<CatalogItem> ingredients = new LinkedList<>();

    private List<Integer> ingredientAmounts = new LinkedList<>();

    public DisplayItem() {
    }

    public DisplayItem(String name, Metric metric) {
        super(name, ZERO_EURO, metric);
        addCategory("displayItem");
    }

    public void addOrUpdateIngredient(CatalogItem ingredient, Integer amount) {
        if(ingredients.contains(ingredient)) {
            Integer itemIndex = ingredients.indexOf(ingredient);
            Integer itemQuantity = ingredientAmounts.get(itemIndex);

            if(itemQuantity + amount > 0) {
                ingredientAmounts.set(itemIndex, itemQuantity + amount);
            } else {
                ingredients.remove(ingredient);
                ingredientAmounts.remove(itemIndex.intValue());
            }
        } else {
            if(amount > 0) {
                ingredients.add(ingredient);
                ingredientAmounts.add(amount);
            }
        }

        setPrice(calculatePrice());
    }

    private MonetaryAmount calculatePrice() {
        List<MonetaryAmount> ingredientPrices = new LinkedList<>();
        for (int i = 0; i < ingredients.size(); i++) {
            ingredientPrices.add(ingredients.get(i).getPrice().multiply(ingredientAmounts.get(i)));
        }

        MonetaryAmount sum = ingredientPrices.stream().reduce(MonetaryFunctions::sum).orElse(ZERO_EURO);
        return sum;
    }

    @Override
    public String printIngredients() {
        if(ingredients.size() < 1) {
            return "";
        }

        StringBuilder strBuilder = new StringBuilder();
        ingredients.forEach(ingredient -> {
            strBuilder.append(ingredient.getName() + ", ");
        });

        strBuilder.replace(strBuilder.length() - 2, strBuilder.length(), "");
        return strBuilder.toString();
    }

    // Staging
    @Override
    public Map<CatalogItem, Quantity> getIngredients() {
        Map<CatalogItem, Quantity> mergedIngredients = new HashMap<CatalogItem, Quantity>();

        for (int i = 0; i < ingredients.size(); i++) {
            CatalogItem item = ingredients.get(i);
            Integer amount = ingredientAmounts.get(i);
            // 🍌WARE !!!! - This only works if an DisplayItem solely consists of
            // Ingredients
            mergedIngredients.put(item, Quantity.of(amount, item.getMetric()));
        }

        return mergedIngredients;
    }

    public Integer getIngredientQuantity(CatalogItem ingredient) {
        if(ingredients.contains(ingredient)) {
            Integer itemIndex = ingredients.indexOf(ingredient);
            return ingredientAmounts.get(itemIndex);
        }
        return 0;
    }
    
}
