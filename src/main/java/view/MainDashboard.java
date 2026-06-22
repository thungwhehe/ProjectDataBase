package view;

import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class MainDashboard {

    private BorderPane mainLayout = new BorderPane();
    private StackPane contentArea = new StackPane();

    public Parent getView() {
        // Left sidebar menu
        VBox sidebar = createSidebar();

        // Content area
        contentArea.setStyle("-fx-background-color: #f5f5f5;");
        contentArea.setPadding(new Insets(20));

        // Show welcome message initially
        Label welcomeLabel = new Label("Chào mừng đến với Hệ thống Quản lý Ký túc xá HUST\n\nChọn chức năng từ menu bên trái để bắt đầu.");
        welcomeLabel.setStyle("-fx-font-size: 18px; -fx-text-alignment: center;");
        contentArea.getChildren().add(welcomeLabel);

        mainLayout.setLeft(sidebar);
        mainLayout.setCenter(contentArea);

        return mainLayout;
    }

    private VBox createSidebar() {
        VBox sidebar = new VBox(5);
        sidebar.setPrefWidth(220);
        sidebar.setPadding(new Insets(20, 10, 20, 10));
        sidebar.setStyle("-fx-background-color: #2c3e50;");

        Label titleLabel = new Label("MENU QUẢN LÝ");
        titleLabel.setStyle("-fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold;");
        titleLabel.setPadding(new Insets(0, 0, 20, 0));

        Button btnToaNha = createMenuButton("🏢 Tòa nhà");
        Button btnPhong = createMenuButton("🚪 Phòng");
        Button btnSinhVien = createMenuButton("👤 Sinh viên");
        Button btnHopDong = createMenuButton("📋 Hợp đồng");
        Button btnHoaDon = createMenuButton("💰 Hóa đơn");
        Button btnThietBi = createMenuButton("🔧 Thiết bị");
        Button btnBaoCao = createMenuButton("📊 Báo cáo");

        // Set actions
        btnToaNha.setOnAction(e -> showContent(new ToaNhaView().getView()));
        btnPhong.setOnAction(e -> showContent(new PhongView().getView()));
        btnSinhVien.setOnAction(e -> showContent(new SinhVienView().getView()));
        btnHopDong.setOnAction(e -> showContent(new HopDongView().getView()));
        btnHoaDon.setOnAction(e -> showContent(new HoaDonView().getView()));
        btnThietBi.setOnAction(e -> showContent(new ThietBiView().getView()));
        btnBaoCao.setOnAction(e -> showContent(new BaoCaoView().getView()));

        sidebar.getChildren().addAll(titleLabel, btnToaNha, btnPhong, btnSinhVien,
                btnHopDong, btnHoaDon, btnThietBi, btnBaoCao);

        return sidebar;
    }

    private Button createMenuButton(String text) {
        Button btn = new Button(text);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        btn.setStyle("-fx-background-color: transparent; -fx-text-fill: white; " +
                "-fx-font-size: 14px; -fx-padding: 12 15 12 15; -fx-cursor: hand;");
        btn.setOnMouseEntered(e ->
                btn.setStyle("-fx-background-color: #34495e; -fx-text-fill: white; " +
                        "-fx-font-size: 14px; -fx-padding: 12 15 12 15; -fx-cursor: hand;"));
        btn.setOnMouseExited(e ->
                btn.setStyle("-fx-background-color: transparent; -fx-text-fill: white; " +
                        "-fx-font-size: 14px; -fx-padding: 12 15 12 15; -fx-cursor: hand;"));
        return btn;
    }

    private void showContent(Parent content) {
        contentArea.getChildren().clear();
        contentArea.getChildren().add(content);
    }
}
