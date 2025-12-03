import javafx.application.Application;
import javafx.stage.Stage;
import javafx.scene.Scene;
import service.AuthService;
import service.InventoryService;
import service.ReportService;
import service.SalesService;
import ui.LoginUI;

public class MainFX extends Application {

    private AuthService authService;
    private InventoryService inventoryService;
    private SalesService salesService;
    private ReportService reportService;

    @Override
    public void start(Stage primaryStage) {

        authService = new AuthService();
        inventoryService = new InventoryService();
        salesService = new SalesService();
        reportService = new ReportService();

        LoginUI loginUI = new LoginUI(authService, inventoryService, salesService, reportService);

        Scene scene = loginUI.buildScene();

        // 100% WORKING CSS LOADER
        String css = getClass().getResource("/ui/style.css").toExternalForm();
        scene.getStylesheets().add(css);

        primaryStage.setScene(scene);
        primaryStage.setTitle("Inventory Management System");
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
