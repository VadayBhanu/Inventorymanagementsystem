import model.*;
import service.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class App {
    private static final Scanner scanner = new Scanner(System.in);

    private static AuthService authService = new AuthService();
    private static InventoryService inventoryService = new InventoryService();
    private static SalesService salesService = new SalesService();
    private static ReportService reportService = new ReportService();

    public static void main(String[] args) {
        while (true) {
            System.out.println("==== Inventory & POS System ====");
            System.out.print("Enter 4-digit User ID: ");
            int userId = readInt();
            System.out.print("Enter 8-char Password: ");
            String password = scanner.nextLine();

            User user = authService.login(userId, password);
            if (user == null) {
                System.out.println("Invalid credentials or format. Try again.\n");
                continue;
            }

            if (user.getRole() == Role.ADMIN) {
                adminMenu();
            } else if (user.getRole() == Role.POS) {
                posMenu();
            }
        }
    }

    // ---------------------- ADMIN MENU ------------------------
    private static void adminMenu() {
        while (true) {
            System.out.println("\n==== ADMIN PANEL ====");
            System.out.println("1. View Inventory Summary");
            System.out.println("2. Manage Categories");
            System.out.println("3. Manage Products");
            System.out.println("4. View Low Stock Alerts");
            System.out.println("5. View Expiry Alerts");
            System.out.println("6. View Today's Sales Report (console)");
            System.out.println("0. Logout");
            System.out.print("Choice: ");

            int choice = readInt();
            switch (choice) {
                case 1 -> viewInventorySummary();
                case 2 -> manageCategories();
                case 3 -> manageProducts();
                case 4 -> viewLowStock();
                case 5 -> viewExpiryAlerts();
                case 6 -> viewTodaySalesConsole();
                case 0 -> {
                    System.out.println("Logging out from Admin...");
                    return;
                }
                default -> System.out.println("Invalid choice");
            }
        }
    }

    private static void viewInventorySummary() {
        System.out.println("\n--- Inventory Summary ---");
        System.out.println("Total categories: " + inventoryService.getAllCategories().size());
        System.out.println("Total products: " + inventoryService.getAllProducts().size());
        System.out.println("Low stock items (<5): " + inventoryService.getLowStockProducts().size());
        System.out.println("Expiring in 15 days: " + inventoryService.getExpiringSoonProducts().size());
    }

    private static void manageCategories() {
        while (true) {
            System.out.println("\n--- Category Management ---");
            System.out.println("1. View all categories");
            System.out.println("2. Add category");
            System.out.println("3. Edit category name");
            System.out.println("4. Delete category");
            System.out.println("0. Back");
            System.out.print("Choice: ");
            int choice = readInt();

            switch (choice) {
                case 1 -> {
                    System.out.println("Categories:");
                    for (Category c : inventoryService.getAllCategories()) {
                        System.out.println(c);
                    }
                }
                case 2 -> {
                    System.out.print("Enter category name: ");
                    String name = scanner.nextLine();
                    Category c = inventoryService.addCategory(name);
                    System.out.println("Added: " + c);
                }
                case 3 -> {
                    System.out.print("Enter category ID to edit: ");
                    int id = readInt();
                    Category c = inventoryService.findCategoryById(id);
                    if (c == null) {
                        System.out.println("Category not found");
                    } else {
                        System.out.print("New name: ");
                        String newName = scanner.nextLine();
                        c.setName(newName);
                        System.out.println("Updated: " + c);
                    }
                }
                case 4 -> {
                    System.out.print("Enter category ID to delete: ");
                    int id = readInt();
                    boolean removed = inventoryService.deleteCategory(id);
                    System.out.println(removed ? "Deleted" : "Not found");
                }
                case 0 -> { return; }
                default -> System.out.println("Invalid choice");
            }
        }
    }

    private static void manageProducts() {
        while (true) {
            System.out.println("\n--- Product Management ---");
            System.out.println("1. View all products");
            System.out.println("2. Add product");
            System.out.println("3. Edit product");
            System.out.println("4. Delete product");
            System.out.println("0. Back");
            System.out.print("Choice: ");
            int choice = readInt();

            switch (choice) {
                case 1 -> {
                    for (Product p : inventoryService.getAllProducts()) {
                        System.out.println(p);
                    }
                }
                case 2 -> addProductFlow();
                case 3 -> editProductFlow();
                case 4 -> {
                    System.out.print("Product ID to delete: ");
                    int id = readInt();
                    boolean removed = inventoryService.deleteProduct(id);
                    System.out.println(removed ? "Deleted" : "Not found");
                }
                case 0 -> { return; }
                default -> System.out.println("Invalid choice");
            }
        }
    }

    private static void addProductFlow() {
        System.out.print("Enter product ID (int): ");
        int id = readInt();
        System.out.print("Enter name: ");
        String name = scanner.nextLine();

        System.out.println("Choose category ID: ");
        for (Category c : inventoryService.getAllCategories()) {
            System.out.println(c);
        }
        int catId = readInt();
        Category category = inventoryService.findCategoryById(catId);

        System.out.print("Quantity: ");
        int qty = readInt();
        System.out.print("Expiry date (YYYY-MM-DD) or empty for none: ");
        String dateStr = scanner.nextLine();
        LocalDate expiry = null;
        if (!dateStr.isBlank()) {
            expiry = LocalDate.parse(dateStr);
        }

        System.out.print("Cost price: ");
        double cp = readDouble();
        System.out.print("Selling price: ");
        double sp = readDouble();

        System.out.print("18+ restricted? (y/n): ");
        boolean restricted = scanner.nextLine().equalsIgnoreCase("y");

        System.out.print("Taxable? (y/n): ");
        boolean taxable = scanner.nextLine().equalsIgnoreCase("y");

        System.out.print("Barcode (optional, enter to skip): ");
        String barcode = scanner.nextLine();
        if (barcode.isBlank()) barcode = null;

        Product p = inventoryService.addProduct(id, name, category, qty, expiry,
                cp, sp, restricted, taxable, barcode);
        System.out.println("Added product: " + p);
    }

    private static void editProductFlow() {
        System.out.print("Enter product ID to edit: ");
        int id = readInt();
        Product p = inventoryService.findByProductId(id);
        if (p == null) {
            System.out.println("Product not found");
            return;
        }

        System.out.println("Editing: " + p);
        System.out.print("New name (enter to keep): ");
        String name = scanner.nextLine();
        if (!name.isBlank()) p.setName(name);

        System.out.print("New selling price (-1 to keep): ");
        double sp = readDouble();
        if (sp >= 0) p.setSellingPrice(sp);

        System.out.print("New cost price (-1 to keep): ");
        double cp = readDouble();
        if (cp >= 0) p.setCostPrice(cp);

        System.out.print("Change quantity? Enter -999 to skip: ");
        int qty = readInt();
        if (qty != -999) p.setQuantity(qty);

        System.out.print("New expiry (YYYY-MM-DD, blank to keep): ");
        String d = scanner.nextLine();
        if (!d.isBlank()) {
            p.setExpiryDate(LocalDate.parse(d));
        }

        System.out.print("18+ restricted? (y/n, blank to keep): ");
        String r = scanner.nextLine();
        if (r.equalsIgnoreCase("y")) p.setRestricted18Plus(true);
        else if (r.equalsIgnoreCase("n")) p.setRestricted18Plus(false);

        System.out.print("Taxable? (y/n, blank to keep): ");
        String t = scanner.nextLine();
        if (t.equalsIgnoreCase("y")) p.setTaxable(true);
        else if (t.equalsIgnoreCase("n")) p.setTaxable(false);

        System.out.print("Barcode (blank to keep): ");
        String b = scanner.nextLine();
        if (!b.isBlank()) p.setBarcode(b);

        System.out.println("Updated product: " + p);
    }

    private static void viewLowStock() {
        System.out.println("\n--- Low Stock Items (<5) ---");
        for (Product p : inventoryService.getLowStockProducts()) {
            System.out.println(p);
        }
    }

    private static void viewExpiryAlerts() {
        System.out.println("\n--- Expiring in next 15 days ---");
        for (Product p : inventoryService.getExpiringSoonProducts()) {
            System.out.println(p);
        }
    }

    private static void viewTodaySalesConsole() {
        var todaySales = salesService.getSalesByDate(LocalDate.now());
        double total = 0, tax = 0, profit = 0;
        for (Sale s : todaySales) {
            total += s.getTotalAmount();
            tax += s.getTotalTax();
            profit += s.getTotalProfit();
        }
        System.out.println("\n--- Today's Sales ---");
        System.out.println("Total sales: " + total);
        System.out.println("Total tax: " + tax);
        System.out.println("Total profit: " + profit);
        System.out.println("Number of bills: " + todaySales.size());
    }

    // ---------------------- POS MENU ------------------------
    private static void posMenu() {
        List<Sale> sessionSales = new ArrayList<>();

        while (true) {
            System.out.println("\n==== POS PANEL ====");
            System.out.println("1. New sale");
            System.out.println("0. Logout");
            System.out.print("Choice: ");
            int choice = readInt();

            switch (choice) {
                case 1 -> {
                    Sale sale = newSaleFlow();
                    if (sale != null) {
                        sessionSales.add(sale);
                    }
                }
                case 0 -> {
                    if (!sessionSales.isEmpty()) {
                        String fileName = "pos_session_report_" + System.currentTimeMillis() + ".txt";
                        reportService.generatePosSessionReport(fileName, sessionSales);
                        System.out.println("Session report generated: " + fileName);
                    }
                    System.out.println("Logging out from POS...");
                    return;
                }
                default -> System.out.println("Invalid choice");
            }
        }
    }

    private static Sale newSaleFlow() {
        List<CartItem> cart = new ArrayList<>();
        boolean has18PlusItem = false;

        while (true) {
            System.out.println("\n--- New Sale ---");
            System.out.println("1. Add item by Product ID");
            System.out.println("2. Add item by Barcode");
            System.out.println("3. View cart");
            System.out.println("4. Remove item from cart");
            System.out.println("5. Checkout");
            System.out.println("0. Cancel sale");
            System.out.print("Choice: ");
            int choice = readInt();

            switch (choice) {
                case 1 -> {
                    System.out.print("Enter product ID: ");
                    int pid = readInt();
                    Product p = inventoryService.findByProductId(pid);
                    if (p == null) {
                        System.out.println("Product not found");
                    } else {
                        System.out.print("Quantity: ");
                        int qty = readInt();
                        if (qty <= 0) {
                            System.out.println("Invalid quantity");
                        } else if (qty > p.getQuantity()) {
                            System.out.println("Not enough stock");
                        } else {
                            addToCart(cart, p, qty);
                            if (p.isRestricted18Plus()) has18PlusItem = true;
                            System.out.println("Item added to cart.");
                        }
                    }
                }
                case 2 -> {
                    System.out.print("Enter barcode: ");
                    String code = scanner.nextLine();
                    Product p = inventoryService.findByBarcode(code);
                    if (p == null) {
                        System.out.println("Product not found");
                    } else {
                        System.out.print("Quantity: ");
                        int qty = readInt();
                        if (qty <= 0) {
                            System.out.println("Invalid quantity");
                        } else if (qty > p.getQuantity()) {
                            System.out.println("Not enough stock");
                        } else {
                            addToCart(cart, p, qty);
                            if (p.isRestricted18Plus()) has18PlusItem = true;
                            System.out.println("Item added to cart.");
                        }
                    }
                }
                case 3 -> showCart(cart);
                case 4 -> {
                    showCart(cart);
                    System.out.print("Enter product ID to remove: ");
                    int pid = readInt();
                    cart.removeIf(ci -> ci.getProduct().getProductId() == pid);
                    System.out.println("If item existed, it has been removed.");
                }
                case 5 -> {
                    if (cart.isEmpty()) {
                        System.out.println("Cart is empty");
                        break;
                    }
                    if (has18PlusItem) {
                        System.out.print("Customer 18+? (y/n): ");
                        String ans = scanner.nextLine();
                        if (!ans.equalsIgnoreCase("y")) {
                            System.out.println("Sale cancelled due to age restriction.");
                            return null;
                        }
                    }
                    // calculate totals
                    double subtotal = 0;
                    double totalTax = 0;
                    double totalProfit = 0;
                    for (CartItem item : cart) {
                        subtotal += item.getLineSubtotal();
                        totalTax += item.getLineTax(reportService.getTaxRate());
                        totalProfit += item.getLineProfit();
                    }
                    double totalAmount = subtotal + totalTax;

                    showCart(cart);
                    System.out.println("Subtotal: " + subtotal);
                    System.out.println("Tax: " + totalTax);
                    System.out.println("Total: " + totalAmount);

                    System.out.print("Enter payment method (Cash/Card/etc): ");
                    String pay = scanner.nextLine(); // unused but recorded as flow
                    System.out.println("Payment received via: " + pay);

                    // update inventory
                    for (CartItem item : cart) {
                        inventoryService.updateStock(item.getProduct(), -item.getQuantity());
                    }

                    // record sale
                    Sale sale = salesService.recordSale(cart, totalAmount, totalTax, totalProfit);
                    System.out.println("Sale completed with ID: " + sale.getSaleId());
                    return sale;
                }
                case 0 -> {
                    System.out.println("Sale cancelled.");
                    return null;
                }
                default -> System.out.println("Invalid choice");
            }
        }
    }

    private static void addToCart(List<CartItem> cart, Product p, int qty) {
        for (CartItem ci : cart) {
            if (ci.getProduct().getProductId() == p.getProductId()) {
                ci.setQuantity(ci.getQuantity() + qty);
                return;
            }
        }
        cart.add(new CartItem(p, qty));
    }

    private static void showCart(List<CartItem> cart) {
        System.out.println("\n--- Cart Items ---");
        if (cart.isEmpty()) {
            System.out.println("Cart is empty.");
            return;
        }
        for (CartItem ci : cart) {
            System.out.println(ci.getProduct().getProductId() + " - " + ci);
        }
    }

    // ---------------------- INPUT HELPERS ------------------------
    private static int readInt() {
        while (true) {
            try {
                String s = scanner.nextLine();
                return Integer.parseInt(s.trim());
            } catch (NumberFormatException e) {
                System.out.print("Enter a valid integer: ");
            }
        }
    }

    private static double readDouble() {
        while (true) {
            try {
                String s = scanner.nextLine();
                return Double.parseDouble(s.trim());
            } catch (NumberFormatException e) {
                System.out.print("Enter a valid number: ");
            }
        }
    }
}
