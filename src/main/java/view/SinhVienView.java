package view;

import database.DatabaseManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import model.SinhVien;

import java.util.Collection;

public class SinhVienView {

    private TableView<SinhVien> table = new TableView<>();
    private ObservableList<SinhVien> data = FXCollections.observableArrayList();

    private TextField tfMSSV = new TextField();
    private TextField tfHo = new TextField();
    private TextField tfTenDem = new TextField();
    private TextField tfTen = new TextField();
    private ComboBox<String> cbGioiTinh = new ComboBox<>();
    private TextField tfQueQuan = new TextField();
    private ComboBox<String> cbDienUuTien = new ComboBox<>();

    public Parent getView() {
        VBox layout = new VBox(15);
        layout.setPadding(new Insets(20));

        Label title = new Label("QUẢN LÝ SINH VIÊN");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        // Search box
        HBox searchBox = new HBox(10);
        searchBox.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        TextField tfSearch = new TextField();
        tfSearch.setPromptText("Nhập MSSV để tìm kiếm...");
        Button btnSearch = new Button("Tìm kiếm");
        btnSearch.setOnAction(e -> {
            String mssv = tfSearch.getText().trim();
            if (mssv.isEmpty()) {
                loadData();
            } else {
                SinhVien sv = DatabaseManager.getSinhVienByMSSV(mssv);
                data.clear();
                if (sv != null) {
                    data.add(sv);
                }
            }
        });
        searchBox.getChildren().addAll(new Label("Tìm kiếm:"), tfSearch, btnSearch);

        setupTable();
        GridPane form = createForm();
        HBox buttons = createButtons();

        layout.getChildren().addAll(title, searchBox, table, form, buttons);

        loadData();

        return layout;
    }

    private void setupTable() {
        TableColumn<SinhVien, String> colMSSV = new TableColumn<>("MSSV");
        colMSSV.setCellValueFactory(new PropertyValueFactory<>("mssv"));

        TableColumn<SinhVien, String> colHo = new TableColumn<>("Họ");
        colHo.setCellValueFactory(new PropertyValueFactory<>("ho"));

        TableColumn<SinhVien, String> colTenDem = new TableColumn<>("Tên đệm");
        colTenDem.setCellValueFactory(new PropertyValueFactory<>("tenDem"));

        TableColumn<SinhVien, String> colTen = new TableColumn<>("Tên");
        colTen.setCellValueFactory(new PropertyValueFactory<>("ten"));

        TableColumn<SinhVien, String> colGioiTinh = new TableColumn<>("Giới tính");
        colGioiTinh.setCellValueFactory(new PropertyValueFactory<>("gioiTinh"));

        TableColumn<SinhVien, String> colQueQuan = new TableColumn<>("Quê quán");
        colQueQuan.setCellValueFactory(new PropertyValueFactory<>("queQuan"));

        TableColumn<SinhVien, String> colDienUuTien = new TableColumn<>("Diện ưu tiên");
        colDienUuTien.setCellValueFactory(new PropertyValueFactory<>("dienUuTien"));

        TableColumn<SinhVien, String> colPhong = new TableColumn<>("Phòng");
        colPhong.setCellValueFactory(new PropertyValueFactory<>("maPhong"));
        colPhong.setStyle("-fx-alignment: CENTER; -fx-text-fill: blue; -fx-font-weight: bold;");

        TableColumn<SinhVien, String> colToa = new TableColumn<>("Tòa");
        colToa.setCellValueFactory(new PropertyValueFactory<>("tenToa"));


        table.getColumns().addAll(colMSSV, colHo, colTenDem, colTen, colPhong, colToa, colGioiTinh, colQueQuan, colDienUuTien);
        table.setItems(data);
        table.setPrefHeight(300);

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                tfMSSV.setText(newSel.getMssv());
                tfHo.setText(newSel.getHo());
                tfTenDem.setText(newSel.getTenDem());
                tfTen.setText(newSel.getTen());
                cbGioiTinh.setValue(newSel.getGioiTinh());
                tfQueQuan.setText(newSel.getQueQuan());
                cbDienUuTien.setValue(newSel.getDienUuTien());
                tfMSSV.setDisable(true);
            }
        });
    }

    private GridPane createForm() {
        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.setPadding(new Insets(10));

        cbGioiTinh.getItems().addAll("Nam", "Nữ");
        cbDienUuTien.getItems().addAll(null, "Con thương binh", "Vùng sâu vùng xa", "Hộ nghèo", "Mồ côi");

        form.add(new Label("MSSV:"), 0, 0);
        form.add(tfMSSV, 1, 0);
        form.add(new Label("Họ:"), 2, 0);
        form.add(tfHo, 3, 0);
        form.add(new Label("Tên đệm:"), 0, 1);
        form.add(tfTenDem, 1, 1);
        form.add(new Label("Tên:"), 2, 1);
        form.add(tfTen, 3, 1);
        form.add(new Label("Giới tính:"), 0, 2);
        form.add(cbGioiTinh, 1, 2);
        form.add(new Label("Quê quán:"), 2, 2);
        form.add(tfQueQuan, 3, 2);
        form.add(new Label("Diện ưu tiên:"), 0, 3);
        form.add(cbDienUuTien, 1, 3);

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

        btnAdd.setOnAction(e -> addSinhVien());
        btnUpdate.setOnAction(e -> updateSinhVien());
        btnDelete.setOnAction(e -> deleteSinhVien());
        btnClear.setOnAction(e -> clearForm());

        buttons.getChildren().addAll(btnAdd, btnUpdate, btnDelete, btnClear);

        return buttons;
    }

    private void loadData() {
        data.clear();
        data.addAll((Collection<? extends SinhVien>) DatabaseManager.getAllSinhVien());

    }

    private void addSinhVien() {
        if (tfMSSV.getText().isEmpty() || tfHo.getText().isEmpty() || tfTen.getText().isEmpty()) {
            showAlert("Lỗi", "Vui lòng nhập đầy đủ thông tin!");
            return;
        }

        SinhVien sv = new SinhVien();
        sv.setMssv(tfMSSV.getText().trim());
        sv.setHo(tfHo.getText().trim());
        sv.setTenDem(tfTenDem.getText().trim());
        sv.setTen(tfTen.getText().trim());
        sv.setGioiTinh(cbGioiTinh.getValue());
        sv.setQueQuan(tfQueQuan.getText().trim());
        sv.setDienUuTien(cbDienUuTien.getValue());

        if (DatabaseManager.insertSinhVien(sv)) {
            showAlert("Thành công", "Thêm sinh viên thành công!");
            loadData();
            clearForm();
        } else {
            showAlert("Lỗi", "Thêm sinh viên thất bại!");
        }
    }

    private void updateSinhVien() {
        SinhVien selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Lỗi", "Vui lòng chọn sinh viên cần cập nhật!");
            return;
        }

        selected.setHo(tfHo.getText().trim());
        selected.setTenDem(tfTenDem.getText().trim());
        selected.setTen(tfTen.getText().trim());
        selected.setGioiTinh(cbGioiTinh.getValue());
        selected.setQueQuan(tfQueQuan.getText().trim());
        selected.setDienUuTien(cbDienUuTien.getValue());

        if (DatabaseManager.updateSinhVien(selected)) {
            showAlert("Thành công", "Cập nhật sinh viên thành công!");
            loadData();
            clearForm();
        } else {
            showAlert("Lỗi", "Cập nhật sinh viên thất bại!");
        }
    }

    private void deleteSinhVien() {
        SinhVien selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Lỗi", "Vui lòng chọn sinh viên cần xóa!");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Xác nhận");
        confirm.setContentText("Bạn có chắc muốn xóa sinh viên " + selected.getMssv() + "?");

        if (confirm.showAndWait().get() == ButtonType.OK) {
            if (DatabaseManager.deleteSinhVien(selected.getMssv())) {
                showAlert("Thành công", "Xóa sinh viên thành công!");
                loadData();
                clearForm();
            } else {
                showAlert("Lỗi", "Xóa sinh viên thất bại! Có thể sinh viên còn hợp đồng.");
            }
        }
    }

    private void clearForm() {
        tfMSSV.clear();
        tfHo.clear();
        tfTenDem.clear();
        tfTen.clear();
        cbGioiTinh.setValue(null);
        tfQueQuan.clear();
        cbDienUuTien.setValue(null);
        tfMSSV.setDisable(false);
        table.getSelectionModel().clearSelection();
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
