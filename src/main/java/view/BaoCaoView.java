package view;

import database.DatabaseManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

public class BaoCaoView {

    public Parent getView() {
        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        Tab tabTyLe = new Tab("Tỷ lệ lấp đầy", createTyLeLapDayView());
        Tab tabNoPhi = new Tab("Sinh viên nợ phí", createSinhVienNoPhiView());
        Tab tabDoanhThu = new Tab("Doanh thu", createDoanhThuView());

        tabPane.getTabs().addAll(tabTyLe, tabNoPhi, tabDoanhThu);

        return tabPane;
    }

    private VBox createTyLeLapDayView() {
        VBox layout = new VBox(15);
        layout.setPadding(new Insets(20));

        Label title = new Label("THỐNG KÊ TỶ LỆ LẤP ĐẦY THEO TÒA");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        TableView<Object[]> table = new TableView<>();

        TableColumn<Object[], String> colMaToa = new TableColumn<>("Mã tòa");
        colMaToa.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty((String) data.getValue()[0]));

        TableColumn<Object[], String> colTenToa = new TableColumn<>("Tên tòa");
        colTenToa.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty((String) data.getValue()[1]));

        TableColumn<Object[], Integer> colTongGiuong = new TableColumn<>("Tổng giường");
        colTongGiuong.setCellValueFactory(data -> new javafx.beans.property.SimpleObjectProperty<>((Integer) data.getValue()[2]));

        TableColumn<Object[], Integer> colDaSuDung = new TableColumn<>("Đã sử dụng");
        colDaSuDung.setCellValueFactory(data -> new javafx.beans.property.SimpleObjectProperty<>((Integer) data.getValue()[3]));

        TableColumn<Object[], Integer> colConTrong = new TableColumn<>("Còn trống");
        colConTrong.setCellValueFactory(data -> new javafx.beans.property.SimpleObjectProperty<>((Integer) data.getValue()[4]));

        TableColumn<Object[], BigDecimal> colTyLe = new TableColumn<>("Tỷ lệ (%)");
        colTyLe.setCellValueFactory(data -> new javafx.beans.property.SimpleObjectProperty<>((BigDecimal) data.getValue()[5]));

        table.getColumns().addAll(colMaToa, colTenToa, colTongGiuong, colDaSuDung, colConTrong, colTyLe);

        // Load data
        List<Object[]> dataList = DatabaseManager.getTyLeLapDay();
        ObservableList<Object[]> observableData = FXCollections.observableArrayList(dataList);
        table.setItems(observableData);

        Button btnRefresh = new Button("Làm mới");
        btnRefresh.setOnAction(e -> {
            table.getItems().clear();
            table.getItems().addAll(DatabaseManager.getTyLeLapDay());
        });

        layout.getChildren().addAll(title, table, btnRefresh);

        return layout;
    }

    private VBox createSinhVienNoPhiView() {
        VBox layout = new VBox(15);
        layout.setPadding(new Insets(20));

        Label title = new Label("DANH SÁCH SINH VIÊN NỢ PHÍ QUÁ HẠN (> 1 THÁNG)");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        TableView<Object[]> table = new TableView<>();

        TableColumn<Object[], String> colMSSV = new TableColumn<>("MSSV");
        colMSSV.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty((String) data.getValue()[0]));

        TableColumn<Object[], String> colHoTen = new TableColumn<>("Họ tên");
        colHoTen.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty((String) data.getValue()[1]));
        colHoTen.setPrefWidth(200);

        TableColumn<Object[], String> colPhong = new TableColumn<>("Phòng");
        colPhong.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty((String) data.getValue()[2]));

        TableColumn<Object[], Date> colThang = new TableColumn<>("Tháng nợ");
        colThang.setCellValueFactory(data -> new javafx.beans.property.SimpleObjectProperty<>((Date) data.getValue()[3]));

        TableColumn<Object[], BigDecimal> colTongTien = new TableColumn<>("Số tiền nợ");
        colTongTien.setCellValueFactory(data -> new javafx.beans.property.SimpleObjectProperty<>((BigDecimal) data.getValue()[4]));

        TableColumn<Object[], Integer> colSoNgay = new TableColumn<>("Số ngày quá hạn");
        colSoNgay.setCellValueFactory(data -> new javafx.beans.property.SimpleObjectProperty<>((Integer) data.getValue()[5]));

        table.getColumns().addAll(colMSSV, colHoTen, colPhong, colThang, colTongTien, colSoNgay);

        // Load data
        List<Object[]> dataList = DatabaseManager.getSinhVienNoPhi();
        ObservableList<Object[]> observableData = FXCollections.observableArrayList(dataList);
        table.setItems(observableData);

        Button btnRefresh = new Button("Làm mới");
        btnRefresh.setOnAction(e -> {
            table.getItems().clear();
            table.getItems().addAll(DatabaseManager.getSinhVienNoPhi());
        });

        layout.getChildren().addAll(title, table, btnRefresh);

        return layout;
    }

    private VBox createDoanhThuView() {
        VBox layout = new VBox(15);
        layout.setPadding(new Insets(20));

        Label title = new Label("BÁO CÁO DOANH THU THEO THÁNG");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        TableView<Object[]> table = new TableView<>();

        TableColumn<Object[], Date> colThang = new TableColumn<>("Tháng");
        colThang.setCellValueFactory(data -> new javafx.beans.property.SimpleObjectProperty<>((Date) data.getValue()[0]));

        TableColumn<Object[], Integer> colSoHD = new TableColumn<>("Số hóa đơn");
        colSoHD.setCellValueFactory(data -> new javafx.beans.property.SimpleObjectProperty<>((Integer) data.getValue()[1]));

        TableColumn<Object[], BigDecimal> colDaThu = new TableColumn<>("Đã thu");
        colDaThu.setCellValueFactory(data -> new javafx.beans.property.SimpleObjectProperty<>((BigDecimal) data.getValue()[2]));

        TableColumn<Object[], BigDecimal> colChuaThu = new TableColumn<>("Chưa thu");
        colChuaThu.setCellValueFactory(data -> new javafx.beans.property.SimpleObjectProperty<>((BigDecimal) data.getValue()[3]));

        TableColumn<Object[], BigDecimal> colTong = new TableColumn<>("Tổng doanh thu");
        colTong.setCellValueFactory(data -> new javafx.beans.property.SimpleObjectProperty<>((BigDecimal) data.getValue()[4]));

        table.getColumns().addAll(colThang, colSoHD, colDaThu, colChuaThu, colTong);

        // Load data
        List<Object[]> dataList = DatabaseManager.getDoanhThuThang();
        ObservableList<Object[]> observableData = FXCollections.observableArrayList(dataList);
        table.setItems(observableData);

        Button btnRefresh = new Button("Làm mới");
        btnRefresh.setOnAction(e -> {
            table.getItems().clear();
            table.getItems().addAll(DatabaseManager.getDoanhThuThang());
        });

        layout.getChildren().addAll(title, table, btnRefresh);

        return layout;
    }
}
