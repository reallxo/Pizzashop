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
import org.springframework.util.Assert;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.validation.constraints.NotNull;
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

    /**
     * This stores the amounts of the {@link Ingredient}s saved in this
     * {@link DisplayItem}.
     */
    private List<Integer> ingredientAmounts = new LinkedList<>();

    /**
     * This stores the URL of the image of this {@link DisplayItem}.
     */
    private @NotNull String imageURL;

    /**
     * This stores the bias (offset added to price) of this {@link DisplayItem}.
     * It's initaial value is 0 Euro.
     */
    private MonetaryAmount bias = ZERO_EURO;

    public DisplayItem() {
        addCategory("displayItem");
    }

    /**
     * Creates a new {@link DisplayItem} with the given name, {@link Metric}
     * and imageURL. The price is calculated automatically through the saved
     * Ingredients and their amounts.
     * 
     * @param name     must not be null or empty.
     * @param metric   must not be null.
     * @param imageURL must not be null or empty.
     */
    public DisplayItem(String displayName, String name, Metric metric, String imageURL) {
        super(displayName, name, ZERO_EURO, metric);
        Assert.notNull(imageURL, "ImageURL must not be null!");
        if (imageURL.equals("")) {
            throw new IllegalArgumentException("ImageURL must not be empty!");
        }
        this.imageURL = imageURL;
        addCategory("displayItem");
    }

    /**
     * Adds a new {@link Ingredient} with the given amount or updates an
     * existing one. Negative amounts decrement an {@link DisplayItems}s
     * amount.
     * 
     * @param ingredient must be an {@link Ingredient} and not be null!
     * @param amount     must not be null!
     */
    public void addOrUpdateIngredient(CatalogItem ingredient, Integer amount) {
        Assert.notNull(ingredient, "Ingredient must not be null!");
        Assert.notNull(amount, "Amount must not be null!");
        if (!(ingredient instanceof Ingredient)) {
            throw new IllegalArgumentException("Only Ingredients can be added to DisplayItmes... for now!");
        }

        if (ingredients.contains(ingredient)) {
            Integer itemIndex = ingredients.indexOf(ingredient);
            Integer itemQuantity = ingredientAmounts.get(itemIndex);

            if (itemQuantity + amount > 0) {
                ingredientAmounts.set(itemIndex, itemQuantity + amount);
            } else {
                ingredients.remove(ingredient);
                ingredientAmounts.remove(itemIndex.intValue());
            }
        } else {
            if (amount > 0) {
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
        ingredientPrices.add(bias);

        MonetaryAmount sum = ingredientPrices.stream().reduce(MonetaryFunctions::sum).orElse(ZERO_EURO);
        return sum;
    }

    /**
     * Qualitatively prints the {@link Ingredient}s saved in this
     * {@link DisplayItem}.
     */
    @Override
    public String printIngredients() {
        if (ingredients.size() < 1) {
            return "";
        }

        StringBuilder strBuilder = new StringBuilder();
        ingredients.forEach(ingredient -> {
            strBuilder.append(ingredient.getDisplayName() + ", ");
        });

        strBuilder.replace(strBuilder.length() - 2, strBuilder.length(), "");
        return strBuilder.toString();
    }

    /**
     * Returns the {@link Ingredient}s and their amounts saved in
     * this {@link DisplayItem} as an Hashmap. The amounts are returned
     * as an {@link Quantity} Object with the {@link Ingredient}s
     * {@link Metric} attatched.
     */
    @Override
    public Map<CatalogItem, Quantity> getIngredients() {
        Map<CatalogItem, Quantity> mergedIngredients = new HashMap<CatalogItem, Quantity>();

        for (int i = 0; i < ingredients.size(); i++) {
            CatalogItem item = ingredients.get(i);
            Integer amount = ingredientAmounts.get(i);
            mergedIngredients.put(item, Quantity.of(amount, item.getMetric()));
        }

        return mergedIngredients;
    }

    /**
     * Returnes the amount of a given {@link Ingredient} as an {@link Integer}.
     * If the {@link Ingredient} is not saved in this {@link DisplayItem}, 0 is
     * returned.
     * 
     * @param ingredient must be an {@link Ingredient} and not be null!
     */
    public Integer getIngredientQuantity(CatalogItem ingredient) {
        Assert.notNull(ingredient, "Ingredient must not be null!");
        if (!(ingredient instanceof Ingredient)) {
            throw new IllegalArgumentException("Only Ingredients are saved in DisplayItems... for now!");
        }

        if (ingredients.contains(ingredient)) {
            Integer itemIndex = ingredients.indexOf(ingredient);
            return ingredientAmounts.get(itemIndex);
        }

        return 0;
    }

    /**
     * Returns the URL of the image attached to this {@link DisplayItem}.
     */
    public String getImageURL() {
        return imageURL;
    }

    /**
     * Sets the URL of the image attached to this {@link DisplayItem}.
     * 
     * @param imageURL must not be null or empty!
     */
    public void setImageURL(String imageURL) {
        Assert.notNull(imageURL, "ImageURL must not be null!");
        Assert.isTrue(!imageURL.equals(""), "ImageURL must not be empty!");

        this.imageURL = imageURL;
    }

    /**
     * Returns the Bias (Offset added to price) of this {@link DisplayItem}.
     */
    public MonetaryAmount getBias() {
        return bias;
    }

    /**
     * Sets the Bias (Offset added to price) of this {@link DisplayItem}.
     * 
     * @param bias must not be null!
     */
    public void setBias(MonetaryAmount bias) {
        Assert.notNull(bias, "Bias must not be empty!");
        this.bias = bias;

        setPrice(calculatePrice());
    }
}
