package model;

import java.time.LocalDateTime;
import java.util.List;

public class Sale {

    private int saleId;
    private List<CartItem> items;
    private double totalAmount;
    private double totalTax;
    private double totalProfit;
    private LocalDateTime dateTime;

    // Correct parameter order:
    public Sale(int saleId,
                List<CartItem> items,
                double totalAmount,
                double totalTax,
                double totalProfit,
                LocalDateTime dateTime) {

        this.saleId = saleId;
        this.items = items;
        this.totalAmount = totalAmount;
        this.totalTax = totalTax;
        this.totalProfit = totalProfit;
        this.dateTime = dateTime;
    }

    public int getSaleId() {
        return saleId;
    }

    public List<CartItem> getItems() {
        return items;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public double getTotalTax() {
        return totalTax;
    }

    public double getTotalProfit() {
        return totalProfit;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }
}
