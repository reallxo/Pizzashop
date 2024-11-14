package kickstart.catalog;

import org.salespointframework.catalog.Catalog;
import org.springframework.data.util.Streamable;

public interface ProductCatalog extends Catalog<CatalogItem> {

	default CatalogItem findItemByName(String name) {
		return findByName(name).iterator().next();
	}

	default Streamable<CatalogItem> findDisplayItemsByCatagory(String catagory) {
		return findByCategory("displayItem")
				.filter(displayItem -> displayItem.getCategories().toList().contains(catagory));
	}

}