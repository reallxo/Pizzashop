package kickstart.catalog;

import java.util.HashSet;
import java.util.Set;

import com.mysema.commons.lang.Assert;

public class Catalog {
    
    private Set<CatalogItem> catalogItems;

    public Catalog() {
        catalogItems = new HashSet<>();
    }

    public void add(CatalogItem item) {
        Assert.notNull(item, "Item must not be null!");
        catalogItems.add(item);
    }

    public Set<CatalogItem> get() {
        return catalogItems;
    }

}
