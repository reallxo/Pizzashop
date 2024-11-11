package kickstart.catalog;

import javax.money.MonetaryAmount;
import org.salespointframework.quantity.Metric;
import jakarta.persistence.Entity;


@Entity
public class DisplayItem extends CatalogItem {
    
    public DisplayItem(String name, MonetaryAmount price, Metric metric) {
        super(name, price, metric);
    }

}
