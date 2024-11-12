package kickstart.inventory;

import jakarta.persistence.Entity;
import org.salespointframework.quantity.Metric;
import javax.money.MonetaryAmount;
import kickstart.catalog.CatalogItem;;

@Entity
//@DiscriminatorValue("Ingredient")
public class Ingredient extends CatalogItem {

	public Ingredient() {}

	public Ingredient(String name, MonetaryAmount price, Metric metric) {
		super(name, price, metric);
		addCategory("ingredient");
	}

}