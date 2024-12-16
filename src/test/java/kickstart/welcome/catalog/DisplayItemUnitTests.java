package kickstart.welcome.catalog;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.salespointframework.core.Currencies.EURO;
import static org.salespointframework.core.Currencies.ZERO_EURO;

import org.javamoney.moneta.Money;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.salespointframework.quantity.Metric;
import org.salespointframework.quantity.Quantity;

import kickstart.catalog.DisplayItem;
import kickstart.inventory.Ingredient;

public class DisplayItemUnitTests {

    private DisplayItem displayItem;
    private Ingredient ingredient1;
    private Ingredient ingredient2;

    @BeforeEach
    void setup() {
        displayItem = new DisplayItem("Test Meal","Test Meal", Metric.UNIT, "/resources/assets/catalog/Cola.jpg");

        ingredient1 = mock(Ingredient.class);
        ingredient2 = mock(Ingredient.class);

        when(ingredient1.getName()).thenReturn("Ingredient 1");
        when(ingredient2.getName()).thenReturn("Ingredient 2");

		when(ingredient1.getDisplayName()).thenReturn("Ingredient 1");
		when(ingredient2.getDisplayName()).thenReturn("Ingredient 2");

        when(ingredient1.getPrice()).thenReturn(Money.of(3, EURO));
        when(ingredient2.getPrice()).thenReturn(Money.of(5, EURO));

        when(ingredient1.getMetric()).thenReturn(Metric.KILOGRAM);
        when(ingredient2.getMetric()).thenReturn(Metric.LITER);
    }

    @Test
    void DisplayItemConstructor() {
        // First test an empty constructor
        DisplayItem testDisplayItem = new DisplayItem();
        assertEquals(null, testDisplayItem.getName());
        assertEquals(null, testDisplayItem.getMetric());
        assertEquals(null, testDisplayItem.getPrice());
        assertEquals(null, testDisplayItem.getImageURL());
        assertEquals(ZERO_EURO, testDisplayItem.getBias());
        assertTrue(testDisplayItem.getCategories().get().anyMatch(category -> category.equals("displayItem")));

        // Then test one with values
        testDisplayItem = new DisplayItem("TestItem","Test", Metric.UNIT, "/resources/assets/catalog/Cola.jpg");
        assertEquals("Test", testDisplayItem.getName());
        assertEquals(Metric.UNIT, testDisplayItem.getMetric());
        assertEquals(ZERO_EURO, testDisplayItem.getPrice());
        assertEquals("/resources/assets/catalog/Cola.jpg", testDisplayItem.getImageURL());
        assertEquals(ZERO_EURO, testDisplayItem.getBias());
        assertTrue(testDisplayItem.getCategories().get().anyMatch(category -> category.equals("displayItem")));
    }

    @Test
    void addOrUpdateIngredient() {
        // Test if method throws if argument is not instanceof Ingredient
        DisplayItem illegalArg = new DisplayItem();
        assertThrows(IllegalArgumentException.class, () -> {
            displayItem.addOrUpdateIngredient(illegalArg, 1);
        });

        // Test if simply adding an ingredient works
        displayItem.addOrUpdateIngredient(ingredient1, 2);
        assertTrue(displayItem.getIngredients().containsKey(ingredient1));
        assertEquals(2, displayItem.getIngredientQuantity(ingredient1));

        // Then try to update that item by increasing its amount
        displayItem.addOrUpdateIngredient(ingredient1, 3);
        assertEquals(5, displayItem.getIngredientQuantity(ingredient1));

        // Then decrement the amount
        displayItem.addOrUpdateIngredient(ingredient1, -2);
        assertEquals(3, displayItem.getIngredientQuantity(ingredient1));

        // Then remove the item by matching the exact amount
        displayItem.addOrUpdateIngredient(ingredient1, -3);
        assertFalse(displayItem.getIngredients().containsKey(ingredient1));
        assertEquals(0, displayItem.getIngredientQuantity(ingredient1));

        // Then remove the item by overshooting the amount
        displayItem.addOrUpdateIngredient(ingredient1, 1);
        displayItem.addOrUpdateIngredient(ingredient1, -3);
        assertFalse(displayItem.getIngredients().containsKey(ingredient1));
        assertEquals(0, displayItem.getIngredientQuantity(ingredient1));

        // Lastly try to add an item with negative amount
        displayItem.addOrUpdateIngredient(ingredient1, -6);
        assertFalse(displayItem.getIngredients().containsKey(ingredient1));
        assertEquals(0, displayItem.getIngredientQuantity(ingredient1));
    }

    @Test
    void calculatePrice() {
        // First test if an empty DisplayItem returns 0 EURO
        assertEquals(ZERO_EURO, displayItem.getPrice());

        // Then add an Ingredient
        displayItem.addOrUpdateIngredient(ingredient1, 5);
        assertEquals(Money.of(15, EURO), displayItem.getPrice());

        // Then decrease the amount of the Ingredient
        displayItem.addOrUpdateIngredient(ingredient1, -2);
        assertEquals(Money.of(9, EURO), displayItem.getPrice());

        // Lastly add another Ingredient
        displayItem.addOrUpdateIngredient(ingredient2, 2);
        assertEquals(Money.of(19, EURO), displayItem.getPrice());
    }

    @Test
    void printIngredients() {
        // First test if an empty DisplayItems returns the empty string
        assertEquals("", displayItem.printIngredients());

        // Then check add an Ingredient
        displayItem.addOrUpdateIngredient(ingredient1, 1);
        assertEquals("Ingredient 1", displayItem.printIngredients());

        // Then add another one
        displayItem.addOrUpdateIngredient(ingredient2, 1);
        assertEquals("Ingredient 1, Ingredient 2", displayItem.printIngredients());

        // Lastly update an Item to see if the quantity makes a difference
        displayItem.addOrUpdateIngredient(ingredient2, 3);
        assertEquals("Ingredient 1, Ingredient 2", displayItem.printIngredients());
    }

    @Test
    void getIngredients() {
        // First check if an empty DisplayItem returns an empty map
        assertTrue(displayItem.getIngredients().isEmpty());

        // Then add an Ingredient
        displayItem.addOrUpdateIngredient(ingredient1, 3);
        assertEquals(1, displayItem.getIngredients().size());
        assertEquals(Quantity.of(3, Metric.KILOGRAM), displayItem.getIngredients().get(ingredient1));

        // Then update that Ingredient
        displayItem.addOrUpdateIngredient(ingredient1, 2);
        assertEquals(1, displayItem.getIngredients().size());
        assertEquals(Quantity.of(5, Metric.KILOGRAM), displayItem.getIngredients().get(ingredient1));

        // Then add a second ingredient
        displayItem.addOrUpdateIngredient(ingredient2, 1);
        assertEquals(2, displayItem.getIngredients().size());
        assertEquals(Quantity.of(5, Metric.KILOGRAM), displayItem.getIngredients().get(ingredient1));
        assertEquals(Quantity.of(1, Metric.LITER), displayItem.getIngredients().get(ingredient2));

        // Lastly delete a Ingredient
        displayItem.addOrUpdateIngredient(ingredient1, -5);
        assertEquals(1, displayItem.getIngredients().size());
        assertFalse(displayItem.getIngredients().containsKey(ingredient1));
        assertEquals(Quantity.of(1, Metric.LITER), displayItem.getIngredients().get(ingredient2));
    }

    @Test
    void getIngredientQunatity() {
        // Test if method throws if argument is not instanceof Ingredient
        DisplayItem illegalArg = new DisplayItem();
        assertThrows(IllegalArgumentException.class, () -> {
            displayItem.getIngredientQuantity(illegalArg);
        });

        // First check if it returns 0 for Elements it does not contain
        assertEquals(0, displayItem.getIngredientQuantity(ingredient1));

        // Then add an Ingredient
        displayItem.addOrUpdateIngredient(ingredient1, 1);
        assertEquals(1, displayItem.getIngredientQuantity(ingredient1));

        // Update that Ingredient
        displayItem.addOrUpdateIngredient(ingredient1, 4);
        assertEquals(5, displayItem.getIngredientQuantity(ingredient1));

        // Lastly delete the Ingredient
        displayItem.addOrUpdateIngredient(ingredient1, -5);
        assertEquals(0, displayItem.getIngredientQuantity(ingredient1));
    }

    @Test
    void setImageURL() {
        // First try to set imageURL to null
        assertThrows(IllegalArgumentException.class, () -> {
            displayItem.setImageURL(null);
        });

        // Then try to set it to the empty string
        assertThrows(IllegalArgumentException.class, () -> {
            displayItem.setImageURL("");
        });

        // Finally set an legit value and see if it returns successfully
        displayItem.setImageURL("TEST");
        assertEquals("TEST", displayItem.getImageURL());
    }

    @Test
    void setBias() {
        // First try to add bias of null
        assertThrows(IllegalArgumentException.class, () -> {
            displayItem.setBias(null);
        });

        // Then try to add an legit bias
        displayItem.setBias(Money.of(10, EURO));
        assertEquals(Money.of(10, EURO), displayItem.getBias());
    }

}
