package kickstart.inventory;

import org.salespointframework.catalog.Product;
import org.salespointframework.quantity.Metric;

import javax.money.MonetaryAmount;

public class Ingredient extends Product {
	public Ingredient(String name, MonetaryAmount price, Metric metric) {
		super(name, price, metric);
	}
}