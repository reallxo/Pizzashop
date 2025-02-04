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

		// --------------------------------------------------------------------
		// Initialize ingredients for all locations and save them to catalog
		// --------------------------------------------------------------------

		Ingredient ing_svs_salami = new Ingredient("Salami", "Ingredient:SuedvorstadtSalami", Money.of(4, EURO),
				Metric.KILOGRAM);
		ing_svs_salami.addCategory("pizzaIngredient");
		ing_svs_salami.addCategory("SuedvorstadtIngredient");

		Ingredient ing_as_salami = new Ingredient("Salami", "Ingredient:AltstadtSalami", Money.of(4, EURO),
				Metric.KILOGRAM);
		ing_as_salami.addCategory("pizzaIngredient");
		ing_as_salami.addCategory("AltstadtIngredient");

		Ingredient ing_neus_salami = new Ingredient("Salami", "Ingredient:NeustadtSalami", Money.of(4, EURO),
				Metric.KILOGRAM);
		ing_neus_salami.addCategory("pizzaIngredient");
		ing_neus_salami.addCategory("NeustadtIngredient");

		Ingredient ing_svs_schinken = new Ingredient("Schinken", "Ingredient:SuedvorstadtSchinken", Money.of(3.5, EURO),
				Metric.KILOGRAM);
		ing_svs_schinken.addCategory("pizzaIngredient");
		ing_svs_schinken.addCategory("SuedvorstadtIngredient");

		Ingredient ing_as_schinken = new Ingredient("Schinken", "Ingredient:AltstadtSchinken", Money.of(3.5, EURO),
				Metric.KILOGRAM);
		ing_as_schinken.addCategory("pizzaIngredient");
		ing_as_schinken.addCategory("AltstadtIngredient");

		Ingredient ing_neus_schinken = new Ingredient("Schinken", "Ingredient:NeustadtSchinken", Money.of(3.5, EURO),
				Metric.KILOGRAM);
		ing_neus_schinken.addCategory("pizzaIngredient");
		ing_neus_schinken.addCategory("NeustadtIngredient");

		Ingredient ing_svs_kaese = new Ingredient("Käse", "Ingredient:SuedvorstadtKaese", Money.of(2, EURO),
				Metric.KILOGRAM);
		ing_svs_kaese.addCategory("pizzaIngredient");
		ing_svs_kaese.addCategory("SuedvorstadtIngredient");

		Ingredient ing_as_kaese = new Ingredient("Käse", "Ingredient:AltstadtKaese", Money.of(2, EURO),
				Metric.KILOGRAM);
		ing_as_kaese.addCategory("pizzaIngredient");
		ing_as_kaese.addCategory("AltstadtIngredient");

		Ingredient ing_neus_kaese = new Ingredient("Käse", "Ingredient:NeustadtKaese", Money.of(2, EURO),
				Metric.KILOGRAM);
		ing_neus_kaese.addCategory("pizzaIngredient");
		ing_neus_kaese.addCategory("NeustadtIngredient");

		Ingredient ing_svs_teig = new Ingredient("Teig", "Ingredient:SuedvorstadtTeig", Money.of(3, EURO),
				Metric.KILOGRAM);
		ing_svs_teig.addCategory("SuedvorstadtIngredient");

		Ingredient ing_as_teig = new Ingredient("Teig", "Ingredient:AltstadtTeig", Money.of(3, EURO), Metric.KILOGRAM);
		ing_as_teig.addCategory("AltstadtIngredient");

		Ingredient ing_neus_teig = new Ingredient("Teig", "Ingredient:NeustadtTeig", Money.of(3, EURO),
				Metric.KILOGRAM);
		ing_neus_teig.addCategory("NeustadtIngredient");

		Ingredient ing_svs_salat = new Ingredient("Salat", "Ingredient:SuedvorstadtSalat", Money.of(2.5, EURO),
				Metric.KILOGRAM);
		ing_svs_salat.addCategory("SuedvorstadtIngredient");

		Ingredient ing_as_salat = new Ingredient("Salat", "Ingredient:AltstadtSalat", Money.of(2.5, EURO),
				Metric.KILOGRAM);
		ing_as_salat.addCategory("AltstadtIngredient");

		Ingredient ing_neus_salat = new Ingredient("Salat", "Ingredient:NeustadtSalat", Money.of(2.5, EURO),
				Metric.KILOGRAM);
		ing_neus_salat.addCategory("NeustadtIngredient");

		Ingredient ing_svs_wasser = new Ingredient("Wasser", "Ingredient:SuedvorstadtWasser", Money.of(2, EURO),
				Metric.LITER);
		ing_svs_wasser.addCategory("SuedvorstadtIngredient");

		Ingredient ing_as_wasser = new Ingredient("Wasser", "Ingredient:AltstadtWasser", Money.of(2, EURO),
				Metric.LITER);
		ing_as_wasser.addCategory("AltstadtIngredient");

		Ingredient ing_neus_wasser = new Ingredient("Wasser", "Ingredient:NeustadtWasser", Money.of(2, EURO),
				Metric.LITER);
		ing_neus_wasser.addCategory("NeustadtIngredient");

		Ingredient ing_svs_cola = new Ingredient("Cola", "Ingredient:SuedvorstadtCola", Money.of(3.5, EURO),
				Metric.LITER);
		ing_svs_cola.addCategory("SuedvorstadtIngredient");

		Ingredient ing_as_cola = new Ingredient("Cola", "Ingredient:AltstadtCola", Money.of(3.5, EURO), Metric.LITER);
		ing_as_cola.addCategory("AltstadtIngredient");

		Ingredient ing_neus_cola = new Ingredient("Cola", "Ingredient:NeustadtCola", Money.of(3.5, EURO), Metric.LITER);
		ing_neus_cola.addCategory("NeustadtIngredient");

		Ingredient ing_svs_fanta = new Ingredient("Fanta", "Ingredient:SuedvorstadtFanta", Money.of(3, EURO),
				Metric.LITER);
		ing_svs_fanta.addCategory("SuedvorstadtIngredient");

		Ingredient ing_as_fanta = new Ingredient("Fanta", "Ingredient:AltstadtFanta", Money.of(3, EURO), Metric.LITER);
		ing_as_fanta.addCategory("AltstadtIngredient");

		Ingredient ing_neus_fanta = new Ingredient("Fanta", "Ingredient:NeustadtFanta", Money.of(3, EURO),
				Metric.LITER);
		ing_neus_fanta.addCategory("NeustadtIngredient");

		Ingredient ing_svs_set = new Ingredient("Besteck-Set", "Ingredient:SuedvorstadtSet", Money.of(15, EURO),
				Metric.UNIT);
		ing_svs_set.addCategory("SuedvorstadtIngredient");

		Ingredient ing_as_set = new Ingredient("Besteck-Set", "Ingredient:AltstadtSet", Money.of(15, EURO),
				Metric.UNIT);
		ing_as_set.addCategory("AltstadtIngredient");

		Ingredient ing_neus_set = new Ingredient("Besteck-Set", "Ingredient:NeustadtSet", Money.of(15, EURO),
				Metric.UNIT);
		ing_neus_set.addCategory("NeustadtIngredient");

		// Präsi
		Ingredient ing_svs_champingons = new Ingredient("Champingons", "Ingredient:SuedvorstadtChampingons",
				Money.of(2, EURO), Metric.KILOGRAM);
		ing_svs_champingons.addCategory("SuedvorstadtIngredient");
		ing_svs_champingons.addCategory("pizzaIngredient");

		Ingredient ing_as_champingons = new Ingredient("Champingons", "Ingredient:AltstadtChampingons",
				Money.of(2, EURO), Metric.KILOGRAM);
		ing_as_champingons.addCategory("AltstadtIngredient");
		ing_as_champingons.addCategory("pizzaIngredient");

		Ingredient ing_neus_champingons = new Ingredient("Champingons", "Ingredient:NeustadtIngredientChampingons",
				Money.of(2, EURO), Metric.KILOGRAM);
		ing_neus_champingons.addCategory("NeustadtIngredient");
		ing_neus_champingons.addCategory("pizzaIngredient");

		Ingredient ing_svs_ananas = new Ingredient("Ananas", "Ingredient:SuedvorstadtAnanas", Money.of(2, EURO),
				Metric.KILOGRAM);
		ing_svs_ananas.addCategory("SuedvorstadtIngredient");
		ing_svs_ananas.addCategory("pizzaIngredient");

		Ingredient ing_as_ananas = new Ingredient("Ananas", "Ingredient:AltstadtAnanas", Money.of(2, EURO),
				Metric.KILOGRAM);
		ing_as_ananas.addCategory("AltstadtIngredient");
		ing_as_ananas.addCategory("pizzaIngredient");

		Ingredient ing_neus_ananas = new Ingredient("Ananas", "Ingredient:NeustadtIngredientAnanas", Money.of(2, EURO),
				Metric.KILOGRAM);
		ing_neus_ananas.addCategory("NeustadtIngredient");
		ing_neus_ananas.addCategory("pizzaIngredient");

		Ingredient ing_svs_peperoni = new Ingredient("Peperoni", "Ingredient:SuedvorstadtPeperoni", Money.of(2, EURO),
				Metric.KILOGRAM);
		ing_svs_peperoni.addCategory("SuedvorstadtIngredient");
		ing_svs_peperoni.addCategory("pizzaIngredient");

		Ingredient ing_neus_peperoni = new Ingredient("Peperoni", "Ingredient:AltstadtPeperoni", Money.of(2, EURO),
				Metric.KILOGRAM);
		ing_neus_peperoni.addCategory("AltstadtIngredient");
		ing_neus_peperoni.addCategory("pizzaIngredient");

		Ingredient ing_as_peperoni = new Ingredient("Peperoni", "Ingredient:NeustadtIngredientPeperoni",
				Money.of(2, EURO), Metric.KILOGRAM);
		ing_as_peperoni.addCategory("NeustadtIngredient");
		ing_as_peperoni.addCategory("pizzaIngredient");

		Ingredient ing_svs_tomaten = new Ingredient("Tomaten", "Ingredient:SuedvorstadtTomaten", Money.of(2, EURO),
				Metric.KILOGRAM);
		ing_svs_tomaten.addCategory("SuedvorstadtIngredient");
		ing_svs_tomaten.addCategory("pizzaIngredient");

		Ingredient ing_neus_tomaten = new Ingredient("Tomaten", "Ingredient:AltstadtTomaten", Money.of(2, EURO),
				Metric.KILOGRAM);
		ing_neus_tomaten.addCategory("AltstadtIngredient");
		ing_neus_tomaten.addCategory("pizzaIngredient");

		Ingredient ing_as_tomaten = new Ingredient("Tomaten", "Ingredient:NeustadtIngredientTomaten", Money.of(2, EURO),
				Metric.KILOGRAM);
		ing_as_tomaten.addCategory("NeustadtIngredient");
		ing_as_tomaten.addCategory("pizzaIngredient");

		Ingredient ing_svs_fischkopf = new Ingredient("Fischkopf", "Ingredient:SuedvorstadtFischkopf",
				Money.of(5, EURO), Metric.KILOGRAM);
		ing_svs_fischkopf.addCategory("SuedvorstadtIngredient");
		ing_svs_fischkopf.addCategory("pizzaIngredient");

		Ingredient ing_neus_fischkopf = new Ingredient("Fischkopf", "Ingredient:AltstadtFischkopf", Money.of(5, EURO),
				Metric.KILOGRAM);
		ing_neus_fischkopf.addCategory("AltstadtIngredient");
		ing_neus_fischkopf.addCategory("pizzaIngredient");

		Ingredient ing_as_fischkopf = new Ingredient("Fischkopf", "Ingredient:NeustadtIngredientFischkopf",
				Money.of(5, EURO), Metric.KILOGRAM);
		ing_as_fischkopf.addCategory("NeustadtIngredient");
		ing_as_fischkopf.addCategory("pizzaIngredient");

		catalog.save(ing_svs_salami);
		catalog.save(ing_as_salami);
		catalog.save(ing_neus_salami);
		catalog.save(ing_svs_schinken);
		catalog.save(ing_as_schinken);
		catalog.save(ing_neus_schinken);
		catalog.save(ing_svs_kaese);
		catalog.save(ing_as_kaese);
		catalog.save(ing_neus_kaese);
		catalog.save(ing_svs_teig);
		catalog.save(ing_as_teig);
		catalog.save(ing_neus_teig);
		catalog.save(ing_svs_salat);
		catalog.save(ing_as_salat);
		catalog.save(ing_neus_salat);
		catalog.save(ing_svs_wasser);
		catalog.save(ing_as_wasser);
		catalog.save(ing_neus_wasser);
		catalog.save(ing_svs_cola);
		catalog.save(ing_as_cola);
		catalog.save(ing_neus_cola);
		catalog.save(ing_svs_fanta);
		catalog.save(ing_as_fanta);
		catalog.save(ing_neus_fanta);
		catalog.save(ing_svs_set);
		catalog.save(ing_as_set);
		catalog.save(ing_neus_set);
		catalog.save(ing_svs_champingons);
		catalog.save(ing_as_champingons);
		catalog.save(ing_neus_champingons);
		catalog.save(ing_svs_ananas);
		catalog.save(ing_as_ananas);
		catalog.save(ing_neus_ananas);
		catalog.save(ing_svs_peperoni);
		catalog.save(ing_as_peperoni);
		catalog.save(ing_neus_peperoni);
		catalog.save(ing_svs_tomaten);
		catalog.save(ing_as_tomaten);
		catalog.save(ing_neus_tomaten);
		catalog.save(ing_svs_fischkopf);
		catalog.save(ing_as_fischkopf);
		catalog.save(ing_neus_fischkopf);

		// --------------------------------------------------------------------
		// Initialize DisplayItems for location and save them to catalog
		// --------------------------------------------------------------------

		DisplayItem svs_pizzaSalami = new DisplayItem("Pizza Salami", "SuedvorstadtPizzaSalami", Metric.UNIT,
				"/resources/assets/catalog/Pizza_Salami.jpg");
		svs_pizzaSalami.addOrUpdateIngredient(ing_svs_teig, 1);
		svs_pizzaSalami.addOrUpdateIngredient(ing_svs_kaese, 2);
		svs_pizzaSalami.addOrUpdateIngredient(ing_svs_salami, 2);
		svs_pizzaSalami.addCategory("SuedvorstadtPizza");

		DisplayItem as_pizzaSalami = new DisplayItem("Pizza Salami", "AltstadtPizzaSalami", Metric.UNIT,
				"/resources/assets/catalog/Pizza_Salami.jpg");
		as_pizzaSalami.addOrUpdateIngredient(ing_as_teig, 1);
		as_pizzaSalami.addOrUpdateIngredient(ing_as_kaese, 2);
		as_pizzaSalami.addOrUpdateIngredient(ing_as_salami, 2);
		as_pizzaSalami.addCategory("AltstadtPizza");

		DisplayItem neus_pizzaSalami = new DisplayItem("Pizza Salami", "NeustadtPizzaSalami", Metric.UNIT,
				"/resources/assets/catalog/Pizza_Salami.jpg");
		neus_pizzaSalami.addOrUpdateIngredient(ing_neus_teig, 1);
		neus_pizzaSalami.addOrUpdateIngredient(ing_neus_kaese, 2);
		neus_pizzaSalami.addOrUpdateIngredient(ing_neus_salami, 2);
		neus_pizzaSalami.addCategory("NeustadtPizza");

		DisplayItem svs_pizzaMargherita = new DisplayItem("Pizza Margherita", "SuedvorstadtPizzaMagherita", Metric.UNIT,
				"/resources/assets/catalog/Pizza_Margherita.jpg");
		svs_pizzaMargherita.addOrUpdateIngredient(ing_svs_teig, 1);
		svs_pizzaMargherita.addOrUpdateIngredient(ing_svs_kaese, 4);
		svs_pizzaMargherita.addCategory("SuedvorstadtPizza");

		DisplayItem as_pizzaMargherita = new DisplayItem("Pizza Margherita", "AltstadtPizzaMagherita", Metric.UNIT,
				"/resources/assets/catalog/Pizza_Margherita.jpg");
		as_pizzaMargherita.addOrUpdateIngredient(ing_as_teig, 1);
		as_pizzaMargherita.addOrUpdateIngredient(ing_as_kaese, 4);
		as_pizzaMargherita.addCategory("AltstadtPizza");

		DisplayItem neus_pizzaMargherita = new DisplayItem("Pizza Margherita", "NeustadtPizzaMagherita", Metric.UNIT,
				"/resources/assets/catalog/Pizza_Margherita.jpg");
		neus_pizzaMargherita.addOrUpdateIngredient(ing_neus_teig, 1);
		neus_pizzaMargherita.addOrUpdateIngredient(ing_neus_kaese, 4);
		neus_pizzaMargherita.addCategory("NeustadtPizza");

		DisplayItem svs_pizzaSpeziale = new DisplayItem("Pizza Speziale", "SuedvorstadtPizzaSpeziale", Metric.UNIT,
				"/resources/assets/catalog/Pizza_Speziale.jpg");
		svs_pizzaSpeziale.addOrUpdateIngredient(ing_svs_teig, 1);
		svs_pizzaSpeziale.addOrUpdateIngredient(ing_svs_kaese, 2);
		svs_pizzaSpeziale.addOrUpdateIngredient(ing_svs_salami, 2);
		svs_pizzaSpeziale.addOrUpdateIngredient(ing_svs_schinken, 2);
		svs_pizzaSpeziale.addCategory("SuedvorstadtPizza");

		DisplayItem as_pizzaSpeziale = new DisplayItem("Pizza Speziale", "AltstadtPizzaSpeziale", Metric.UNIT,
				"/resources/assets/catalog/Pizza_Speziale.jpg");
		as_pizzaSpeziale.addOrUpdateIngredient(ing_as_teig, 1);
		as_pizzaSpeziale.addOrUpdateIngredient(ing_as_kaese, 2);
		as_pizzaSpeziale.addOrUpdateIngredient(ing_as_salami, 2);
		as_pizzaSpeziale.addOrUpdateIngredient(ing_as_schinken, 2);
		as_pizzaSpeziale.addCategory("AltstadtPizza");

		DisplayItem neus_pizzaSpeziale = new DisplayItem("Pizza Speziale", "NeustadtPizzaSpeziale", Metric.UNIT,
				"/resources/assets/catalog/Pizza_Speziale.jpg");
		neus_pizzaSpeziale.addOrUpdateIngredient(ing_neus_teig, 1);
		neus_pizzaSpeziale.addOrUpdateIngredient(ing_neus_kaese, 2);
		neus_pizzaSpeziale.addOrUpdateIngredient(ing_neus_salami, 2);
		neus_pizzaSpeziale.addOrUpdateIngredient(ing_neus_schinken, 2);
		neus_pizzaSpeziale.addCategory("NeustadtPizza");

		DisplayItem svs_cola = new DisplayItem("Cola", "SuedvorstadtCola", Metric.UNIT,
				"/resources/assets/catalog/Cola.jpg");
		svs_cola.addOrUpdateIngredient(ing_svs_cola, 1);
		svs_cola.addCategory("SuedvorstadtDrinks");

		DisplayItem svs_gratiscola = new DisplayItem("Gratis Cola", "SuedvorstadtGratisCola", Metric.UNIT,
				"/resources/assets/catalog/Cola.jpg");
		svs_gratiscola.addOrUpdateIngredient(ing_svs_cola, 1);
		svs_gratiscola.setBias(ing_svs_cola.getPrice().negate());
		svs_gratiscola.addCategory("SuedvorstadtGratisDrinks");

		DisplayItem as_cola = new DisplayItem("Cola", "AltstadtCola", Metric.UNIT,
				"/resources/assets/catalog/Cola.jpg");
		as_cola.addOrUpdateIngredient(ing_as_cola, 1);
		as_cola.addCategory("AltstadtDrinks");

		DisplayItem as_gratiscola = new DisplayItem("Gratis Cola", "AltstadtGratisCola", Metric.UNIT,
				"/resources/assets/catalog/Cola.jpg");
		as_gratiscola.addOrUpdateIngredient(ing_as_cola, 1);
		as_gratiscola.setBias(ing_as_cola.getPrice().negate());
		as_gratiscola.addCategory("AltstadtGratisDrinks");

		DisplayItem neus_cola = new DisplayItem("Cola", "NeustadtCola", Metric.UNIT,
				"/resources/assets/catalog/Cola.jpg");
		neus_cola.addOrUpdateIngredient(ing_neus_cola, 1);
		neus_cola.addCategory("NeustadtDrinks");

		DisplayItem neus_gratiscola = new DisplayItem("Gratis Cola", "NeustadtGratisCola", Metric.UNIT,
				"/resources/assets/catalog/Cola.jpg");
		neus_gratiscola.addOrUpdateIngredient(ing_neus_cola, 1);
		neus_gratiscola.setBias(ing_neus_cola.getPrice().negate());
		neus_gratiscola.addCategory("NeustadtGratisDrinks");

		DisplayItem svs_wasser = new DisplayItem("Wasser", "SuedvorstadtWasser", Metric.UNIT,
				"/resources/assets/catalog/Wasser.jpg");
		svs_wasser.addOrUpdateIngredient(ing_svs_wasser, 1);
		svs_wasser.addCategory("SuedvorstadtDrinks");

		DisplayItem svs_gratiswasser = new DisplayItem("Gratis Wasser", "SuedvorstadtGratisWasser", Metric.UNIT,
				"/resources/assets/catalog/Wasser.jpg");
		svs_gratiswasser.addOrUpdateIngredient(ing_svs_wasser, 1);
		svs_gratiswasser.setBias(ing_svs_wasser.getPrice().negate());
		svs_gratiswasser.addCategory("SuedvorstadtGratisDrinks");

		DisplayItem as_wasser = new DisplayItem("Wasser", "AltstadtWasser", Metric.UNIT,
				"/resources/assets/catalog/Wasser.jpg");
		as_wasser.addOrUpdateIngredient(ing_as_wasser, 1);
		as_wasser.addCategory("AltstadtDrinks");

		DisplayItem as_gratiswasser = new DisplayItem("Gratis Wasser", "AltstadtGratisWasser", Metric.UNIT,
				"/resources/assets/catalog/Wasser.jpg");
		as_gratiswasser.addOrUpdateIngredient(ing_as_wasser, 1);
		as_gratiswasser.setBias(ing_as_wasser.getPrice().negate());
		as_gratiswasser.addCategory("AltstadtGratisDrinks");

		DisplayItem neus_wasser = new DisplayItem("Wasser", "NeustadtWasser", Metric.UNIT,
				"/resources/assets/catalog/Wasser.jpg");
		neus_wasser.addOrUpdateIngredient(ing_neus_wasser, 1);
		neus_wasser.addCategory("NeustadtDrinks");

		DisplayItem neus_gratiswasser = new DisplayItem("Gratis Wasser", "NeustadtGratisWasser", Metric.UNIT,
				"/resources/assets/catalog/Wasser.jpg");
		neus_gratiswasser.addOrUpdateIngredient(ing_neus_wasser, 1);
		neus_gratiswasser.setBias(ing_neus_wasser.getPrice().negate());
		neus_gratiswasser.addCategory("NeustadtGratisDrinks");

		DisplayItem svs_fanta = new DisplayItem("Fanta", "SuedvorstadtFanta", Metric.UNIT,
				"/resources/assets/catalog/Fanta.jpg");
		svs_fanta.addOrUpdateIngredient(ing_svs_fanta, 1);
		svs_fanta.addCategory("SuedvorstadtDrinks");

		DisplayItem svs_gratisfanta = new DisplayItem("Gratis Fanta", "SuedvorstadtGratisFanta", Metric.UNIT,
				"/resources/assets/catalog/Fanta.jpg");
		svs_gratisfanta.addOrUpdateIngredient(ing_svs_fanta, 1);
		svs_gratisfanta.setBias(ing_svs_fanta.getPrice().negate());
		svs_gratisfanta.addCategory("SuedvorstadtGratisDrinks");

		DisplayItem as_fanta = new DisplayItem("Fanta", "AltstadtFanta", Metric.UNIT,
				"/resources/assets/catalog/Fanta.jpg");
		as_fanta.addOrUpdateIngredient(ing_as_fanta, 1);
		as_fanta.addCategory("AltstadtDrinks");

		DisplayItem as_gratisfanta = new DisplayItem("Gratis Fanta", "AltstadtGratisFanta", Metric.UNIT,
				"/resources/assets/catalog/Fanta.jpg");
		as_gratisfanta.addOrUpdateIngredient(ing_as_fanta, 1);
		as_gratisfanta.setBias(ing_as_fanta.getPrice().negate());
		as_gratisfanta.addCategory("AltstadtGratisDrinks");

		DisplayItem neus_fanta = new DisplayItem("Fanta", "NeustadtFanta", Metric.UNIT,
				"/resources/assets/catalog/Fanta.jpg");
		neus_fanta.addOrUpdateIngredient(ing_neus_fanta, 1);
		neus_fanta.addCategory("NeustadtDrinks");

		DisplayItem neus_gratisfanta = new DisplayItem("Gratis Fanta", "NeustadtGratisFanta", Metric.UNIT,
				"/resources/assets/catalog/Fanta.jpg");
		neus_gratisfanta.addOrUpdateIngredient(ing_neus_fanta, 1);
		neus_gratisfanta.setBias(ing_neus_fanta.getPrice().negate());
		neus_gratisfanta.addCategory("NeustadtGratisDrinks");

		DisplayItem svs_set = new DisplayItem("Besteck-Set", "SuedvorstadtSet", Metric.UNIT,
				"/resources/assets/catalog/Set.jpg");
		svs_set.addOrUpdateIngredient(ing_svs_set, 1);
		svs_set.addCategory("SuedvorstadtSet");

		DisplayItem as_set = new DisplayItem("Besteck-Set", "AltstadtSet", Metric.UNIT,
				"/resources/assets/catalog/Set.jpg");
		as_set.addOrUpdateIngredient(ing_as_set, 1);
		as_set.addCategory("AltstadtSet");

		DisplayItem neus_set = new DisplayItem("Besteck-Set", "NeustadtSet", Metric.UNIT,
				"/resources/assets/catalog/Set.jpg");
		neus_set.addOrUpdateIngredient(ing_neus_set, 1);
		neus_set.addCategory("NeustadtSet");

		catalog.save(svs_pizzaSalami);
		catalog.save(as_pizzaSalami);
		catalog.save(neus_pizzaSalami);
		catalog.save(svs_pizzaMargherita);
		catalog.save(as_pizzaMargherita);
		catalog.save(neus_pizzaMargherita);
		catalog.save(svs_pizzaSpeziale);
		catalog.save(as_pizzaSpeziale);
		catalog.save(neus_pizzaSpeziale);
		catalog.save(svs_cola);
		catalog.save(svs_gratiscola);
		catalog.save(as_cola);
		catalog.save(as_gratiscola);
		catalog.save(neus_cola);
		catalog.save(neus_gratiscola);
		catalog.save(svs_wasser);
		catalog.save(svs_gratiswasser);
		catalog.save(as_wasser);
		catalog.save(as_gratiswasser);
		catalog.save(neus_wasser);
		catalog.save(neus_gratiswasser);
		catalog.save(svs_fanta);
		catalog.save(svs_gratisfanta);
		catalog.save(as_fanta);
		catalog.save(as_gratisfanta);
		catalog.save(neus_fanta);
		catalog.save(neus_gratisfanta);
		catalog.save(svs_set);
		catalog.save(as_set);
		catalog.save(neus_set);

		// --------------------------------------------------------------------
		// --------------------------------------------------------------------
		// --------------------------------------------------------------------

		System.out.println("Catalog initialized");
	}
}
