package com.srini.shopping_cart_mcp.repository;

import com.srini.shopping_cart_mcp.entity.CartItem;
import org.springframework.data.repository.Repository;

import java.util.Collection;


@org.springframework.stereotype.Repository
public interface CartItemRepo extends Repository<CartItem, Long> {
    CartItem findByProductId(String productId);
    void deleteByProductId(String productId);


    void save(CartItem cartItem);

    Collection<CartItem> findAll();
}
