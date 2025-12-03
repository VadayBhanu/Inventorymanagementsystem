package model;

import java.time.LocalDate;

public class Product {

    private int productId;
    private String name;
    private Category category;
    private int quantity;
    private LocalDate expiryDate;
    private double costPrice;
    private double sellingPrice;
    private boolean restricted18Plus;
    private boolean taxable;
    private String barcode;

    // [NEW] track how many units sold for fast/slow movement analysis
    private int unitsSold = 0; // [NEW]

    public Product(int productId,
                   String name,
                   Category category,
                   int quantity,
                   LocalDate expiryDate,
                   double costPrice,
                   double sellingPrice,
                   boolean restricted18Plus,
                   boolean taxable,
                   String barcode) {
        this.productId = productId;
        this.name = name;
        this.category = category;
        this.quantity = quantity;
        this.expiryDate = expiryDate;
        this.costPrice = costPrice;
        this.sellingPrice = sellingPrice;
        this.restricted18Plus = restricted18Plus;
        this.taxable = taxable;
        this.barcode = barcode;
    }

    public int getProductId() {
        return productId;
    }

    public String getName() {
        return name;
    }

    public Category getCategory() {
        return category;
    }

    public int getQuantity() {
        return quantity;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public double getCostPrice() {
        return costPrice;
    }

    public double getSellingPrice() {
        return sellingPrice;
    }

    public boolean isRestricted18Plus() {
        return restricted18Plus;
    }

    public boolean isTaxable() {
        return taxable;
    }

    public String getBarcode() {
        return barcode;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }

    public void setCostPrice(double costPrice) {
        this.costPrice = costPrice;
    }

    public void setSellingPrice(double sellingPrice) {
        this.sellingPrice = sellingPrice;
    }

    public void setRestricted18Plus(boolean restricted18Plus) {
        this.restricted18Plus = restricted18Plus;
    }

    public void setTaxable(boolean taxable) {
        this.taxable = taxable;
    }

    public void setBarcode(String barcode) {
        this.barcode = barcode;
    }

    // [NEW] movement tracking
    public void addUnitsSold(int qty) { // [NEW]
        if (qty > 0) {
            this.unitsSold += qty;
        }
    }

    public int getUnitsSold() { // [NEW]
        return unitsSold;
    }

    public boolean isLowStock() {
        return quantity < 5;
    }

    public boolean isExpiringSoon() {
        if (expiryDate == null) return false;
        return !expiryDate.isBefore(LocalDate.now())
                && !expiryDate.isAfter(LocalDate.now().plusDays(15));
    }

    @Override
    public String toString() {
        return "Product{" +
                "id=" + productId +
                ", name='" + name + '\'' +
                ", category=" + (category != null ? category.getName() : "-") +
                ", qty=" + quantity +
                ", expiry=" + expiryDate +
                ", costPrice=" + costPrice +
                ", sellingPrice=" + sellingPrice +
                ", restricted18Plus=" + restricted18Plus +
                ", taxable=" + taxable +
                ", barcode='" + barcode + '\'' +
                ", unitsSold=" + unitsSold + // [NEW]
                '}';
    }
}
