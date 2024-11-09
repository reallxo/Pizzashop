package kickstart.inventory;

import jakarta.persistence.Entity;
import org.salespointframework.quantity.Metric;

import javax.money.MonetaryAmount;
import kickstart.catalog.CatalogItem;;

@Entity
public class Ingredient extends CatalogItem {
	//private Metric metric;
	public Ingredient(String name, MonetaryAmount price, Metric metric) {
		super(name, price, metric);
		this.metric = metric;
	}
	//deprecation
	/*
	public Ingredient() {
		super();
	}
	*/

	/*
	public Metric getMetric(Ingredient ingredient) {
		return metric;
	}
		*/
}