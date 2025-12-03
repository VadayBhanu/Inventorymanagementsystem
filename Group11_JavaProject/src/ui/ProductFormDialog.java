package ui;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.util.Callback;
import model.Category;
import model.Product;
import service.InventoryService;

import java.time.LocalDate;

public class ProductFormDialog extends Dialog<Product> {

    private final InventoryService inventoryService;
    private final Product editProduct;

    public ProductFormDialog(InventoryService inventoryService, Product editProduct) {
        this.inventoryService = inventoryService;
        this.editProduct = editProduct;

        setTitle(editProduct == null ? "Add Product" : "Edit Product");

        // Buttons
        ButtonType saveButton = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(saveButton, ButtonType.CANCEL);

        // ------------------------------------------------------
        // FIELDS
        // ------------------------------------------------------
        TextField idField = new TextField();
        idField.setPromptText("Product ID");
        idField.getStyleClass().add("text-field");

        TextField nameField = new TextField();
        nameField.setPromptText("Product Name");
        nameField.getStyleClass().add("text-field");

        ComboBox<Category> categoryBox = new ComboBox<>();
        categoryBox.getItems().addAll(inventoryService.getAllCategories());
        categoryBox.getStyleClass().add("combo-box");

        TextField qtyField = new TextField();
        qtyField.setPromptText("Quantity");
        qtyField.getStyleClass().add("text-field");

        DatePicker expiryPicker = new DatePicker();
        expiryPicker.getStyleClass().add("date-picker");

        TextField costField = new TextField();
        costField.setPromptText("Cost Price");
        costField.getStyleClass().add("text-field");

        TextField sellField = new TextField();
        sellField.setPromptText("Selling Price");
        sellField.getStyleClass().add("text-field");

        CheckBox chk18 = new CheckBox("18+ Restricted");
        chk18.getStyleClass().add("checkbox");

        CheckBox taxable = new CheckBox("Taxable");
        taxable.getStyleClass().add("checkbox");

        TextField barcodeField = new TextField();
        barcodeField.setPromptText("Barcode");
        barcodeField.getStyleClass().add("text-field");

        // ------------------------------------------------------
        // FILL FIELDS IF EDITING
        // ------------------------------------------------------
        if (editProduct != null) {
            idField.setText(String.valueOf(editProduct.getProductId()));
            idField.setDisable(true);

            nameField.setText(editProduct.getName());
            categoryBox.setValue(editProduct.getCategory());
            qtyField.setText(String.valueOf(editProduct.getQuantity()));
            expiryPicker.setValue(editProduct.getExpiryDate());
            costField.setText(String.valueOf(editProduct.getCostPrice()));
            sellField.setText(String.valueOf(editProduct.getSellingPrice()));
            chk18.setSelected(editProduct.isRestricted18Plus());
            taxable.setSelected(editProduct.isTaxable());
            barcodeField.setText(editProduct.getBarcode());
        }

        // ------------------------------------------------------
        // GRID LAYOUT (WITH CSS CLASSES)
        // ------------------------------------------------------
        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(15);
        grid.setPadding(new Insets(20));
        grid.getStyleClass().add("form-grid");

        grid.add(styledLabel("Product ID:"), 0, 0);
        grid.add(idField, 1, 0);

        grid.add(styledLabel("Name:"), 0, 1);
        grid.add(nameField, 1, 1);

        grid.add(styledLabel("Category:"), 0, 2);
        grid.add(categoryBox, 1, 2);

        grid.add(styledLabel("Quantity:"), 0, 3);
        grid.add(qtyField, 1, 3);

        grid.add(styledLabel("Expiry Date:"), 0, 4);
        grid.add(expiryPicker, 1, 4);

        grid.add(styledLabel("Cost Price:"), 0, 5);
        grid.add(costField, 1, 5);

        grid.add(styledLabel("Selling Price:"), 0, 6);
        grid.add(sellField, 1, 6);

        grid.add(chk18, 1, 7);
        grid.add(taxable, 1, 8);

        grid.add(styledLabel("Barcode:"), 0, 9);
        grid.add(barcodeField, 1, 9);

        // Wrap in a VBox for padding & CSS root class
        VBox wrapper = new VBox(grid);
        wrapper.getStyleClass().add("dialog-root");

        getDialogPane().setContent(wrapper);

        // ------------------------------------------------------
        // CSS
        // ------------------------------------------------------
        var css = getClass().getResource("style.css");
        if (css != null) {
            getDialogPane().getStylesheets().add(css.toExternalForm());
        }

        // ------------------------------------------------------
        // RESULT PROCESSING
        // ------------------------------------------------------
        setResultConverter(new Callback<ButtonType, Product>() {
            @Override
            public Product call(ButtonType button) {
                if (button == saveButton) {

                    // BASIC VALIDATION
                    if (nameField.getText().isBlank() ||
                        categoryBox.getValue() == null ||
                        qtyField.getText().isBlank() ||
                        costField.getText().isBlank() ||
                        sellField.getText().isBlank()) {

                        new Alert(Alert.AlertType.ERROR,
                                "All fields except expiry & barcode are mandatory.")
                                .showAndWait();
                        return null;
                    }

                    try {
                        int id = editProduct == null ?
                                Integer.parseInt(idField.getText()) :
                                editProduct.getProductId();

                        Product p;

                        if (editProduct == null) {
                            p = inventoryService.addProduct(
                                    id,
                                    nameField.getText(),
                                    categoryBox.getValue(),
                                    Integer.parseInt(qtyField.getText()),
                                    expiryPicker.getValue(),
                                    Double.parseDouble(costField.getText()),
                                    Double.parseDouble(sellField.getText()),
                                    chk18.isSelected(),
                                    taxable.isSelected(),
                                    barcodeField.getText()
                            );
                        } else {
                            editProduct.setName(nameField.getText());
                            editProduct.setCategory(categoryBox.getValue());
                            editProduct.setQuantity(Integer.parseInt(qtyField.getText()));
                            editProduct.setExpiryDate(expiryPicker.getValue());
                            editProduct.setCostPrice(Double.parseDouble(costField.getText()));
                            editProduct.setSellingPrice(Double.parseDouble(sellField.getText()));
                            editProduct.setRestricted18Plus(chk18.isSelected());
                            editProduct.setTaxable(taxable.isSelected());
                            editProduct.setBarcode(barcodeField.getText());
                            p = editProduct;
                        }

                        return p;

                    } catch (Exception ex) {
                        new Alert(Alert.AlertType.ERROR,
                                "Invalid input. Check numeric fields.")
                                .showAndWait();
                        return null;
                    }
                }
                return null;
            }
        });
    }

    // ----------------------------------------------------------------------
    // CUSTOM LABEL CREATOR WITH CSS CLASS
    // ----------------------------------------------------------------------
    private Label styledLabel(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("label");
        return label;
    }
}
