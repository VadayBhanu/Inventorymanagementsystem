package ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import model.Role;
import model.User;
import service.AuthService;
import service.InventoryService;
import service.ReportService;
import service.SalesService;

import java.net.URL;

public class LoginUI {

    private final AuthService authService;
    private final InventoryService inventoryService;
    private final SalesService salesService;
    private final ReportService reportService;

    public LoginUI(AuthService authService,
                   InventoryService inventoryService,
                   SalesService salesService,
                   ReportService reportService) {

        this.authService = authService;
        this.inventoryService = inventoryService;
        this.salesService = salesService;
        this.reportService = reportService;
    }

    /** BUILD THE SCENE USING CSS */
    public Scene buildScene() {

        // --------------------------
        // Title
        // --------------------------
        Label title = new Label("Inventory Management System");
        title.getStyleClass().add("title-text");

        // --------------------------
        // User ID input
        // --------------------------
        Label idLabel = new Label("User ID (4 digits):");
        idLabel.getStyleClass().add("label");

        TextField idField = new TextField();
        idField.setPromptText("e.g. 1001");
        idField.getStyleClass().add("text-field");

        // --------------------------
        // Password input
        // --------------------------
        Label passLabel = new Label("Password (8 characters):");
        passLabel.getStyleClass().add("label");

        PasswordField passField = new PasswordField();
        passField.setPromptText("e.g. admin123");
        passField.getStyleClass().add("password-field");

        // --------------------------
        // Error message
        // --------------------------
        Label error = new Label();
        error.getStyleClass().add("error-label");

        // --------------------------
        // Login button
        // --------------------------
        Button loginBtn = new Button("Login");
        loginBtn.getStyleClass().add("button");

        loginBtn.setOnAction(e -> {
            String idText = idField.getText().trim();
            String pwd = passField.getText().trim();

            int userId;
            try {
                userId = Integer.parseInt(idText);
            } catch (NumberFormatException ex) {
                error.setText("User ID must be 4 digits.");
                return;
            }

            if (pwd.length() != 8) {
                error.setText("Password must be 8 characters.");
                return;
            }

            User user = authService.login(userId, pwd);

            if (user == null) {
                error.setText("Invalid username or password.");
                return;
            }

            error.setText("");

            if (user.getRole() == Role.ADMIN) {
                AdminDashboard adminUI =
                        new AdminDashboard(inventoryService, salesService, reportService);
                adminUI.start(new Stage());

            } else {
                POSDashboard posUI =
                        new POSDashboard(inventoryService, salesService, reportService);
                posUI.start(new Stage());
            }
        });

        // --------------------------
        // Form layout
        // --------------------------
        GridPane form = new GridPane();
        form.setHgap(15);
        form.setVgap(15);
        form.add(idLabel, 0, 0);
        form.add(idField, 1, 0);
        form.add(passLabel, 0, 1);
        form.add(passField, 1, 1);

        // --------------------------
        // Root layout
        // --------------------------
        VBox root = new VBox(25, title, form, loginBtn, error);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));
        root.getStyleClass().add("root");

        Scene scene = new Scene(root, 450, 320);

        // --------------------------
        // LOAD CSS SAFELY
        // --------------------------
        URL css = LoginUI.class.getResource("style.css");

        if (css != null) {
            scene.getStylesheets().add(css.toExternalForm());
        } else {
            System.out.println("⚠ CSS NOT FOUND → Expected at: src/ui/style.css");
        }

        return scene;
    }

    /** SHOW WINDOW */
    public void start(Stage stage) {
        stage.setScene(buildScene());
        stage.setTitle("Login - IMS");
        stage.show();
    }
}
