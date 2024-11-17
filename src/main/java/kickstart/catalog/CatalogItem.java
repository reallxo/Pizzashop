package kickstart.catalog;

import javax.money.MonetaryAmount;
import org.salespointframework.catalog.Product;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.quantity.Metric;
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
    protected @NonNull Metric metric;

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
    public CatalogItem(String name, MonetaryAmount price, Metric metric) {
        super(name, price, metric);

        this.metric = metric;
    }

    /**
     * Returns the metric of this {@link CatalogItem}.
     */
    public Metric getMetric() {
        return metric;
    }


    /**
     * Sets the metric of this {@link CatalogItem}.
     * 
     * @param metric must not be null.
     */
    public void setMetric(Metric metric) {
        Assert.notNull(metric, "Metric must not be null!");

        this.metric = metric;
    }

    /**
     * Prints the Ingredients of this {@link CatalogItem}.
     */
    // maybe better to override toString()
    abstract public String printIngredients();

}
