package model;

public class CartItem {
    private Product product;
    private int quantity;

    public CartItem(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
    }

    public Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public double getLineSubtotal() {
        return product.getSellingPrice() * quantity;
    }

    public double getLineCost() {
        return product.getCostPrice() * quantity;
    }

    public double getLineTax(double taxRate) {
        if (product.isTaxable()) {
            return getLineSubtotal() * taxRate;
        }
        return 0.0;
    }

    public double getLineProfit() {
        return (product.getSellingPrice() - product.getCostPrice()) * quantity;
    }

    @Override
    public String toString() {
        return product.getName() + " x " + quantity + " = " + getLineSubtotal();
    }
}
