package com.rjshop.warehouse;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class WarehouseController {

    private final StockRepository stock;
    private final AuditRepository audit;

    public WarehouseController(StockRepository stock, AuditRepository audit) {
        this.stock = stock;
        this.audit = audit;
    }

    @GetMapping("/")
    public String dashboard(Model model) {
        model.addAttribute("counts", stock.counts());
        return "dashboard";
    }

    @GetMapping("/stock")
    public String stockPage(Model model) {
        model.addAttribute("rows", stock.products());
        return "stock";
    }

    @PostMapping("/stock/restock")
    public String restock(@RequestParam int productId, @RequestParam int qty) {
        stock.restock(productId, qty);
        audit.log("STOCK_ADDED", "Product", String.valueOf(productId), "{\"qty\":" + qty + "}");
        return "redirect:/stock";
    }

    @PostMapping("/stock/level")
    public String level(@RequestParam int productId, @RequestParam int level) {
        stock.setReorderLevel(productId, level);
        return "redirect:/stock";
    }

    @GetMapping("/reorder")
    public String reorder(Model model) {
        model.addAttribute("rows", stock.reorderReport());
        return "reorder";
    }

    @GetMapping("/dispatch")
    public String dispatch(Model model) {
        model.addAttribute("rows", stock.ordersToShip());
        return "dispatch";
    }

    @PostMapping("/dispatch/ship")
    public String ship(@RequestParam int orderId) {
        stock.ship(orderId);
        audit.log("ORDER_SHIPPED", "Order", String.valueOf(orderId), null);
        return "redirect:/dispatch";
    }

    @GetMapping("/receiving")
    public String receiving(Model model) {
        model.addAttribute("rows", stock.staging());
        return "receiving";
    }

    @PostMapping("/receiving/post")
    public String post() {
        int n = stock.postStaging();
        audit.log("STAGING_POSTED", "Inventory", null, "{\"rows\":" + n + "}");
        return "redirect:/receiving";
    }

    @GetMapping("/audit")
    public String auditPage(Model model) {
        model.addAttribute("rows", audit.recent());
        return "audit";
    }
}
