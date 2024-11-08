package catalog;

import java.util.Set;

import com.mysema.commons.lang.Assert;

import inventory.ingredient;


public class CatalogItem{
    
    private Set<ingredient> ingridients;
    private String name, image;

    // TODO: derived attribute price

    public CatalogItem(Set<ingredient> ingridients, String name, String image) {
        Assert.notNull(ingridients, "Ingridients must not be null");
        Assert.notNull(image, "Image must not be null");
        Assert.notNull(name, "Name must not be null");

        this.ingridients = ingridients;
        this.image = image;
        this.name = name;
    }

}
