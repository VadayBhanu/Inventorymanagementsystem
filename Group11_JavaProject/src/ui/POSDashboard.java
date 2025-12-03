package ui;

import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import model.CartItem;
import model.Product;
import model.Sale;
import service.InventoryService;
import service.ReportService;
import service.SalesService;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class POSDashboard {

    private final InventoryService inventoryService;
    private final SalesService salesService;
    private final ReportService reportService;

    private final ObservableList<CartItem> cartItems = FXCollections.observableArrayList();

    private Label subtotalLabel = new Label("Subtotal: 0.00");
    private Label taxLabel = new Label("Tax: 0.00");
    private Label totalLabel = new Label("Total: 0.00");

    // Discount amount (flat or % converted to amount)
    private double appliedDiscount = 0;

    public POSDashboard(InventoryService inventoryService,
                        SalesService salesService,
                        ReportService reportService) {
        this.inventoryService = inventoryService;
        this.salesService = salesService;
        this.reportService = reportService;
    }

    public void start(Stage stage) {

        Label title = new Label("Point Of Sale");
        title.getStyleClass().add("title-text");

        // Input fields
        TextField idField = new TextField();
        idField.setPromptText("Product ID");

        TextField barcodeField = new TextField();
        barcodeField.setPromptText("Barcode");

        TextField qtyField = new TextField();
        qtyField.setPromptText("Qty");

        Button addByIdBtn = new Button("Add by ID");
        Button addByBarcodeBtn = new Button("Add by Barcode");

        addByIdBtn.setOnAction(e -> addItemById(idField.getText(), qtyField.getText()));
        addByBarcodeBtn.setOnAction(e -> addItemByBarcode(barcodeField.getText(), qtyField.getText()));

        HBox inputRow = new HBox(10, idField, barcodeField, qtyField, addByIdBtn, addByBarcodeBtn);
        inputRow.setAlignment(Pos.CENTER_LEFT);
        inputRow.setPadding(new Insets(10, 0, 10, 0));

        // Cart table
        TableView<CartItem> table = createCartTable();
        table.setItems(cartItems);

        // Action buttons
        Button removeBtn = new Button("Remove Selected");
        Button clearBtn = new Button("Clear Cart");
        Button checkoutBtn = new Button("Checkout");
        Button refundBtn = new Button("Refund");
        Button priceCheckBtn = new Button("Price Check");
        Button discountBtn = new Button("Apply Discount");   // NEW BUTTON

        removeBtn.setOnAction(e -> {
            CartItem sel = table.getSelectionModel().getSelectedItem();
            if (sel != null) {
                cartItems.remove(sel);
                updateTotals();
            }
        });

        clearBtn.setOnAction(e -> {
            cartItems.clear();
            appliedDiscount = 0;
            updateTotals();
        });

        checkoutBtn.setOnAction(e -> checkout());
        refundBtn.setOnAction(e -> openRefundDialog());
        priceCheckBtn.setOnAction(e -> showPriceCheckDialog());
        discountBtn.setOnAction(e -> openDiscountDialog());

        // Button row (NOW includes discount)
        HBox bottomButtons = new HBox(12,
                removeBtn, clearBtn, checkoutBtn,
                discountBtn, refundBtn, priceCheckBtn
        );
        bottomButtons.setAlignment(Pos.CENTER_LEFT);
        bottomButtons.setPadding(new Insets(10, 0, 0, 0));

        VBox totalsBox = new VBox(5,
                subtotalLabel,
                taxLabel,
                totalLabel
        );

        VBox root = new VBox(10, title, inputRow, table, totalsBox, bottomButtons);
        root.setPadding(new Insets(20));
        root.getStyleClass().add("root");

        Scene scene = new Scene(root, 900, 600);
        scene.getStylesheets().add(getClass().getResource("style.css").toExternalForm());

        stage.setScene(scene);
        stage.setTitle("POS Dashboard");
        stage.show();
    }

    // =====================================================================================
    // CART TABLE
    // =====================================================================================
    private TableView<CartItem> createCartTable() {
        TableView<CartItem> table = new TableView<>();

        TableColumn<CartItem, Integer> idCol = new TableColumn<>("Product ID");
        idCol.setCellValueFactory(ci ->
                new SimpleIntegerProperty(ci.getValue().getProduct().getProductId()).asObject());
        idCol.setPrefWidth(90);

        TableColumn<CartItem, String> nameCol = new TableColumn<>("Product Name");
        nameCol.setCellValueFactory(ci ->
                new SimpleStringProperty(ci.getValue().getProduct().getName()));
        nameCol.setPrefWidth(180);

        TableColumn<CartItem, Integer> qtyCol = new TableColumn<>("Qty");
        qtyCol.setCellValueFactory(ci ->
                new SimpleIntegerProperty(ci.getValue().getQuantity()).asObject());
        qtyCol.setPrefWidth(60);

        TableColumn<CartItem, Double> priceCol = new TableColumn<>("Price");
        priceCol.setCellValueFactory(ci ->
                new SimpleDoubleProperty(ci.getValue().getProduct().getSellingPrice()).asObject());
        priceCol.setPrefWidth(80);

        TableColumn<CartItem, Double> subCol = new TableColumn<>("Line Total");
        subCol.setCellValueFactory(ci ->
                new SimpleDoubleProperty(ci.getValue().getLineSubtotal()).asObject());
        subCol.setPrefWidth(100);

        table.getColumns().addAll(idCol, nameCol, qtyCol, priceCol, subCol);
        return table;
    }

    // =====================================================================================
    // ADD ITEMS
    // =====================================================================================
    private void addItemById(String idText, String qtyText) {
        try {
            int id = Integer.parseInt(idText.trim());
            int qty = Integer.parseInt(qtyText.trim());
            if (qty <= 0) { showError("Enter valid quantity."); return; }

            Product p = inventoryService.findByProductId(id);
            if (p == null) { showError("Product not found."); return; }
            if (qty > p.getQuantity()) { showError("Not enough stock."); return; }

            addToCart(p, qty);
        } catch (Exception e) {
            showError("Invalid input.");
        }
    }

    private void addItemByBarcode(String barcode, String qtyText) {
        try {
            int qty = Integer.parseInt(qtyText.trim());
            if (qty <= 0) { showError("Enter valid quantity."); return; }

            Product p = inventoryService.findByBarcode(barcode.trim());
            if (p == null) { showError("Product not found."); return; }
            if (qty > p.getQuantity()) { showError("Not enough stock."); return; }

            addToCart(p, qty);
        } catch (Exception e) {
            showError("Invalid input.");
        }
    }

    private void addToCart(Product p, int qty) {
        for (CartItem ci : cartItems) {
            if (ci.getProduct().getProductId() == p.getProductId()) {
                ci.setQuantity(ci.getQuantity() + qty);
                updateTotals();
                return;
            }
        }
        cartItems.add(new CartItem(p, qty));
        updateTotals();
    }

    // =====================================================================================
    // TOTALS + DISCOUNT
    // =====================================================================================
    private void updateTotals() {
        double subtotal = subtotal();
        double tax = taxTotal();
        double total = subtotal + tax - appliedDiscount;

        subtotalLabel.setText("Subtotal: " + String.format("%.2f", subtotal));
        taxLabel.setText("Tax: " + String.format("%.2f", tax));
        totalLabel.setText("Total: " + String.format("%.2f", total));
    }

    private double subtotal() {
        return cartItems.stream().mapToDouble(ci -> ci.getLineSubtotal()).sum();
    }

    private double taxTotal() {
        return cartItems.stream()
                .mapToDouble(ci -> ci.getLineTax(reportService.getTaxRate()))
                .sum();
    }

    // =====================================================================================
    // DISCOUNT FEATURE
    // =====================================================================================
    private void openDiscountDialog() {

        TextInputDialog dialog = new TextInputDialog();
        dialog.setHeaderText("Apply Discount");
        dialog.setContentText("Enter discount (e.g., 10% or 2.50):");

        Optional<String> result = dialog.showAndWait();
        if (result.isEmpty()) return;

        String dText = result.get().trim();
        double subtotal = subtotal();
        double tax = taxTotal();
        double before = subtotal + tax;

        double discount = 0;

        try {
            if (dText.endsWith("%")) {
                double percent = Double.parseDouble(dText.replace("%", ""));
                discount = subtotal * (percent / 100.0);
            } else {
                discount = Double.parseDouble(dText);
            }
        } catch (Exception e) {
            showError("Invalid discount format.");
            return;
        }

        if (discount < 0 || discount > before) {
            showError("Discount value invalid.");
            return;
        }

        appliedDiscount = discount;
        updateTotals();
        showInfo("Discount Applied!");
    }

    // =====================================================================================
    // CHECKOUT
    // =====================================================================================
    private void checkout() {

        if (cartItems.isEmpty()) {
            showError("Cart is empty.");
            return;
        }

        // Age check for 18+ items
        if (cartItems.stream().anyMatch(ci -> ci.getProduct().isRestricted18Plus())) {
            Alert age = new Alert(Alert.AlertType.CONFIRMATION,
                    "Cart contains 18+ items.\nCustomer is 18+?",
                    ButtonType.YES, ButtonType.NO);
            age.showAndWait();
            if (age.getResult() != ButtonType.YES) return;
        }

        double subtotal = subtotal();
        double tax = taxTotal();
        double profit = cartItems.stream().mapToDouble(ci -> ci.getLineProfit()).sum();
        double finalTotal = subtotal + tax - appliedDiscount;

        // Payment method
        TextInputDialog pay = new TextInputDialog("Cash");
        pay.setHeaderText("Payment Method:");
        pay.showAndWait();

        // Update inventory
        for (CartItem ci : cartItems)
            inventoryService.updateStock(ci.getProduct(), -ci.getQuantity());

        Sale sale = salesService.recordSale(
                new ArrayList<>(cartItems), finalTotal, tax, profit
        );

        // Receipt option
        Alert ask = new Alert(Alert.AlertType.CONFIRMATION,
                "Sale Completed!\nTotal: " + String.format("%.2f", finalTotal) +
                        "\nPrint receipt?", ButtonType.YES, ButtonType.NO);
        ask.showAndWait();

        if (ask.getResult() == ButtonType.YES)
            reportService.generateReceipt(sale);

        // RESET
        cartItems.clear();
        appliedDiscount = 0;
        updateTotals();

        showInfo("Sale ID: " + sale.getSaleId());
    }

    // =====================================================================================
    // REFUND
    // =====================================================================================
    private void openRefundDialog() {
        TextInputDialog saleDialog = new TextInputDialog();
        saleDialog.setHeaderText("Refund Sale");
        saleDialog.setContentText("Enter Sale ID:");

        Optional<String> res = saleDialog.showAndWait();
        if (res.isEmpty()) return;

        int saleId;
        try { saleId = Integer.parseInt(res.get()); }
        catch (Exception e) { showError("Invalid sale ID."); return; }

        Sale sale = salesService.getSaleById(saleId);
        if (sale == null) { showError("Sale not found."); return; }

        ChoiceDialog<CartItem> itemDialog =
                new ChoiceDialog<>(sale.getItems().get(0), sale.getItems());
        itemDialog.setHeaderText("Select Item To Refund");

        Optional<CartItem> chosen = itemDialog.showAndWait();
        if (chosen.isEmpty()) return;

        CartItem item = chosen.get();

        TextInputDialog qtyDialog = new TextInputDialog(String.valueOf(item.getQuantity()));
        qtyDialog.setHeaderText("Enter qty to refund:");
        Optional<String> qtyRes = qtyDialog.showAndWait();
        if (qtyRes.isEmpty()) return;

        int qty = Integer.parseInt(qtyRes.get());
        if (qty <= 0 || qty > item.getQuantity()) {
            showError("Invalid quantity.");
            return;
        }

        inventoryService.updateStock(item.getProduct(), qty);
        showInfo("Refund processed successfully.");
    }

    // =====================================================================================
    // PRICE CHECK
    // =====================================================================================
    private void showPriceCheckDialog() {
        TextInputDialog d = new TextInputDialog();
        d.setHeaderText("Price Check");
        d.setContentText("Enter Product ID or Barcode:");

        d.showAndWait().ifPresent(value -> {
            value = value.trim();

            Product p =
                    value.matches("\\d+")
                            ? inventoryService.findByProductId(Integer.parseInt(value))
                            : inventoryService.findByBarcode(value);

            if (p == null) {
                showError("Product not found.");
                return;
            }

            showInfo(
                    "Name: " + p.getName() +
                            "\nPrice: " + String.format("%.2f", p.getSellingPrice()) +
                            "\nQty: " + p.getQuantity() +
                            "\nExpiry: " + p.getExpiryDate() +
                            "\nCategory: " + p.getCategory().getName()
            );
        });
    }

    // =====================================================================================
    // ALERT HELPERS
    // =====================================================================================
    private void showError(String msg) {
        new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK).showAndWait();
    }

    private void showInfo(String msg) {
        new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK).showAndWait();
    }
}

