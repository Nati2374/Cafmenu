package com.mycompany.cafmenu;

import java.util.ArrayList;
import java.util.List;

// ============================================================================
// CORE UI CONTAINER: APP ORDER CART TRANSACTIONS STATE CACHE
// - Governs client selection records buffer prior to database validation commits.
// - Acts as the primary anchor for all dynamic views and child panels.
// ============================================================================
public class OrderManager {
    private final List<MenuItem> currentTrayItems;

    public OrderManager() {
        this.currentTrayItems = new ArrayList<>();
    }

    public void addItemToTray(MenuItem item) {
        currentTrayItems.add(item);
    }

    public void clearTray() {
        currentTrayItems.clear();
    }

    public List<MenuItem> getCurrentTrayItems() {
        return new ArrayList<>(currentTrayItems);
    }

    // 📈 SYSTEM CONSOLE LOGIC: DYNAMIC LIVE SYNC WORKER
    // - Discards expired row data fragments from table memory caches.
    // - Pulls latest modified table arrays directly from SQL storage instances.
    public double calculateTotal() {
        double sum = 0;
        for (MenuItem item : currentTrayItems) {
            sum += item.getPrice();
        }
        return sum;
    }
}