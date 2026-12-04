package com.rjshop.warehouse;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

/** ORDERS_DB: products, inventory, orders to dispatch. */
@Repository
public class StockRepository {

    private final JdbcTemplate jdbc;

    public StockRepository(@Qualifier("ordersJdbc") JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public Map<String, Object> counts() {
        return jdbc.queryForMap("SELECT (SELECT COUNT(*) FROM dbo.Products WHERE IsActive = 1) AS products, "
                + "(SELECT COUNT(*) FROM dbo.vw_LowStock) AS lowStock, "
                + "(SELECT COUNT(*) FROM dbo.Orders WHERE Status = 'PAID') AS toShip");
    }

    public List<Map<String, Object>> products() {
        return jdbc.queryForList("SELECT p.ProductId, p.Sku, p.ProductName, c.CategoryName, i.QtyOnHand, i.ReorderLevel, i.LastUpdated "
                + "FROM dbo.Products p JOIN dbo.Inventory i ON i.ProductId = p.ProductId JOIN dbo.Categories c ON c.CategoryId = p.CategoryId "
                + "ORDER BY p.Sku");
    }

    public void restock(int productId, int qty) {
        jdbc.update("EXEC dbo.usp_RestockProduct ?, ?", productId, qty);
    }

    public void setReorderLevel(int productId, int level) {
        jdbc.update("UPDATE dbo.Inventory SET ReorderLevel = ?, LastUpdated = GETDATE() WHERE ProductId = ?", level, productId);
    }

    public List<Map<String, Object>> reorderReport() {
        return jdbc.queryForList("EXEC dbo.usp_ReorderReport");
    }

    public List<Map<String, Object>> ordersToShip() {
        return jdbc.queryForList("SELECT OrderId, OrderNo, CustomerCode, OrderDate, ItemCount, TotalAmount FROM dbo.vw_OrderSummary "
                + "WHERE Status = 'PAID' ORDER BY OrderDate");
    }

    public void ship(int orderId) {
        jdbc.update("EXEC dbo.usp_UpdateOrderStatus ?, 'SHIPPED'", orderId);
    }

    public List<Map<String, Object>> staging() {
        return jdbc.queryForList("SELECT Sku, ProductName, Qty, LoadedAt FROM dbo.ImportStaging ORDER BY LoadedAt");
    }

    /** Moves staged quantities into stock for SKUs that exist, then clears the staging table. */
    public int postStaging() {
        int n = jdbc.update("UPDATE i SET QtyOnHand = i.QtyOnHand + s.Qty, LastUpdated = GETDATE() "
                + "FROM dbo.Inventory i JOIN dbo.Products p ON p.ProductId = i.ProductId JOIN dbo.ImportStaging s ON s.Sku = p.Sku");
        jdbc.update("DELETE FROM dbo.ImportStaging WHERE Sku IN (SELECT Sku FROM dbo.Products)");
        return n;
    }
}
