package kickstart.catalog;

import static org.salespointframework.core.Currencies.EURO;

import org.javamoney.moneta.Money;
import org.salespointframework.core.DataInitializer;
import org.salespointframework.quantity.Metric;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import com.mysema.commons.lang.Assert;

import kickstart.inventory.Ingredient;

@Component
@Order(20)
public class CatalogInitializer implements DataInitializer {

	private final ProductCatalog catalog;

	CatalogInitializer(ProductCatalog catalog) {
		Assert.notNull(catalog, "Catalog must not be null!");
		this.catalog = catalog;
	}

	@Override
	public void initialize() {
		// Check if the catalog is empty or not
		if (catalog.findAll().iterator().hasNext()) {
			return;
		}

		// Initialize ingredients for all the branch shops and save them to catalog
		Ingredient svs_salami = new Ingredient("Salami", "SuedvorstadtSalami", Money.of(4, EURO), Metric.KILOGRAM);
		svs_salami.addCategory("pizzaIngredient");
		svs_salami.addCategory("SuedvorstadtIngredient");

		Ingredient as_salami = new Ingredient("Salami", "AltstadtSalami", Money.of(4, EURO), Metric.KILOGRAM);
		as_salami.addCategory("pizzaIngredient");
		as_salami.addCategory("AltstadtIngredient");

		Ingredient neus_salami = new Ingredient("Salami", "NeustadtSalami", Money.of(4, EURO), Metric.KILOGRAM);
		neus_salami.addCategory("pizzaIngredient");
		neus_salami.addCategory("NeustadtIngredient");

		Ingredient svs_schinken = new Ingredient("Schinken", "SuedvorstadtSchinken", Money.of(3.5, EURO),
				Metric.KILOGRAM);
		svs_schinken.addCategory("pizzaIngredient");
		svs_schinken.addCategory("SuedvorstadtIngredient");

		Ingredient as_schinken = new Ingredient("Schinken", "AltstadtSchinken", Money.of(3.5, EURO), Metric.KILOGRAM);
		as_schinken.addCategory("pizzaIngredient");
		as_schinken.addCategory("AltstadtIngredient");

		Ingredient neus_schinken = new Ingredient("Schinken", "NeustadtSchinken", Money.of(3.5, EURO), Metric.KILOGRAM);
		neus_schinken.addCategory("pizzaIngredient");
		neus_schinken.addCategory("NeustadtIngredient");

		Ingredient svs_kaese = new Ingredient("Käse", "SuedvorstadtKaese", Money.of(2, EURO), Metric.KILOGRAM);
		svs_kaese.addCategory("pizzaIngredient");
		svs_kaese.addCategory("SuedvorstadtIngredient");

		Ingredient as_kaese = new Ingredient("Käse", "AltstadtKaese", Money.of(2, EURO), Metric.KILOGRAM);
		as_kaese.addCategory("pizzaIngredient");
		as_kaese.addCategory("AltstadtIngredient");

		Ingredient neus_kaese = new Ingredient("Käse", "NeustadtKaese", Money.of(2, EURO), Metric.KILOGRAM);
		neus_kaese.addCategory("pizzaIngredient");
		neus_kaese.addCategory("NeustadtIngredient");

		Ingredient svs_teig = new Ingredient("Teig", "SuedvorstadtTeig", Money.of(3, EURO), Metric.KILOGRAM);
		svs_teig.addCategory("SuedvorstadtIngredient");

		Ingredient as_teig = new Ingredient("Teig", "AltstadtTeig", Money.of(3, EURO), Metric.KILOGRAM);
		as_teig.addCategory("AltstadtIngredient");

		Ingredient neus_teig = new Ingredient("Teig", "NeustadtTeig", Money.of(3, EURO), Metric.KILOGRAM);
		neus_teig.addCategory("NeustadtIngredient");

		Ingredient svs_salat = new Ingredient("Salat", "SuedvorstadtSalat", Money.of(2.5, EURO), Metric.KILOGRAM);
		svs_salat.addCategory("SuedvorstadtIngredient");

		Ingredient as_salat = new Ingredient("Salat", "AltstadtSalat", Money.of(2.5, EURO), Metric.KILOGRAM);
		as_salat.addCategory("AltstadtIngredient");

		Ingredient neus_salat = new Ingredient("Salat", "NeustadtSalat", Money.of(2.5, EURO), Metric.KILOGRAM);
		neus_salat.addCategory("NeustadtIngredient");

		Ingredient svs_wasser = new Ingredient("Wasser", "SuedvorstadtWasser", Money.of(2, EURO), Metric.LITER);
		svs_wasser.addCategory("SuedvorstadtIngredient");

		Ingredient as_wasser = new Ingredient("Wasser", "AltstadtWasser", Money.of(2, EURO), Metric.LITER);
		as_wasser.addCategory("AltstadtIngredient");

		Ingredient neus_wasser = new Ingredient("Wasser", "NeustadtWasser", Money.of(2, EURO), Metric.LITER);
		neus_wasser.addCategory("NeustadtIngredient");

		Ingredient svs_cola = new Ingredient("Cola", "SuedvorstadtCola", Money.of(3.5, EURO), Metric.LITER);
		svs_cola.addCategory("SuedvorstadtIngredient");

		Ingredient as_cola = new Ingredient("Cola", "AltstadtCola", Money.of(3.5, EURO), Metric.LITER);
		as_cola.addCategory("AltstadtIngredient");

		Ingredient neus_cola = new Ingredient("Cola", "NeustadtCola", Money.of(3.5, EURO), Metric.LITER);
		neus_cola.addCategory("NeustadtIngredient");

		Ingredient svs_fanta = new Ingredient("Fanta", "SuedvorstadtFanta", Money.of(3, EURO), Metric.LITER);
		svs_fanta.addCategory("SuedvorstadtIngredient");

		Ingredient as_fanta = new Ingredient("Fanta", "AltstadtFanta", Money.of(3, EURO), Metric.LITER);
		as_fanta.addCategory("AltstadtIngredient");

		Ingredient neus_fanta = new Ingredient("Fanta", "NeustadtFanta", Money.of(3, EURO), Metric.LITER);
		neus_fanta.addCategory("NeustadtIngredient");

		Ingredient svs_set = new Ingredient("Besteck-Set", "SuedvorstadtSet", Money.of(15, EURO), Metric.UNIT);
		svs_set.addCategory("SuedvorstadtIngredient");

		Ingredient as_set = new Ingredient("Besteck-Set", "AltstadtSet", Money.of(15, EURO), Metric.UNIT);
		as_set.addCategory("AltstadtIngredient");

		Ingredient neus_set = new Ingredient("Besteck-Set", "NeustadtSet", Money.of(15, EURO), Metric.UNIT);
		neus_set.addCategory("NeustadtIngredient");

		catalog.save(svs_salami);
		catalog.save(as_salami);
		catalog.save(neus_salami);
		catalog.save(svs_schinken);
		catalog.save(as_schinken);
		catalog.save(neus_schinken);
		catalog.save(svs_kaese);
		catalog.save(as_kaese);
		catalog.save(neus_kaese);
		catalog.save(svs_teig);
		catalog.save(as_teig);
		catalog.save(neus_teig);
		catalog.save(svs_salat);
		catalog.save(as_salat);
		catalog.save(neus_salat);
		catalog.save(svs_wasser);
		catalog.save(as_wasser);
		catalog.save(neus_wasser);
		catalog.save(svs_cola);
		catalog.save(as_cola);
		catalog.save(neus_cola);
		catalog.save(svs_fanta);
		catalog.save(as_fanta);
		catalog.save(neus_fanta);
		catalog.save(svs_set);
		catalog.save(as_set);
		catalog.save(neus_set);

		// Initialize DisplayItems for each branch shop and save them to catalog
		DisplayItem svs_pizzaSalami = new DisplayItem("Pizza Salami", "SuedvorstadtPizzaSalami", Metric.UNIT,
				"/resources/assets/catalog/Pizza_Salami.jpg");
		svs_pizzaSalami.addOrUpdateIngredient(catalog.findItemByName("SuedvorstadtTeig"), 1);
		svs_pizzaSalami.addOrUpdateIngredient(catalog.findItemByName("SuedvorstadtKaese"), 2);
		svs_pizzaSalami.addOrUpdateIngredient(catalog.findItemByName("SuedvorstadtSalami"), 2);
		svs_pizzaSalami.addCategory("SuedvorstadtPizza");

		DisplayItem as_pizzaSalami = new DisplayItem("Pizza Salami", "AltstadtPizzaSalami", Metric.UNIT,
				"/resources/assets/catalog/Pizza_Salami.jpg");
		as_pizzaSalami.addOrUpdateIngredient(catalog.findItemByName("AltstadtTeig"), 1);
		as_pizzaSalami.addOrUpdateIngredient(catalog.findItemByName("AltstadtKaese"), 2);
		as_pizzaSalami.addOrUpdateIngredient(catalog.findItemByName("AltstadtSalami"), 2);
		as_pizzaSalami.addCategory("AltstadtPizza");

		DisplayItem neus_pizzaSalami = new DisplayItem("Pizza Salami", "NeustadtPizzaSalami", Metric.UNIT,
				"/resources/assets/catalog/Pizza_Salami.jpg");
		neus_pizzaSalami.addOrUpdateIngredient(catalog.findItemByName("NeustadtTeig"), 1);
		neus_pizzaSalami.addOrUpdateIngredient(catalog.findItemByName("NeustadtKaese"), 2);
		neus_pizzaSalami.addOrUpdateIngredient(catalog.findItemByName("NeustadtSalami"), 2);
		neus_pizzaSalami.addCategory("NeustadtPizza");

		DisplayItem svs_pizzaMargherita = new DisplayItem("Pizza Margherita", "SuedvorstadtPizzaMagherita", Metric.UNIT,
				"/resources/assets/catalog/Pizza_Margherita.jpg");
		svs_pizzaMargherita.addOrUpdateIngredient(catalog.findItemByName("SuedvorstadtTeig"), 1);
		svs_pizzaMargherita.addOrUpdateIngredient(catalog.findItemByName("SuedvorstadtKaese"), 4);
		svs_pizzaMargherita.addCategory("SuedvorstadtPizza");

		DisplayItem as_pizzaMargherita = new DisplayItem("Pizza Margherita", "AltstadtPizzaMagherita", Metric.UNIT,
				"/resources/assets/catalog/Pizza_Margherita.jpg");
		as_pizzaMargherita.addOrUpdateIngredient(catalog.findItemByName("AltstadtTeig"), 1);
		as_pizzaMargherita.addOrUpdateIngredient(catalog.findItemByName("AltstadtKaese"), 4);
		as_pizzaMargherita.addCategory("AltstadtPizza");

		DisplayItem neus_pizzaMargherita = new DisplayItem("Pizza Margherita", "NeustadtPizzaMagherita", Metric.UNIT,
				"/resources/assets/catalog/Pizza_Margherita.jpg");
		neus_pizzaMargherita.addOrUpdateIngredient(catalog.findItemByName("NeustadtTeig"), 1);
		neus_pizzaMargherita.addOrUpdateIngredient(catalog.findItemByName("NeustadtKaese"), 4);
		neus_pizzaMargherita.addCategory("NeustadtPizza");

		DisplayItem svs_pizzaSpeziale = new DisplayItem("Pizza Speziale", "SuedvorstadtPizzaSpeziale", Metric.UNIT,
				"/resources/assets/catalog/Pizza_Speziale.jpg");
		svs_pizzaSpeziale.addOrUpdateIngredient(catalog.findItemByName("SuedvorstadtTeig"), 1);
		svs_pizzaSpeziale.addOrUpdateIngredient(catalog.findItemByName("SuedvorstadtKaese"), 2);
		svs_pizzaSpeziale.addOrUpdateIngredient(catalog.findItemByName("SuedvorstadtSalami"), 2);
		svs_pizzaSpeziale.addOrUpdateIngredient(catalog.findItemByName("SuedvorstadtSchinken"), 2);
		svs_pizzaSpeziale.addCategory("SuedvorstadtPizza");

		DisplayItem as_pizzaSpeziale = new DisplayItem("Pizza Speziale", "AltstadtPizzaSpeziale", Metric.UNIT,
				"/resources/assets/catalog/Pizza_Speziale.jpg");
		as_pizzaSpeziale.addOrUpdateIngredient(catalog.findItemByName("AltstadtTeig"), 1);
		as_pizzaSpeziale.addOrUpdateIngredient(catalog.findItemByName("AltstadtKaese"), 2);
		as_pizzaSpeziale.addOrUpdateIngredient(catalog.findItemByName("AltstadtSalami"), 2);
		as_pizzaSpeziale.addOrUpdateIngredient(catalog.findItemByName("AltstadtSchinken"), 2);
		as_pizzaSpeziale.addCategory("AltstadtPizza");

		DisplayItem neus_pizzaSpeziale = new DisplayItem("Pizza Speziale", "NeustadtPizzaSpeziale", Metric.UNIT,
				"/resources/assets/catalog/Pizza_Speziale.jpg");
		neus_pizzaSpeziale.addOrUpdateIngredient(catalog.findItemByName("NeustadtTeig"), 1);
		neus_pizzaSpeziale.addOrUpdateIngredient(catalog.findItemByName("NeustadtKaese"), 2);
		neus_pizzaSpeziale.addOrUpdateIngredient(catalog.findItemByName("NeustadtSalami"), 2);
		neus_pizzaSpeziale.addOrUpdateIngredient(catalog.findItemByName("NeustadtSchinken"), 2);
		neus_pizzaSpeziale.addCategory("NeustadtPizza");

		DisplayItem svs_Cola = new DisplayItem("Cola", "SuedvorstadtCola", Metric.UNIT,
				"/resources/assets/catalog/Cola.jpg");
		svs_Cola.addOrUpdateIngredient(catalog.findItemByName("SuedvorstadtCola"), 1);
		svs_Cola.addCategory("SuedvorstadtDrinks");

		DisplayItem as_Cola = new DisplayItem("Cola", "AltstadtCola", Metric.UNIT,
				"/resources/assets/catalog/Cola.jpg");
		as_Cola.addOrUpdateIngredient(catalog.findItemByName("AltstadtCola"), 1);
		as_Cola.addCategory("AltstadtDrinks");

		DisplayItem neus_Cola = new DisplayItem("Cola", "NeustadtCola", Metric.UNIT,
				"/resources/assets/catalog/Cola.jpg");
		neus_Cola.addOrUpdateIngredient(catalog.findItemByName("NeustadtCola"), 1);
		neus_Cola.addCategory("NeustadtDrinks");

		DisplayItem svs_Wasser = new DisplayItem("Wasser", "SuedvorstadtWasser", Metric.UNIT,
				"/resources/assets/catalog/Wasser.jpg");
		svs_Wasser.addOrUpdateIngredient(catalog.findItemByName("SuedvorstadtWasser"), 1);
		svs_Wasser.addCategory("SuedvorstadtDrinks");

		DisplayItem as_Wasser = new DisplayItem("Wasser", "AltstadtWasser", Metric.UNIT,
				"/resources/assets/catalog/Wasser.jpg");
		as_Wasser.addOrUpdateIngredient(catalog.findItemByName("AltstadtWasser"), 1);
		as_Wasser.addCategory("AltstadtDrinks");

		DisplayItem neus_Wasser = new DisplayItem("Wasser", "NeustadtWasser", Metric.UNIT,
				"/resources/assets/catalog/Wasser.jpg");
		neus_Wasser.addOrUpdateIngredient(catalog.findItemByName("NeustadtWasser"), 1);
		neus_Wasser.addCategory("NeustadtDrinks");

		DisplayItem svs_Fanta = new DisplayItem("Fanta", "SuedvorstadtFanta", Metric.UNIT,
				"/resources/assets/catalog/Fanta.jpg");
		svs_Fanta.addOrUpdateIngredient(catalog.findItemByName("SuedvorstadtFanta"), 1);
		svs_Fanta.addCategory("SuedvorstadtDrinks");

		DisplayItem as_Fanta = new DisplayItem("Fanta", "AltstadtFanta", Metric.UNIT,
				"/resources/assets/catalog/Fanta.jpg");
		as_Fanta.addOrUpdateIngredient(catalog.findItemByName("AltstadtFanta"), 1);
		as_Fanta.addCategory("AltstadtDrinks");

		DisplayItem neus_Fanta = new DisplayItem("Fanta", "NeustadtFanta", Metric.UNIT,
				"/resources/assets/catalog/Fanta.jpg");
		neus_Fanta.addOrUpdateIngredient(catalog.findItemByName("NeustadtFanta"), 1);
		neus_Fanta.addCategory("NeustadtDrinks");

		DisplayItem svs_Set = new DisplayItem("Besteck-Set", "SuedvorstadtSet", Metric.UNIT,
				"/resources/assets/catalog/Set.jpg");
		svs_Set.addOrUpdateIngredient(catalog.findItemByName("SuedvorstadtSet"), 1);
		svs_Set.addCategory("SuedvorstadtSet");

		DisplayItem as_Set = new DisplayItem("Besteck-Set", "AltstadtSet", Metric.UNIT,
				"/resources/assets/catalog/Set.jpg");
		as_Set.addOrUpdateIngredient(catalog.findItemByName("AltstadtSet"), 1);
		as_Set.addCategory("AltstadtSet");

		DisplayItem neus_Set = new DisplayItem("Besteck-Set", "NeustadtSet", Metric.UNIT,
				"/resources/assets/catalog/Set.jpg");
		neus_Set.addOrUpdateIngredient(catalog.findItemByName("NeustadtSet"), 1);
		neus_Set.addCategory("NeustadtSet");

		catalog.save(svs_pizzaSalami);
		catalog.save(as_pizzaSalami);
		catalog.save(neus_pizzaSalami);
		catalog.save(svs_pizzaMargherita);
		catalog.save(as_pizzaMargherita);
		catalog.save(neus_pizzaMargherita);
		catalog.save(svs_pizzaSpeziale);
		catalog.save(as_pizzaSpeziale);
		catalog.save(neus_pizzaSpeziale);
		catalog.save(svs_Cola);
		catalog.save(as_Cola);
		catalog.save(neus_Cola);
		catalog.save(svs_Wasser);
		catalog.save(as_Wasser);
		catalog.save(neus_Wasser);
		catalog.save(svs_Fanta);
		catalog.save(as_Fanta);
		catalog.save(neus_Fanta);
		catalog.save(svs_Set);
		catalog.save(as_Set);
		catalog.save(neus_Set);

		System.out.println("Catalog initialized");
	}
}
