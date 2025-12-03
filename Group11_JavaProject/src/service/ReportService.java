package service;

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

import model.CartItem;
import model.Product;
import model.Sale;

public class ReportService {
    private static final double TAX_RATE = 0.13; // 13%

    public double getTaxRate() {
        return TAX_RATE;
    }

    private String fmt(double value) { // [NEW] rounding helper
        return String.format("%.2f", value);
    } // [NEW]

    // POS session report
    public void generatePosSessionReport(String fileName, List<Sale> sales) {
        double totalSales = 0;
        double totalTax = 0;
        double totalProfit = 0;
        int totalBills = sales.size();
        int totalItems = 0;

        for (Sale s : sales) {
            totalSales += s.getTotalAmount();
            totalTax += s.getTotalTax();
            totalProfit += s.getTotalProfit();
            for (CartItem item : s.getItems()) {
                totalItems += item.getQuantity();
            }
        }

        try (FileWriter writer = new FileWriter(fileName)) {
            writer.write("POS Session Sales Report\n");
            writer.write("Date: " + LocalDate.now() + "\n\n");

            writer.write("Total bills: " + totalBills + "\n");
            writer.write("Total items sold: " + totalItems + "\n");
            writer.write("Total sales amount: " + fmt(totalSales) + "\n");   // [CHANGED]
            writer.write("Total tax collected: " + fmt(totalTax) + "\n");    // [CHANGED]
            writer.write("Total profit: " + fmt(totalProfit) + "\n\n");      // [CHANGED]

            writer.write("Detailed sales:\n");
            for (Sale s : sales) {
                writer.write("------------------------------------------\n");
                writer.write("Sale ID: " + s.getSaleId() + "\n");
                writer.write("Time: " + s.getDateTime() + "\n");
                for (CartItem item : s.getItems()) {
                    Product p = item.getProduct();
                    writer.write("  " + p.getName() + " x " + item.getQuantity() +
                            " = " + fmt(item.getLineSubtotal()) + "\n");     // [CHANGED]
                }
                writer.write("  Total: " + fmt(s.getTotalAmount()) +         // [CHANGED]
                        ", Tax: " + fmt(s.getTotalTax()) +                   // [CHANGED]
                        ", Profit: " + fmt(s.getTotalProfit()) + "\n");      // [CHANGED]
            }

        } catch (IOException e) {
            System.out.println("Error writing report: " + e.getMessage());
        }
    }

    // [NEW] export low-stock report as a text file (can name it .pdf if you like)
    public void exportLowStockReport(String fileName, List<Product> lowStock) { // [NEW]
        try (FileWriter writer = new FileWriter(fileName)) {
            writer.write("LOW STOCK PRODUCT REPORT\n");
            writer.write("Date: " + LocalDate.now() + "\n\n");

            writer.write(String.format("%-6s %-25s %-10s %-15s %-15s %-15s\n",
                    "ID", "Name", "Qty", "Category", "Expiry", "Barcode"));

            for (Product p : lowStock) {
                writer.write(String.format(
                        "%-6d %-25s %-10d %-15s %-15s %-15s\n",
                        p.getProductId(),
                        p.getName(),
                        p.getQuantity(),
                        p.getCategory() != null ? p.getCategory().getName() : "-",
                        p.getExpiryDate() != null ? p.getExpiryDate().toString() : "-",
                        p.getBarcode() != null ? p.getBarcode() : "-"
                ));
            }
        } catch (IOException e) {
            System.out.println("Error generating low stock report: " + e.getMessage());
        }
    }

    // [NEW] receipt generator (plain text)
    public void generateReceipt(Sale sale) { // [NEW]
        String fileName = "receipt_" + sale.getSaleId() + ".txt";
        try (FileWriter writer = new FileWriter(fileName)) {
            writer.write("STORE RECEIPT\n");
            writer.write("Sale ID: " + sale.getSaleId() + "\n");
            writer.write("Date/Time: " + sale.getDateTime() + "\n\n");

            writer.write(String.format("%-20s %-5s %-8s %-8s\n",
                    "Item", "Qty", "Price", "Total"));

            for (CartItem ci : sale.getItems()) {
                Product p = ci.getProduct();
                writer.write(String.format(
                        "%-20s %-5d %-8s %-8s\n",
                        p.getName(),
                        ci.getQuantity(),
                        fmt(p.getSellingPrice()),
                        fmt(ci.getLineSubtotal())
                ));
            }

            writer.write("\n");
            writer.write("Subtotal: " + fmt(sale.getTotalAmount() - sale.getTotalTax()) + "\n");
            writer.write("Tax:      " + fmt(sale.getTotalTax()) + "\n");
            writer.write("Total:    " + fmt(sale.getTotalAmount()) + "\n");

        } catch (IOException e) {
            System.out.println("Error generating receipt: " + e.getMessage());
        }
    }
}
