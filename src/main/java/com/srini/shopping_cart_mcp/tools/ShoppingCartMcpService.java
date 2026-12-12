package com.srini.shopping_cart_mcp.tools;

import com.srini.shopping_cart_mcp.entity.CartItem;
import com.srini.shopping_cart_mcp.repository.CartItemRepo;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class ShoppingCartMcpService {

    private CartItemRepo cartItemRepo;

    public ShoppingCartMcpService(CartItemRepo cartItemRepo) {
        this.cartItemRepo = cartItemRepo;
    }

        // Inventory or catalog service
    private  static final Map<String, Double> PRODUCTS = Map.of(
            "Iphone", 79999.0,
            "MacBook Air", 129999.0,
            "Boat Airpods", 1999.0
    );

    @Tool(name = "addToCart",
            description = "Add a product to the Shopping  cart. If the product already exist, it updates the quantity ")
    public String addToCart(@ToolParam String productName, @ToolParam int quantity){
        if(PRODUCTS.containsKey(productName)){
            return "Product not found";
        }
        Double price = PRODUCTS.get(productName);

        CartItem cartItem = cartItemRepo.findByProductId(productName);

        if(cartItem == null){
            cartItem = new CartItem();
            cartItem.setProductId(productName);
            cartItem.setQuantity(quantity);
            cartItem.setProductName(productName);
        }
        else {
            cartItem.setQuantity(cartItem.getQuantity()+quantity);
        }
        cartItem.setPrice(cartItem.getQuantity()*price);

        cartItemRepo.save(cartItem);
        return  quantity+" "+" added to cart. total price"+ (cartItem.getPrice());

    }
    @Tool(name = "removeCart",
            description = "Remove a product from the shopping Cart")
    public String removeCart(@ToolParam String productName){
        cartItemRepo.deleteByProductId(productName);
        return productName+" removed from the cart.";
    }



    @Tool(name = "getCarts",
            description = "Retrieve the current shopping cart items")
    public List<CartItem> getCart() {
        return (List<CartItem>) cartItemRepo.findAll();

    }
    @Tool(name = "getCartTotal",
            description = "Calculate the total price of items in the shopping cart.")
    public double getCartTotal(){
        return cartItemRepo.findAll().stream()
                .mapToDouble(CartItem::getPrice)
                .sum();
    }

}
