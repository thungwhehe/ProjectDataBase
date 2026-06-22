import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import view.StartView;
import view.MainDashboard;

public class Main extends Application {

    private Stage primaryStage;

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        showStartView();
    }

    public void showStartView() {
        StartView startView = new StartView();
        Scene scene = new Scene(startView.getView(), 600, 400);

        startView.setStartAction(e -> showMainDashboard());

        primaryStage.setTitle("Hệ thống Quản lý Ký túc xá HUST");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public void showMainDashboard() {
        MainDashboard dashboard = new MainDashboard();
        Scene scene = new Scene(dashboard.getView(), 1200, 700);
        primaryStage.setScene(scene);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
