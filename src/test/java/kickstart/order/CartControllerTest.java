package kickstart.order;

import kickstart.catalog.CatalogItem;
import kickstart.catalog.ProductCatalog;
import kickstart.customer.Customer;
import kickstart.customer.CustomerManagement;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.order.Cart;
import org.salespointframework.order.CartItem;
import org.salespointframework.order.Order;
import org.salespointframework.order.OrderManagement;
import org.salespointframework.quantity.Quantity;
import org.salespointframework.useraccount.UserAccount;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

import java.util.Iterator;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CartControllerTest {

    @Mock
    private Model model;

    @InjectMocks
    private CartController cartController;

    @Mock
    private Cart cart;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testAddToCart_ValidItem() {
        CatalogItem item = mock(CatalogItem.class);
        when(item.getDisplayName()).thenReturn("Test Item");

        Cart cart = mock(Cart.class);
        when(cart.isEmpty()).thenReturn(false);

        String view = cartController.addToCart(item, cart, null);

        assertEquals("redirect:/catalog", view);
        verify(cart).addOrUpdateItem(eq(item), any());
    }

    @Test
    void testShowCart_EmptyCart() {
        when(cart.isEmpty()).thenReturn(true);

        var redirectAttr = new RedirectAttributesModelMap();
        redirectAttr.addAttribute("cartEmpty", true);
        String view = cartController.showCart(model, cart, redirectAttr);

        assertEquals("redirect:catalog", view);
    }

    @Test
    void testRemoveFromCart_ValidItem() {
        String cartItemId = "testItem";
        CartItem cartItem = mock(CartItem.class);
        when(cart.getItem(cartItemId)).thenReturn(java.util.Optional.of(cartItem));

        String view = cartController.removeFromCart(cartItemId, cart);

        assertEquals("redirect:/cart", view);
        verify(cart).addOrUpdateItem(cartItem.getProduct(), -1);
    }
}