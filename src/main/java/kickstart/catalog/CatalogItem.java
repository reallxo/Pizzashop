package kickstart.catalog;

import javax.money.MonetaryAmount;
import org.salespointframework.catalog.Product;
import org.salespointframework.quantity.Metric;
import jakarta.persistence.Entity;


@Entity
public abstract class CatalogItem extends Product {

    protected Metric metric;

    public CatalogItem(String name, MonetaryAmount price, Metric metric) {
        super(name, price, metric);
        this.metric = metric;
    }

    public Metric getMetric() {
        return metric;
    }

}
