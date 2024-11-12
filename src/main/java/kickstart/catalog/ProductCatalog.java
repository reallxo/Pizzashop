package kickstart.catalog;

import org.salespointframework.catalog.Catalog;


public interface ProductCatalog extends Catalog<CatalogItem> {
    
    default CatalogItem findItemByName(String name) {
		return findByName(name).iterator().next();
	}

}
