package view;

import database.DatabaseManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import model.Phong;
import model.ToaNha;

import java.math.BigDecimal;

public class PhongView {

    private TableView<Phong> table = new TableView<>();
    private ObservableList<Phong> data = FXCollections.observableArrayList();

    private TextField tfMaPhong = new TextField();
    private ComboBox<ToaNha> cbToa = new ComboBox<>();
    private TextField tfSoTang = new TextField();
    private ComboBox<String> cbLoaiPhong = new ComboBox<>();
    private TextField tfSoGiuong = new TextField();
    private TextField tfGiaThue = new TextField();
    private ComboBox<String> cbTinhTrang = new ComboBox<>();

    public Parent getView() {
        VBox layout = new VBox(15);
        layout.setPadding(new Insets(20));

        Label title = new Label("QUẢN LÝ PHÒNG");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        // Filter by building
        HBox filterBox = new HBox(10);
        filterBox.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        ComboBox<ToaNha> cbFilterToa = new ComboBox<>();
        cbFilterToa.getItems().add(null); // Option for all
        cbFilterToa.getItems().addAll(DatabaseManager.getAllToaNha());
        cbFilterToa.setPromptText("Lọc theo tòa nhà");
        cbFilterToa.setOnAction(e -> {
            ToaNha selected = cbFilterToa.getValue();
            if (selected == null) {
                loadAllData();
            } else {
                data.clear();
                data.addAll(DatabaseManager.getPhongByToa(selected.getMaToa()));
            }
        });
        filterBox.getChildren().addAll(new Label("Lọc theo tòa:"), cbFilterToa);

        setupTable();
        GridPane form = createForm();
        HBox buttons = createButtons();

        layout.getChildren().addAll(title, filterBox, table, form, buttons);

        loadAllData();

        return layout;
    }

    private void setupTable() {
        TableColumn<Phong, String> colMaPhong = new TableColumn<>("Mã phòng");
        colMaPhong.setCellValueFactory(new PropertyValueFactory<>("maPhong"));

        TableColumn<Phong, String> colMaToa = new TableColumn<>("Mã tòa");
        colMaToa.setCellValueFactory(new PropertyValueFactory<>("maToa"));

        TableColumn<Phong, Integer> colSoTang = new TableColumn<>("Tầng");
        colSoTang.setCellValueFactory(new PropertyValueFactory<>("soTang"));

        TableColumn<Phong, String> colLoai = new TableColumn<>("Loại phòng");
        colLoai.setCellValueFactory(new PropertyValueFactory<>("loaiPhong"));

        TableColumn<Phong, Integer> colGiuongMax = new TableColumn<>("Giường tối đa");
        colGiuongMax.setCellValueFactory(new PropertyValueFactory<>("soGiuongToiDa"));

        TableColumn<Phong, Integer> colGiuongHT = new TableColumn<>("Giường hiện tại");
        colGiuongHT.setCellValueFactory(new PropertyValueFactory<>("soGiuongHienTai"));

        TableColumn<Phong, BigDecimal> colGia = new TableColumn<>("Giá thuê");
        colGia.setCellValueFactory(new PropertyValueFactory<>("giaThue"));

        TableColumn<Phong, String> colTinhTrang = new TableColumn<>("Tình trạng");
        colTinhTrang.setCellValueFactory(new PropertyValueFactory<>("tinhTrang"));

        table.getColumns().addAll(colMaPhong, colMaToa, colSoTang, colLoai,
                colGiuongMax, colGiuongHT, colGia, colTinhTrang);
        table.setItems(data);
        table.setPrefHeight(300);

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                tfMaPhong.setText(newSel.getMaPhong());
                for (ToaNha t : cbToa.getItems()) {
                    if (t != null && t.getMaToa().equals(newSel.getMaToa())) {
                        cbToa.setValue(t);
                        break;
                    }
                }
                tfSoTang.setText(String.valueOf(newSel.getSoTang()));
                cbLoaiPhong.setValue(newSel.getLoaiPhong());
                tfSoGiuong.setText(String.valueOf(newSel.getSoGiuongToiDa()));
                tfGiaThue.setText(newSel.getGiaThue().toString());
                cbTinhTrang.setValue(newSel.getTinhTrang());
                tfMaPhong.setDisable(true);
            }
        });
    }

    private GridPane createForm() {
        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.setPadding(new Insets(10));

        cbToa.getItems().addAll(DatabaseManager.getAllToaNha());
        cbLoaiPhong.getItems().addAll("Nam", "Nữ", null);
        cbTinhTrang.getItems().addAll("Còn trống", "Đầy", "Bảo trì");

        form.add(new Label("Mã phòng:"), 0, 0);
        form.add(tfMaPhong, 1, 0);
        form.add(new Label("Tòa nhà:"), 2, 0);
        form.add(cbToa, 3, 0);
        form.add(new Label("Số tầng:"), 0, 1);
        form.add(tfSoTang, 1, 1);
        form.add(new Label("Loại phòng:"), 2, 1);
        form.add(cbLoaiPhong, 3, 1);
        form.add(new Label("Số giường tối đa:"), 0, 2);
        form.add(tfSoGiuong, 1, 2);
        form.add(new Label("Giá thuê:"), 2, 2);
        form.add(tfGiaThue, 3, 2);
        form.add(new Label("Tình trạng:"), 0, 3);
        form.add(cbTinhTrang, 1, 3);

        return form;
    }

    private HBox createButtons() {
        HBox buttons = new HBox(10);

        Button btnAdd = new Button("Thêm mới");
        Button btnUpdate = new Button("Cập nhật");
        Button btnDelete = new Button("Xóa");
        Button btnClear = new Button("Làm mới");

        btnAdd.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white;");
        btnUpdate.setStyle("-fx-background-color: #3498db; -fx-text-fill: white;");
        btnDelete.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
        btnClear.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white;");

        btnAdd.setOnAction(e -> addPhong());
        btnUpdate.setOnAction(e -> updatePhong());
        btnDelete.setOnAction(e -> deletePhong());
        btnClear.setOnAction(e -> clearForm());

        buttons.getChildren().addAll(btnAdd, btnUpdate, btnDelete, btnClear);

        return buttons;
    }

    private void loadAllData() {
        data.clear();
        data.addAll(DatabaseManager.getAllPhong());
    }

    private void addPhong() {
        if (tfMaPhong.getText().isEmpty() || cbToa.getValue() == null) {
            showAlert("Lỗi", "Vui lòng nhập đầy đủ thông tin!");
            return;
        }

        Phong p = new Phong();
        p.setMaPhong(tfMaPhong.getText().trim());
        p.setMaToa(cbToa.getValue().getMaToa());
        p.setSoTang(Integer.parseInt(tfSoTang.getText().trim()));
        p.setLoaiPhong(cbLoaiPhong.getValue());
        p.setSoGiuongToiDa(Integer.parseInt(tfSoGiuong.getText().trim()));
        p.setGiaThue(new BigDecimal(tfGiaThue.getText().trim()));

        if (DatabaseManager.insertPhong(p)) {
            // Create beds for the room
            for (int i = 1; i <= p.getSoGiuongToiDa(); i++) {
                model.Giuong g = new model.Giuong();
                g.setMaGiuong(p.getMaPhong() + "-G" + i);
                g.setMaPhong(p.getMaPhong());
                g.setTrangThai("Trống");
                DatabaseManager.insertGiuong(g);
            }

            showAlert("Thành công", "Thêm phòng thành công!");
            loadAllData();
            clearForm();
        } else {
            showAlert("Lỗi", "Thêm phòng thất bại!");
        }
    }

    private void updatePhong() {
        Phong selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Lỗi", "Vui lòng chọn phòng cần cập nhật!");
            return;
        }

        selected.setMaToa(cbToa.getValue().getMaToa());
        selected.setSoTang(Integer.parseInt(tfSoTang.getText().trim()));
        selected.setLoaiPhong(cbLoaiPhong.getValue());
        selected.setSoGiuongToiDa(Integer.parseInt(tfSoGiuong.getText().trim()));
        selected.setGiaThue(new BigDecimal(tfGiaThue.getText().trim()));
        selected.setTinhTrang(cbTinhTrang.getValue());

        if (DatabaseManager.updatePhong(selected)) {
            showAlert("Thành công", "Cập nhật phòng thành công!");
            loadAllData();
            clearForm();
        } else {
            showAlert("Lỗi", "Cập nhật phòng thất bại!");
        }
    }

    private void deletePhong() {
        Phong selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Lỗi", "Vui lòng chọn phòng cần xóa!");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Xác nhận");
        confirm.setContentText("Bạn có chắc muốn xóa phòng " + selected.getMaPhong() + "?");

        if (confirm.showAndWait().get() == ButtonType.OK) {
            if (DatabaseManager.deletePhong(selected.getMaPhong())) {
                showAlert("Thành công", "Xóa phòng thành công!");
                loadAllData();
                clearForm();
            } else {
                showAlert("Lỗi", "Xóa phòng thất bại! Có thể phòng còn sinh viên.");
            }
        }
    }

    private void clearForm() {
        tfMaPhong.clear();
        cbToa.setValue(null);
        tfSoTang.clear();
        cbLoaiPhong.setValue(null);
        tfSoGiuong.clear();
        tfGiaThue.clear();
        cbTinhTrang.setValue(null);
        tfMaPhong.setDisable(false);
        table.getSelectionModel().clearSelection();
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
