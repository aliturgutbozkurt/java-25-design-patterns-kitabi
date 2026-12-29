package com.jdp.structural.facade;

import java.util.HashMap;
import java.util.Map;

public class InventoryService {

    private final Map<String, Integer> stock = new HashMap<>();

    public InventoryService(Map<String, Integer> initialStock) {
        stock.putAll(initialStock);
    }

    public boolean reserveStock(String productId, int quantity) {
        int available = stock.getOrDefault(productId, 0);
        if (quantity <= 0 || available < quantity) {
            return false;
        }
        stock.put(productId, available - quantity);
        return true;
    }

    public int availableStock(String productId) {
        return stock.getOrDefault(productId, 0);
    }
}
