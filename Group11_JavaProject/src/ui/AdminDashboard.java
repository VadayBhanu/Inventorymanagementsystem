package ui;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import model.Category;
import model.Product;
import model.Sale;
import service.InventoryService;
import service.ReportService;
import service.SalesService;

import java.time.LocalDate;
import java.util.List;

public class AdminDashboard {

    private final InventoryService inventoryService;
    private final SalesService salesService;
    private final ReportService reportService;

    private final ObservableList<Category> categoryData =
            FXCollections.observableArrayList();
    private final ObservableList<Product> productData =
            FXCollections.observableArrayList();

    public AdminDashboard(InventoryService inventoryService,
                          SalesService salesService,
                          ReportService reportService) {
        this.inventoryService = inventoryService;
        this.salesService = salesService;
        this.reportService = reportService;
    }

    public void start(Stage stage) {

        TabPane tabPane = new TabPane();

        Tab overviewTab = new Tab("Overview", buildOverviewPane());
        overviewTab.setClosable(false);

        Tab categoryTab = new Tab("Categories", buildCategoryPane());
        categoryTab.setClosable(false);

        Tab productTab = new Tab("Products", buildProductPane());
        productTab.setClosable(false);

        Tab alertsTab = new Tab("Alerts", buildAlertsPane());
        alertsTab.setClosable(false);

        Tab salesTab = new Tab("Today's Sales", buildSalesPane());
        salesTab.setClosable(false);

        // [NEW] movement tab
        Tab movementTab = new Tab("Product Movement", buildMovementPane()); // [NEW]
        movementTab.setClosable(false);                                     // [NEW]

        tabPane.getTabs().addAll(overviewTab, categoryTab, productTab, alertsTab, salesTab, movementTab); // [CHANGED]

        Scene scene = new Scene(tabPane, 900, 600);
        scene.getStylesheets().add(getClass().getResource("style.css").toExternalForm());
        stage.setScene(scene);
        stage.setTitle("Admin Dashboard - IMS");
        stage.show();
    }

    // 1) OVERVIEW
    private Pane buildOverviewPane() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(20));

        Label title = new Label("Inventory Summary");
        title.getStyleClass().add("title-text");

        Label categories = new Label();
        Label products = new Label();
        Label lowStock = new Label();
        Label expiring = new Label();

        Button refresh = new Button("Refresh Summary");
        refresh.setOnAction(e -> {
            categories.setText("Total categories: " + inventoryService.getAllCategories().size());
            products.setText("Total products: " + inventoryService.getAllProducts().size());
            lowStock.setText("Low stock (<5): " + inventoryService.getLowStockProducts().size());
            expiring.setText("Expiring in 15 days: " + inventoryService.getExpiringSoonProducts().size());
        });

        refresh.fire(); // load initial values

        box.getChildren().addAll(title, categories, products, lowStock, expiring, refresh);
        return box;
    }

    // 2) CATEGORY MANAGEMENT
    private Pane buildCategoryPane() {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(10));

        ListView<Category> listView = new ListView<>(categoryData);
        reloadCategories();

        Button addBtn = new Button("Add Category");
        Button editBtn = new Button("Edit Selected");
        Button deleteBtn = new Button("Delete Selected");

        addBtn.setOnAction(e -> addCategory());
        editBtn.setOnAction(e -> editCategory(listView.getSelectionModel().getSelectedItem()));
        deleteBtn.setOnAction(e -> deleteCategory(listView.getSelectionModel().getSelectedItem()));

        HBox buttons = new HBox(10, addBtn, editBtn, deleteBtn);
        buttons.setPadding(new Insets(10));
        buttons.setAlignment(Pos.CENTER_LEFT);

        root.setCenter(listView);
        root.setBottom(buttons);

        return root;
    }

    private void reloadCategories() {
        categoryData.setAll(inventoryService.getAllCategories());
    }

    private void addCategory() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setHeaderText("Add New Category");
        dialog.setContentText("Category name:");

        dialog.showAndWait().ifPresent(name -> {
            if (!name.isBlank()) {
                inventoryService.addCategory(name.trim());
                reloadCategories();
            }
        });
    }

    private void editCategory(Category cat) {
        if (cat == null) return;

        TextInputDialog dialog = new TextInputDialog(cat.getName());
        dialog.setHeaderText("Edit Category");
        dialog.setContentText("New name:");

        dialog.showAndWait().ifPresent(newName -> {
            if (!newName.isBlank()) {
                cat.setName(newName.trim());
                reloadCategories();
            }
        });
    }

    private void deleteCategory(Category cat) {
        if (cat == null) return;
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete category '" + cat.getName() + "' ?",
                ButtonType.YES, ButtonType.NO);
        confirm.showAndWait();
        if (confirm.getResult() == ButtonType.YES) {
            inventoryService.deleteCategory(cat.getId());
            reloadCategories();
        }
    }

    // 3) PRODUCT MANAGEMENT
    private Pane buildProductPane() {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(10));

        TableView<Product> table = new TableView<>(productData);

        TableColumn<Product, Number> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(c ->
                new javafx.beans.property.SimpleIntegerProperty(c.getValue().getProductId()));
        idCol.setPrefWidth(60);

        TableColumn<Product, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(c.getValue().getName()));
        nameCol.setPrefWidth(180);

        TableColumn<Product, Number> qtyCol = new TableColumn<>("Qty");
        qtyCol.setCellValueFactory(c ->
                new javafx.beans.property.SimpleIntegerProperty(c.getValue().getQuantity()));
        qtyCol.setPrefWidth(60);

        TableColumn<Product, Number> priceCol = new TableColumn<>("Price");
        priceCol.setCellValueFactory(c ->
                new javafx.beans.property.SimpleDoubleProperty(c.getValue().getSellingPrice()));
        priceCol.setPrefWidth(80);

        table.getColumns().addAll(idCol, nameCol, qtyCol, priceCol);

        reloadProducts();

        Button addBtn = new Button("Add Product");
        Button editBtn = new Button("Edit Selected");
        Button deleteBtn = new Button("Delete Selected");
        Button refreshBtn = new Button("Refresh");

        addBtn.setOnAction(e -> addProduct());
        editBtn.setOnAction(e -> editProduct(table.getSelectionModel().getSelectedItem()));
        deleteBtn.setOnAction(e -> deleteProduct(table.getSelectionModel().getSelectedItem()));
        refreshBtn.setOnAction(e -> reloadProducts());

        HBox btns = new HBox(10, addBtn, editBtn, deleteBtn, refreshBtn);
        btns.setPadding(new Insets(10));
        btns.setAlignment(Pos.CENTER_LEFT);

        root.setCenter(table);
        root.setBottom(btns);

        return root;
    }

    private void reloadProducts() {
        productData.setAll(inventoryService.getAllProducts());
    }

    // Simple dialog-based product create/update, reusing backend
    private void addProduct() {
        ProductFormDialog dialog = new ProductFormDialog(inventoryService, null);
        dialog.showAndWait().ifPresent(p -> reloadProducts());
    }

    private void editProduct(Product p) {
        if (p == null) return;
        ProductFormDialog dialog = new ProductFormDialog(inventoryService, p);
        dialog.showAndWait().ifPresent(updated -> reloadProducts());
    }

    private void deleteProduct(Product p) {
        if (p == null) return;
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete product '" + p.getName() + "' ?",
                ButtonType.YES, ButtonType.NO);
        confirm.showAndWait();
        if (confirm.getResult() == ButtonType.YES) {
            inventoryService.deleteProduct(p.getProductId());
            reloadProducts();
        }
    }

    // 4) ALERTS (low stock + expiry)
    private Pane buildAlertsPane() {
        VBox root = new VBox(15);
        root.setPadding(new Insets(15));

        Label lowTitle = new Label("Low Stock (<5)");
        lowTitle.setStyle("-fx-font-weight: bold;");

        ListView<Product> lowList = new ListView<>();
        lowList.getItems().setAll(inventoryService.getLowStockProducts());

        Label expTitle = new Label("Expiring in 15 days");
        expTitle.setStyle("-fx-font-weight: bold;");

        ListView<Product> expList = new ListView<>();
        expList.getItems().setAll(inventoryService.getExpiringSoonProducts());

        Button refresh = new Button("Refresh Alerts");
        refresh.setOnAction(e -> {
            lowList.getItems().setAll(inventoryService.getLowStockProducts());
            expList.getItems().setAll(inventoryService.getExpiringSoonProducts());
        });

        // [NEW] export low stock to text/“pdf”
        Button exportLowStock = new Button("Export Low Stock Report"); // [NEW]
        exportLowStock.setOnAction(e -> {                              // [NEW]
            List<Product> low = inventoryService.getLowStockProducts();
            reportService.exportLowStockReport("low_stock_report.txt", low);
            new Alert(Alert.AlertType.INFORMATION,
                    "Low stock report saved as low_stock_report.txt",
                    ButtonType.OK).showAndWait();
        });                                                            // [NEW]

        root.getChildren().addAll(lowTitle, lowList, expTitle, expList, refresh, exportLowStock); // [CHANGED]
        return root;
    }

    // 5) TODAY'S SALES
    private Pane buildSalesPane() {
        VBox root = new VBox(10);
        root.setPadding(new Insets(15));

        Label title = new Label("Today's Sales Report");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        Label totalSales = new Label();
        Label totalTax = new Label();
        Label totalProfit = new Label();
        Label billCount = new Label();

        Button refresh = new Button("Refresh");
        refresh.setOnAction(e -> {
            List<Sale> sales = salesService.getSalesByDate(LocalDate.now());
            double sumAmount = 0;
            double sumTax = 0;
            double sumProfit = 0;
            for (Sale s : sales) {
                sumAmount += s.getTotalAmount();
                sumTax += s.getTotalTax();
                sumProfit += s.getTotalProfit();
            }
            totalSales.setText("Total sales: " + String.format("%.2f", sumAmount));
            totalTax.setText("Total tax: " + String.format("%.2f", sumTax));
            totalProfit.setText("Total profit: " + String.format("%.2f", sumProfit));
            billCount.setText("Number of bills: " + sales.size());
        });

        refresh.fire();

        root.getChildren().addAll(title, totalSales, totalTax, totalProfit, billCount, refresh);
        return root;
    }

    // [NEW] MOVEMENT TAB
    private Pane buildMovementPane() { // [NEW]
        VBox root = new VBox(10);
        root.setPadding(new Insets(15));

        Label fastTitle = new Label("Fast Moving Products (Top 10)");
        fastTitle.setStyle("-fx-font-weight: bold;");

        ListView<Product> fastList = new ListView<>();
        fastList.getItems().setAll(inventoryService.getFastMovingProducts());

        Label slowTitle = new Label("Slow Moving Products (Bottom 10)");
        slowTitle.setStyle("-fx-font-weight: bold;");

        ListView<Product> slowList = new ListView<>();
        slowList.getItems().setAll(inventoryService.getSlowMovingProducts());

        Button refresh = new Button("Refresh Movement");
        refresh.setOnAction(e -> {
            fastList.getItems().setAll(inventoryService.getFastMovingProducts());
            slowList.getItems().setAll(inventoryService.getSlowMovingProducts());
        });

        root.getChildren().addAll(fastTitle, fastList, slowTitle, slowList, refresh);
        return root;
    } // [NEW]
}
