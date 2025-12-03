package service;

import model.CartItem;
import model.Sale;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class SalesService {

    private List<Sale> sales = new ArrayList<>();
    private int nextSaleId = 1;

    public Sale recordSale(List<CartItem> items, double totalAmount, double totalTax, double totalProfit) {

        Sale s = new Sale(
                nextSaleId++,
                items,
                totalAmount,
                totalTax,
                totalProfit,
                LocalDateTime.now()
        );

        sales.add(s);
        return s;
    }

    // REQUIRED FOR REFUNDS
    public Sale getSaleById(int id) {
        for (Sale s : sales) {
            if (s.getSaleId() == id) return s;
        }
        return null;
    }

    public List<Sale> getSalesByDate(LocalDate date) {
        List<Sale> result = new ArrayList<>();
        for (Sale s : sales) {
            if (s.getDateTime().toLocalDate().equals(date)) {
                result.add(s);
            }
        }
        return result;
    }
}
