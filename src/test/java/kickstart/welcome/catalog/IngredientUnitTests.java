package kickstart.welcome.catalog;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.salespointframework.core.Currencies.EURO;

import org.javamoney.moneta.Money;
import org.junit.jupiter.api.Test;
import org.salespointframework.quantity.Metric;

import kickstart.inventory.Ingredient;

public class IngredientUnitTests {

    private Ingredient ingredient;

    @Test
    void ingredientConstructor() {
        // First test an empty Ingredient
        ingredient = new Ingredient();
        assertEquals(ingredient.getName(), null);
        assertEquals(ingredient.getPrice(), null);
        assertEquals(ingredient.getMetric(), null);
        assertTrue(ingredient.getCategories().get().anyMatch(category -> category.equals("ingredient")));

        // Then an Ingredient with values
        ingredient = new Ingredient("Test", "Test", Money.of(5, EURO), Metric.KILOGRAM);
        assertEquals(ingredient.getName(), "Test");
        assertEquals(ingredient.getPrice(), Money.of(5, EURO));
        assertEquals(ingredient.getMetric(), Metric.KILOGRAM);
        assertTrue(ingredient.getCategories().get().anyMatch(category -> category.equals("ingredient")));
    }

    @Test
    void printIngredients() {
        // First test an empty Ingredient
        ingredient = new Ingredient();
        assertEquals(ingredient.printIngredients(), null);

        // Then an Ingredient with values
        ingredient = new Ingredient("Test", "Test", Money.of(5, EURO), Metric.KILOGRAM);
        assertEquals(ingredient.printIngredients(), "Test");
    }

    @Test
    void getIngredients() {
        // This should always throw
        ingredient = new Ingredient("Test", "Test", Money.of(5, EURO), Metric.KILOGRAM);
        assertThrows(NullPointerException.class, () -> {
            ingredient.getIngredients();
        });
    }

}
