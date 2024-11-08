package kickstart.catalog;

import java.util.Set;

import com.mysema.commons.lang.Assert;

import kickstart.inventory.Ingredient;


public class CatalogItem{
    
    private Set<Ingredient> ingredients;
    private String name, image;

    // TODO: derived attribute price

    public CatalogItem(Set<Ingredient> ingredients, String name, String image) {
        Assert.notNull(ingredients, "Ingredients must not be null");
        Assert.notNull(image, "Image must not be null");
        Assert.notNull(name, "Name must not be null");

        this.ingredients = ingredients;
        this.image = image;
        this.name = name;
    }

}
