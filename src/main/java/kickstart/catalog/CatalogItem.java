package kickstart.catalog;

import javax.money.MonetaryAmount;
import org.salespointframework.catalog.Product;
import org.salespointframework.quantity.Metric;
import org.springframework.lang.NonNull;
import jakarta.persistence.Entity;


@Entity
public abstract class CatalogItem extends Product {

    protected @NonNull Metric metric;

    @SuppressWarnings({ "deprecation" })
    public CatalogItem() {}

    public CatalogItem(String name, MonetaryAmount price, Metric metric) {
        super(name, price, metric);

        this.metric = metric;
    }

    public Metric getMetric() {
        return metric;
    }
  
    public void setMetric(Metric metric) {
        this.metric = metric;
    }
  
    public String printIngredients() {
        return getName();
    }
}
