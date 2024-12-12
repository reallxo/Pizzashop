package kickstart.inventory;

import jakarta.persistence.Entity;

import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.quantity.Metric;
import org.salespointframework.quantity.Quantity;

import java.util.Map;

import javax.money.MonetaryAmount;
import kickstart.catalog.CatalogItem;
import kickstart.catalog.ProductCatalog;;

/**
 * This class describes the basic building blocks of a meal.
 * It is the leaf node in the composite structure. Items of
 * this class are stored in the {@link UniqueInventory}
 * (and also {@link ProductCatalog}) and tagged with the
 * catagory "ingredient".
 */
@Entity
public class Ingredient extends CatalogItem {
	public Ingredient() {
		addCategory("ingredient");
	}

	/**
	 * Creates a new {@link Ingredient} with the given name,
	 * price and {@link Metric}.
	 * 
	 * @param name   must not be null or empty.
	 * @param price  must not be null.
	 * @param metric must not be null.
	 */
	public Ingredient(String displayName, String name, MonetaryAmount price, Metric metric) {
		super(displayName, name, price, metric);
		addCategory("ingredient");
	}

	/**
	 * Returns the name of this {@link Ingredient}.
	 */
	@Override
	public String printIngredients() {
		return getName();
	}

	/**
	 * This should never be called... for now!
	 */
	@Override
	public Map<CatalogItem, Quantity> getIngredients() {
		throw new NullPointerException("This should never be called... for now.");
	}
}