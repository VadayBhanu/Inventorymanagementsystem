package service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors; // [NEW]

import model.Category;
import model.Product;

public class InventoryService {
    private List<Category> categories = new ArrayList<>();
    private List<Product> products = new ArrayList<>();

    private int nextCategoryId = 1;

    public InventoryService() {
        // Optional: seed some categories/products for testing
        Category food = addCategory("Food");
        Category drinks = addCategory("Drinks");
        Category cig = addCategory("Cigarettes");
        Category ecig = addCategory("ECigarettes");
        Category smokeless = addCategory("Smokeless Tobacco");
        Category beer = addCategory("Beer");
        Category wine = addCategory("Wine");
        Category bakery = addCategory("Cakes & Muffins");
        Category dairy = addCategory("Dairy");
        Category juice = addCategory("Juice Drinks");
        Category coffee = addCategory("Coffee / Cappuccino");
        Category energy = addCategory("Energy Drinks");
        Category soda = addCategory("Soda");
        Category water = addCategory("Water");
        Category candy = addCategory("Candy & Gum");
        Category chips = addCategory("Chips");
        Category snacks = addCategory("Snacks");
        Category icecream = addCategory("Ice Cream");
        Category icebags = addCategory("Ice Bags");
        Category hb = addCategory("Health & Beauty");
        Category auto = addCategory("Auto Supplies");
        Category household = addCategory("Household");
        Category novelty = addCategory("Novelties");
        Category generaltax = addCategory("General Tax");
        Category nontax = addCategory("Non Taxable");
        Category lottery = addCategory("Lottery");

        addProduct(101, "Chips", food, 10,
                LocalDate.now().plusDays(20),
                0.5, 1.0, false, true, "1234567890");
        addProduct(102, "Beer", drinks, 8,
                LocalDate.now().plusDays(10),
                1.0, 2.5, true, true, "9990001112");

        addProduct(103, "Marlboro Red Pack", cig, 40, LocalDate.now().plusDays(365), 8.0, 12.0, true, true, "9000000103");
        addProduct(104, "Camel Crush", cig, 25, LocalDate.now().plusDays(365), 7.5, 11.0, true, true, "9000000104");

        addProduct(105, "Vape Pod Mint", ecig, 20, LocalDate.now().plusDays(300), 6.0, 10.0, true, true, "9000000105");
        addProduct(106, "Vape Pod Berry", ecig, 18, LocalDate.now().plusDays(300), 6.0, 10.0, true, true, "9000000106");

        addProduct(107, "Grizzly Wintergreen", smokeless, 15, LocalDate.now().plusDays(400), 4.0, 7.0, true, true, "9000000107");

        addProduct(108, "Bud Light 16oz", beer, 30, LocalDate.now().plusDays(60), 1.2, 2.5, true, true, "9000000108");
        addProduct(109, "Corona Extra Bottle", beer, 24, LocalDate.now().plusDays(60), 1.5, 3.0, true, true, "9000000109");
        addProduct(110, "Barefoot Moscato 750ml", wine, 12, LocalDate.now().plusDays(200), 4.0, 6.5, true, true, "9000000110");
        addProduct(111, "Blueberry Muffin", bakery, 14, LocalDate.now().plusDays(5), 0.7, 1.5, false, true, "9000000111");

        addProduct(112, "Whole Milk 1L", dairy, 18, LocalDate.now().plusDays(7), 1.0, 1.8, false, true, "9000000112");
        addProduct(113, "Butter 100g", dairy, 20, LocalDate.now().plusDays(20), 1.2, 2.0, false, true, "9000000113");
        addProduct(114, "Orange Juice 500ml", juice, 15, LocalDate.now().plusDays(10), 0.8, 1.5, false, true, "9000000114");
        addProduct(115, "Cappuccino Cup", coffee, 10, LocalDate.now().plusDays(3), 0.4, 1.25, false, true, "9000000115");
        addProduct(116, "Red Bull 250ml", energy, 25, LocalDate.now().plusDays(90), 1.2, 2.5, false, true, "9000000116");
        addProduct(117, "Monster Green", energy, 20, LocalDate.now().plusDays(90), 1.5, 3.0, false, true, "9000000117");
        addProduct(118, "Coca-Cola 500ml", soda, 30, LocalDate.now().plusDays(180), 0.6, 1.25, false, true, "9000000118");
        addProduct(119, "Pepsi 500ml", soda, 24, LocalDate.now().plusDays(180), 0.6, 1.25, false, true, "9000000119");
        addProduct(120, "Spring Water 500ml", water, 40, LocalDate.now().plusDays(365), 0.20, 0.80, false, false, "9000000120");
        addProduct(121, "Orbit Mint Gum", candy, 50, LocalDate.now().plusDays(365), 0.3, 1.0, false, true, "9000000121");
        addProduct(122, "Snickers Bar", candy, 30, LocalDate.now().plusDays(45), 0.5, 1.2, false, true, "9000000122");
        addProduct(123, "Lays Classic", chips, 20, LocalDate.now().plusDays(60), 1.0, 1.8, false, true, "9000000123");
        addProduct(124, "Doritos Nacho", chips, 18, LocalDate.now().plusDays(60), 1.0, 1.8, false, true, "9000000124");
        addProduct(125, "Trail Mix 100g", snacks, 15, LocalDate.now().plusDays(120), 1.0, 1.75, false, true, "9000000125");
        addProduct(126, "Vanilla Ice Cream Cup", icecream, 12, LocalDate.now().plusDays(100), 1.2, 2.0, false, true, "9000000126");
        addProduct(127, "Ice Bag 5kg", icebags, 10, LocalDate.now().plusDays(365), 0.80, 2.5, false, false, "9000000127");
        addProduct(128, "Hand Sanitizer 250ml", hb, 12, LocalDate.now().plusDays(300), 1.0, 2.0, false, true, "9000000128");
        addProduct(129, "Car Freshener", auto, 10, LocalDate.now().plusDays(180), 1.0, 2.0, false, true, "9000000129");
        addProduct(130, "Dish Soap Bottle", household, 15, LocalDate.now().plusDays(300), 1.2, 2.2, false, true, "9000000130");
        addProduct(131, "Keychain", novelty, 25, LocalDate.now().plusDays(400), 0.5, 1.5, false, true, "9000000131");
        addProduct(132, "Gift Bag Medium", generaltax, 20, LocalDate.now().plusDays(400), 0.4, 1.0, false, true, "9000000132");
        addProduct(133, "Essential Medicine Strip", nontax, 10, LocalDate.now().plusDays(300), 1.5, 2.0, false, false, "9000000133");
        addProduct(134, "Lottery Ticket", lottery, 100, LocalDate.now().plusDays(1), 0.0, 2.0, true, false, "9000000134");
    }

    // Category methods
    public Category addCategory(String name) {
        Category c = new Category(nextCategoryId++, name);
        categories.add(c);
        return c;
    }

    public List<Category> getAllCategories() {
        return categories;
    }

    public boolean deleteCategory(int categoryId) {
        return categories.removeIf(c -> c.getId() == categoryId);
    }

    public Category findCategoryById(int id) {
        for (Category c : categories) {
            if (c.getId() == id) return c;
        }
        return null;
    }

    // Product methods
    public Product addProduct(int productId, String name, Category category,
                              int quantity, LocalDate expiryDate,
                              double costPrice, double sellingPrice,
                              boolean restricted18Plus, boolean taxable,
                              String barcode) {
        Product p = new Product(productId, name, category, quantity, expiryDate,
                costPrice, sellingPrice, restricted18Plus, taxable, barcode);
        products.add(p);
        return p;
    }

    public List<Product> getAllProducts() {
        return products;
    }

    public Product findByProductId(int productId) {
        for (Product p : products) {
            if (p.getProductId() == productId) return p;
        }
        return null;
    }

    public Product findByBarcode(String barcode) {
        if (barcode == null) return null;
        for (Product p : products) {
            if (barcode.equals(p.getBarcode())) return p;
        }
        return null;
    }

    public boolean deleteProduct(int productId) {
        return products.removeIf(p -> p.getProductId() == productId);
    }

    public List<Product> getLowStockProducts() {
        return products.stream()
                .filter(Product::isLowStock)
                .collect(Collectors.toList());
    }

    public List<Product> getExpiringSoonProducts() {
        return products.stream()
                .filter(Product::isExpiringSoon)
                .collect(Collectors.toList());
    }

    public void updateStock(Product product, int delta) {
        int newQty = product.getQuantity() + delta;
        if (newQty < 0) newQty = 0;
        product.setQuantity(newQty);
    }

    // [NEW] Fast-moving products: top 10 by unitsSold
    public List<Product> getFastMovingProducts() { // [NEW]
        return products.stream()
                .sorted((a, b) -> Integer.compare(b.getUnitsSold(), a.getUnitsSold()))
                .limit(10)
                .collect(Collectors.toList());
    }

    // [NEW] Slow-moving products: bottom 10 by unitsSold
    public List<Product> getSlowMovingProducts() { // [NEW]
        return products.stream()
                .sorted(Comparator.comparingInt(Product::getUnitsSold))
                .limit(10)
                .collect(Collectors.toList());
    }
}
