package com.srini.shopping_cart_mcp.tools;

import com.srini.shopping_cart_mcp.entity.CartItem;
import com.srini.shopping_cart_mcp.repository.CartItemRepo;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class ShoppingCartMcpService {

    private final CartItemRepo cartItemRepo;

    public ShoppingCartMcpService(CartItemRepo cartItemRepo) {
        this.cartItemRepo = cartItemRepo;
    }

    private static final Map<String, Double> PRODUCTS = Map.of(
            "Iphone", 79999.0,
            "MacBook Air", 129999.0,
            "Boat Airpods", 1999.0
    );

    @Tool(name = "addToCart",
            description = "Add a product to the shopping cart. If it already exists, increase its quantity.")
    public String addToCart(@ToolParam String productName, @ToolParam int quantity) {
        if (productName == null || !PRODUCTS.containsKey(productName)) {
            throw new IllegalArgumentException("Product not found: " + productName);
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero.");
        }

        CartItem cartItem = cartItemRepo.findByProductId(productName);

        if (cartItem == null) {
            cartItem = new CartItem();
            cartItem.setProductId(productName);
            cartItem.setQuantity(quantity);
            cartItem.setProductName(productName);
            cartItem.setPrice(PRODUCTS.get(productName));
        } else {
            cartItem.setQuantity(cartItem.getQuantity() + quantity);
        }

        cartItemRepo.save(cartItem);
        return "Added " + quantity + " x " + productName + " to cart. Total price: "
                + cartItem.getTotalPrice();
    }

    @Tool(name = "removeCart",
            description = "Remove a product from the shopping cart.")
    public String removeCart(@ToolParam String productName) {
        cartItemRepo.deleteByProductId(productName);
        return productName + " removed from the cart.";
    }

    @Tool(name = "getCarts",
            description = "Retrieve the current shopping cart items")
    public List<CartItem> getCart() {
        return new ArrayList<>(cartItemRepo.findAll());
    }

    @Tool(name = "getCartTotal",
            description = "Calculate the total price of items in the shopping cart.")
    public double getCartTotal() {
        return cartItemRepo.findAll().stream()
                .mapToDouble(CartItem::getTotalPrice)
                .sum();
    }
}
