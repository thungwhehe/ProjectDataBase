package view;

import database.DatabaseManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import model.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class HopDongView {

    private TableView<HopDong> table = new TableView<>();
    private ObservableList<HopDong> data = FXCollections.observableArrayList();

    private TextField tfMSSV = new TextField();
    private ComboBox<Phong> cbPhong = new ComboBox<>();
    private ComboBox<Giuong> cbGiuong = new ComboBox<>();
    private DatePicker dpNgayBatDau = new DatePicker();
    private DatePicker dpNgayKetThuc = new DatePicker();
    private TextField tfTienCoc = new TextField();

    public Parent getView() {
        VBox layout = new VBox(15);
        layout.setPadding(new Insets(20));

        Label title = new Label("QUẢN LÝ HỢP ĐỒNG");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        setupTable();
        GridPane form = createForm();
        HBox buttons = createButtons();

        layout.getChildren().addAll(title, table, form, buttons);

        loadData();

        return layout;
    }

    private void setupTable() {
        TableColumn<HopDong, Integer> colMaHD = new TableColumn<>("Mã HĐ");
        colMaHD.setCellValueFactory(new PropertyValueFactory<>("maHopDong"));

        TableColumn<HopDong, String> colMSSV = new TableColumn<>("MSSV");
        colMSSV.setCellValueFactory(new PropertyValueFactory<>("mssv"));

        TableColumn<HopDong, String> colGiuong = new TableColumn<>("Mã giường");
        colGiuong.setCellValueFactory(new PropertyValueFactory<>("maGiuong"));

        TableColumn<HopDong, LocalDate> colNgayBD = new TableColumn<>("Ngày bắt đầu");
        colNgayBD.setCellValueFactory(new PropertyValueFactory<>("ngayBatDau"));

        TableColumn<HopDong, LocalDate> colNgayKT = new TableColumn<>("Ngày kết thúc");
        colNgayKT.setCellValueFactory(new PropertyValueFactory<>("ngayKetThuc"));

        TableColumn<HopDong, BigDecimal> colTienCoc = new TableColumn<>("Tiền cọc");
        colTienCoc.setCellValueFactory(new PropertyValueFactory<>("tienCoc"));

        TableColumn<HopDong, String> colTrangThai = new TableColumn<>("Trạng thái");
        colTrangThai.setCellValueFactory(new PropertyValueFactory<>("trangThai"));

        table.getColumns().addAll(colMaHD, colMSSV, colGiuong, colNgayBD, colNgayKT, colTienCoc, colTrangThai);
        table.setItems(data);
        table.setPrefHeight(300);
    }

    private GridPane createForm() {
        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.setPadding(new Insets(10));

        // Load rooms
        cbPhong.getItems().addAll(DatabaseManager.getAllPhong());
        cbPhong.setOnAction(e -> {
            Phong selected = cbPhong.getValue();
            if (selected != null) {
                cbGiuong.getItems().clear();
                List<Giuong> giuongTrong = DatabaseManager.getGiuongTrong(selected.getMaPhong());
                cbGiuong.getItems().addAll(giuongTrong);
            }
        });

        dpNgayBatDau.setValue(LocalDate.now());

        form.add(new Label("MSSV:"), 0, 0);
        form.add(tfMSSV, 1, 0);
        form.add(new Label("Phòng:"), 2, 0);
        form.add(cbPhong, 3, 0);
        form.add(new Label("Giường:"), 0, 1);
        form.add(cbGiuong, 1, 1);
        form.add(new Label("Ngày bắt đầu:"), 2, 1);
        form.add(dpNgayBatDau, 3, 1);
        form.add(new Label("Ngày kết thúc:"), 0, 2);
        form.add(dpNgayKetThuc, 1, 2);
        form.add(new Label("Tiền cọc:"), 2, 2);
        form.add(tfTienCoc, 3, 2);

        return form;
    }

    private HBox createButtons() {
        HBox buttons = new HBox(10);

        Button btnAdd = new Button("Tạo hợp đồng");
        Button btnThanhLy = new Button("Thanh lý");
        Button btnChuyenPhong = new Button("Chuyển phòng");
        Button btnClear = new Button("Làm mới");

        btnAdd.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white;");
        btnThanhLy.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
        btnChuyenPhong.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white;");
        btnClear.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white;");

        btnAdd.setOnAction(e -> addHopDong());
        btnThanhLy.setOnAction(e -> thanhLyHopDong());
        btnChuyenPhong.setOnAction(e -> chuyenPhong());
        btnClear.setOnAction(e -> clearForm());

        buttons.getChildren().addAll(btnAdd, btnThanhLy, btnChuyenPhong, btnClear);

        return buttons;
    }

    private void loadData() {
        data.clear();
        data.addAll(DatabaseManager.getAllHopDong());
    }

    private void addHopDong() {
        if (tfMSSV.getText().isEmpty() || cbGiuong.getValue() == null) {
            showAlert("Lỗi", "Vui lòng nhập đầy đủ thông tin!");
            return;
        }

        // Check gender compatibility
        SinhVien sv = DatabaseManager.getSinhVienByMSSV(tfMSSV.getText().trim());
        if (sv == null) {
            showAlert("Lỗi", "Không tìm thấy sinh viên với MSSV này!");
            return;
        }

        Phong phong = cbPhong.getValue();
        if (phong.getLoaiPhong() != null && !phong.getLoaiPhong().equals(sv.getGioiTinh())) {
            showAlert("Lỗi", "Sinh viên " + sv.getGioiTinh() + " không thể ở phòng " + phong.getLoaiPhong() + "!");
            return;
        }

        HopDong hd = new HopDong();
        hd.setMssv(tfMSSV.getText().trim());
        hd.setMaGiuong(cbGiuong.getValue().getMaGiuong());
        hd.setNgayBatDau(dpNgayBatDau.getValue());
        hd.setNgayKetThuc(dpNgayKetThuc.getValue());
        hd.setTienCoc(new BigDecimal(tfTienCoc.getText().isEmpty() ? "0" : tfTienCoc.getText().trim()));
        hd.setTrangThai("Đang ở");

        if (DatabaseManager.insertHopDong(hd)) {
            showAlert("Thành công", "Tạo hợp đồng thành công!");
            loadData();
            clearForm();
        } else {
            showAlert("Lỗi", "Tạo hợp đồng thất bại!");
        }
    }

    private void thanhLyHopDong() {
        HopDong selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Lỗi", "Vui lòng chọn hợp đồng cần thanh lý!");
            return;
        }

        if (!"Đang ở".equals(selected.getTrangThai())) {
            showAlert("Lỗi", "Hợp đồng này đã được thanh lý!");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Xác nhận");
        confirm.setContentText("Bạn có chắc muốn thanh lý hợp đồng số " + selected.getMaHopDong() + "?");

        if (confirm.showAndWait().get() == ButtonType.OK) {
            if (DatabaseManager.updateHopDongTrangThai(selected.getMaHopDong(), "Đã thanh lý")) {
                showAlert("Thành công", "Thanh lý hợp đồng thành công!");
                loadData();
            } else {
                showAlert("Lỗi", "Thanh lý hợp đồng thất bại!");
            }
        }
    }

    private void chuyenPhong() {
        // Dialog to get new room
        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("Chuyển phòng");
        dialog.setHeaderText("Chọn phòng và giường mới");

        ButtonType okButtonType = new ButtonType("Chuyển", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(okButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField mssvField = new TextField();
        mssvField.setPromptText("MSSV");
        ComboBox<Phong> phongCombo = new ComboBox<>();
        phongCombo.getItems().addAll(DatabaseManager.getAllPhong());
        ComboBox<Giuong> giuongCombo = new ComboBox<>();

        phongCombo.setOnAction(e -> {
            Phong selected = phongCombo.getValue();
            if (selected != null) {
                giuongCombo.getItems().clear();
                giuongCombo.getItems().addAll(DatabaseManager.getGiuongTrong(selected.getMaPhong()));
            }
        });

        grid.add(new Label("MSSV:"), 0, 0);
        grid.add(mssvField, 1, 0);
        grid.add(new Label("Phòng mới:"), 0, 1);
        grid.add(phongCombo, 1, 1);
        grid.add(new Label("Giường mới:"), 0, 2);
        grid.add(giuongCombo, 1, 2);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == okButtonType) {
                return mssvField.getText() + "," + giuongCombo.getValue().getMaGiuong();
            }
            return null;
        });

        dialog.showAndWait().ifPresent(result -> {
            String[] parts = result.split(",");
            if (DatabaseManager.chuyenPhong(parts[0], parts[1])) {
                showAlert("Thành công", "Chuyển phòng thành công!");
                loadData();
            } else {
                showAlert("Lỗi", "Chuyển phòng thất bại!");
            }
        });
    }

    private void clearForm() {
        tfMSSV.clear();
        cbPhong.setValue(null);
        cbGiuong.setValue(null);
        cbGiuong.getItems().clear();
        dpNgayBatDau.setValue(LocalDate.now());
        dpNgayKetThuc.setValue(null);
        tfTienCoc.clear();
        table.getSelectionModel().clearSelection();
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
