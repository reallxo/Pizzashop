package kickstart.catalog;

import java.util.Map;

import javax.money.MonetaryAmount;

import org.jetbrains.annotations.NotNull;
import org.salespointframework.catalog.Product;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.quantity.Metric;
import org.salespointframework.quantity.Quantity;
import org.springframework.lang.NonNull;
import com.mysema.commons.lang.Assert;
import jakarta.persistence.Entity;
import kickstart.inventory.Ingredient;

/**
 * This is the abstract superclass of {@link Ingredient} and
 * {@link CatalogItem}. The items of both {@link ProductCatalog}
 * and {@link UniqueInventory} use this as their item's type.
 */
@Entity
public abstract class CatalogItem extends Product {

    /**
     * The field "metric" of the superclass Product is private
     * with no setter or getter, so we save our own metric.
     */
    protected @NonNull Metric _metric;

    /**
     * This stores the name displayed on the catalog,
     * this hides the actual name from {@link Product}, this also references the
     * specific branch shop.
     */
    protected @NonNull String displayName;

    @SuppressWarnings({ "deprecation" })
    public CatalogItem() {
    }

    /**
     * This mainly exists to call the constructor of {@link Product}
     * in the subclasses {@link Ingredient} and {@link CatalogItem}.
     * 
     * @param name   must not be null or empty.
     * @param price  must not be null.
     * @param metric must not be null.
     */
    public CatalogItem(@NotNull String displayName, String name, MonetaryAmount price, Metric metric) {
        super(name, price, metric);
        this.displayName = displayName;
        this._metric = metric;
    }

    /**
     * Returns the metric of this {@link CatalogItem}.
     */
    public Metric getMetric() {
        return _metric;
    }

    /**
     * Sets the metric of this {@link CatalogItem}.
     * 
     * @param metric must not be null.
     */
    public void setMetric(Metric metric) {
        Assert.notNull(metric, "Metric must not be null!");

        this._metric = metric;
    }

    /**
     * Prints the Ingredients of this {@link CatalogItem}.
     */
    abstract public String printIngredients();

    /**
     * Returns the {@link Ingredient}s and their amounts saved in
     * this {@link CatalogItem} as an Hashmap. The amounts are returned
     * as an {@link Quantity} Object with the {@link Ingredient}s
     * {@link Metric} attatched.
     */
    abstract public Map<CatalogItem, Quantity> getIngredients();

    /**
     * Returns the display name of this {@link CatalogItem}.
     * This name should be displayed in the frontend.
     */
    public String getDisplayName() {
        return displayName;
    }
}
