package com.srini.shopping_cart_mcp;

import com.srini.shopping_cart_mcp.tools.ShoppingCartMcpService;
import org.springframework.ai.support.ToolCallbacks;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.List;

@SpringBootApplication
public class ShoppingCartMcpApplication {

	public static void main(String[] args) {
		SpringApplication.run(ShoppingCartMcpApplication.class, args);
	}

	public List<ToolCallback> shoppingCartTollCallback(ShoppingCartMcpService cartMcpService){
		return List.of(ToolCallbacks.from(cartMcpService));
	}
}
