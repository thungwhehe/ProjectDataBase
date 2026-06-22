package view;

import database.DatabaseManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import model.HoaDon;
import model.Phong;

import java.math.BigDecimal;
import java.time.LocalDate;

public class HoaDonView {

    private TableView<HoaDon> table = new TableView<>();
    private ObservableList<HoaDon> data = FXCollections.observableArrayList();

    private ComboBox<Phong> cbPhong = new ComboBox<>();
    private DatePicker dpThangNam = new DatePicker();
    private TextField tfDienCu = new TextField();
    private TextField tfDienMoi = new TextField();
    private TextField tfNuocCu = new TextField();
    private TextField tfNuocMoi = new TextField();

    public Parent getView() {
        VBox layout = new VBox(15);
        layout.setPadding(new Insets(20));

        Label title = new Label("QUẢN LÝ HÓA ĐƠN ĐIỆN NƯỚC");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        // Filter
        HBox filterBox = new HBox(10);
        ComboBox<Phong> cbFilterPhong = new ComboBox<>();
        cbFilterPhong.getItems().add(null);
        cbFilterPhong.getItems().addAll(DatabaseManager.getAllPhong());
        cbFilterPhong.setPromptText("Lọc theo phòng");
        cbFilterPhong.setOnAction(e -> {
            Phong selected = cbFilterPhong.getValue();
            if (selected == null) {
                loadData();
            } else {
                data.clear();
                data.addAll(DatabaseManager.getHoaDonByPhong(selected.getMaPhong()));
            }
        });
        filterBox.getChildren().addAll(new Label("Lọc:"), cbFilterPhong);

        setupTable();
        GridPane form = createForm();
        HBox buttons = createButtons();

        layout.getChildren().addAll(title, filterBox, table, form, buttons);

        loadData();

        return layout;
    }

    private void setupTable() {
        TableColumn<HoaDon, Integer> colMaHD = new TableColumn<>("Mã HĐ");
        colMaHD.setCellValueFactory(new PropertyValueFactory<>("maHoaDon"));

        TableColumn<HoaDon, String> colPhong = new TableColumn<>("Phòng");
        colPhong.setCellValueFactory(new PropertyValueFactory<>("maPhong"));

        TableColumn<HoaDon, LocalDate> colThang = new TableColumn<>("Tháng");
        colThang.setCellValueFactory(new PropertyValueFactory<>("thangNam"));

        TableColumn<HoaDon, Integer> colDienCu = new TableColumn<>("Điện cũ");
        colDienCu.setCellValueFactory(new PropertyValueFactory<>("chiSoDienCu"));

        TableColumn<HoaDon, Integer> colDienMoi = new TableColumn<>("Điện mới");
        colDienMoi.setCellValueFactory(new PropertyValueFactory<>("chiSoDienMoi"));

        TableColumn<HoaDon, Integer> colNuocCu = new TableColumn<>("Nước cũ");
        colNuocCu.setCellValueFactory(new PropertyValueFactory<>("chiSoNuocCu"));

        TableColumn<HoaDon, Integer> colNuocMoi = new TableColumn<>("Nước mới");
        colNuocMoi.setCellValueFactory(new PropertyValueFactory<>("chiSoNuocMoi"));

        TableColumn<HoaDon, BigDecimal> colTong = new TableColumn<>("Tổng tiền");
        colTong.setCellValueFactory(new PropertyValueFactory<>("tongTien"));

        TableColumn<HoaDon, String> colTrangThai = new TableColumn<>("Trạng thái");
        colTrangThai.setCellValueFactory(new PropertyValueFactory<>("trangThaiThanhToan"));

        table.getColumns().addAll(colMaHD, colPhong, colThang, colDienCu, colDienMoi,
                colNuocCu, colNuocMoi, colTong, colTrangThai);
        table.setItems(data);
        table.setPrefHeight(250);
    }

    private GridPane createForm() {
        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.setPadding(new Insets(10));

        cbPhong.getItems().addAll(DatabaseManager.getAllPhong());
        dpThangNam.setValue(LocalDate.now().withDayOfMonth(1));

        form.add(new Label("Phòng:"), 0, 0);
        form.add(cbPhong, 1, 0);
        form.add(new Label("Tháng:"), 2, 0);
        form.add(dpThangNam, 3, 0);
        form.add(new Label("Số điện cũ:"), 0, 1);
        form.add(tfDienCu, 1, 1);
        form.add(new Label("Số điện mới:"), 2, 1);
        form.add(tfDienMoi, 3, 1);
        form.add(new Label("Số nước cũ:"), 0, 2);
        form.add(tfNuocCu, 1, 2);
        form.add(new Label("Số nước mới:"), 2, 2);
        form.add(tfNuocMoi, 3, 2);

        return form;
    }

    private HBox createButtons() {
        HBox buttons = new HBox(10);

        Button btnAdd = new Button("Tạo hóa đơn");
        Button btnThanhToan = new Button("Thanh toán");
        Button btnClear = new Button("Làm mới");

        btnAdd.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white;");
        btnThanhToan.setStyle("-fx-background-color: #3498db; -fx-text-fill: white;");
        btnClear.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white;");

        btnAdd.setOnAction(e -> addHoaDon());
        btnThanhToan.setOnAction(e -> thanhToan());
        btnClear.setOnAction(e -> clearForm());

        buttons.getChildren().addAll(btnAdd, btnThanhToan, btnClear);

        return buttons;
    }

    private void loadData() {
        data.clear();
        data.addAll(DatabaseManager.getAllHoaDon());
    }

    private void addHoaDon() {
        if (cbPhong.getValue() == null) {
            showAlert("Lỗi", "Vui lòng chọn phòng!");
            return;
        }

        HoaDon hd = new HoaDon();
        hd.setMaPhong(cbPhong.getValue().getMaPhong());
        hd.setThangNam(dpThangNam.getValue());
        hd.setChiSoDienCu(Integer.parseInt(tfDienCu.getText().isEmpty() ? "0" : tfDienCu.getText()));
        hd.setChiSoDienMoi(Integer.parseInt(tfDienMoi.getText().isEmpty() ? "0" : tfDienMoi.getText()));
        hd.setChiSoNuocCu(Integer.parseInt(tfNuocCu.getText().isEmpty() ? "0" : tfNuocCu.getText()));
        hd.setChiSoNuocMoi(Integer.parseInt(tfNuocMoi.getText().isEmpty() ? "0" : tfNuocMoi.getText()));
        hd.setTienPhong(cbPhong.getValue().getGiaThue());

        if (DatabaseManager.insertHoaDon(hd)) {
            showAlert("Thành công", "Tạo hóa đơn thành công!");
            loadData();
            clearForm();
        } else {
            showAlert("Lỗi", "Tạo hóa đơn thất bại!");
        }
    }

    private void thanhToan() {
        HoaDon selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Lỗi", "Vui lòng chọn hóa đơn cần thanh toán!");
            return;
        }

        if ("Đã thanh toán".equals(selected.getTrangThaiThanhToan())) {
            showAlert("Lỗi", "Hóa đơn này đã được thanh toán!");
            return;
        }

        // Choose payment method
        ChoiceDialog<String> dialog = new ChoiceDialog<>("Tiền mặt", "Tiền mặt", "Chuyển khoản");
        dialog.setTitle("Thanh toán");
        dialog.setHeaderText("Chọn hình thức thanh toán");
        dialog.setContentText("Hình thức:");

        dialog.showAndWait().ifPresent(hinhThuc -> {
            if (DatabaseManager.updateHoaDonThanhToan(selected.getMaHoaDon(), hinhThuc)) {
                showAlert("Thành công", "Thanh toán thành công!");
                loadData();
            } else {
                showAlert("Lỗi", "Thanh toán thất bại!");
            }
        });
    }

    private void clearForm() {
        cbPhong.setValue(null);
        dpThangNam.setValue(LocalDate.now().withDayOfMonth(1));
        tfDienCu.clear();
        tfDienMoi.clear();
        tfNuocCu.clear();
        tfNuocMoi.clear();
        table.getSelectionModel().clearSelection();
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
