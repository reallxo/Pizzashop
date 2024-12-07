package kickstart.catalog;

import org.salespointframework.catalog.Catalog;
import com.mysema.commons.lang.Assert;

/**
 * This interface extends the {@link Catalog} of Salespoint with some
 * custom methods specific to our implementation of a pizza shop.
 */
public interface ProductCatalog extends Catalog<CatalogItem> {

	/**
	 * Finds and returns an {@link CatalogItem} by its name if its present
	 * in the {@link ProductCatalog}. If its not present, null is returned.
	 * 
	 * @param name must not be null or empty!
	 */
	default CatalogItem findItemByName(String name) {
		Assert.notNull(name, "Name must not be null!");
		Assert.isFalse(name.equals(""), "Name must not be empty!");

		var filtered = findByName(name).toList();
		if(filtered.size() > 1) {
			throw new IllegalStateException("Two or more items with the same name exist in the catalog.");
		}

		if(filtered.isEmpty()) {
			return null;
		}
		return filtered.get(0);
	}

}