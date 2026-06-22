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
import model.ThietBi;

public class ThietBiView {

    private TableView<ThietBi> table = new TableView<>();
    private ObservableList<ThietBi> data = FXCollections.observableArrayList();

    private ComboBox<Phong> cbPhong = new ComboBox<>();
    private TextField tfTenThietBi = new TextField();
    private ComboBox<String> cbTinhTrang = new ComboBox<>();

    private ThietBi selectedThietBi = null;

    public Parent getView() {
        VBox layout = new VBox(15);
        layout.setPadding(new Insets(20));

        Label title = new Label("QUẢN LÝ THIẾT BỊ");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        // Filter
        HBox filterBox = new HBox(10);
        ComboBox<Phong> cbFilterPhong = new ComboBox<>();
        cbFilterPhong.getItems().addAll(DatabaseManager.getAllPhong());
        cbFilterPhong.setPromptText("Chọn phòng để xem thiết bị");
        cbFilterPhong.setOnAction(e -> {
            Phong selected = cbFilterPhong.getValue();
            if (selected != null) {
                data.clear();
                data.addAll(DatabaseManager.getThietBiByPhong(selected.getMaPhong()));
            }
        });
        filterBox.getChildren().addAll(new Label("Phòng:"), cbFilterPhong);

        setupTable();
        GridPane form = createForm();
        HBox buttons = createButtons();

        layout.getChildren().addAll(title, filterBox, table, form, buttons);

        return layout;
    }

    private void setupTable() {
        TableColumn<ThietBi, Integer> colMa = new TableColumn<>("Mã TB");
        colMa.setCellValueFactory(new PropertyValueFactory<>("maThietBi"));

        TableColumn<ThietBi, String> colPhong = new TableColumn<>("Phòng");
        colPhong.setCellValueFactory(new PropertyValueFactory<>("maPhong"));

        TableColumn<ThietBi, String> colTen = new TableColumn<>("Tên thiết bị");
        colTen.setCellValueFactory(new PropertyValueFactory<>("tenThietBi"));
        colTen.setPrefWidth(200);

        TableColumn<ThietBi, String> colTinhTrang = new TableColumn<>("Tình trạng");
        colTinhTrang.setCellValueFactory(new PropertyValueFactory<>("tinhTrang"));

        table.getColumns().addAll(colMa, colPhong, colTen, colTinhTrang);
        table.setItems(data);
        table.setPrefHeight(300);

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                selectedThietBi = newSel;
                for (Phong p : cbPhong.getItems()) {
                    if (p.getMaPhong().equals(newSel.getMaPhong())) {
                        cbPhong.setValue(p);
                        break;
                    }
                }
                tfTenThietBi.setText(newSel.getTenThietBi());
                cbTinhTrang.setValue(newSel.getTinhTrang());
            }
        });
    }

    private GridPane createForm() {
        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.setPadding(new Insets(10));

        cbPhong.getItems().addAll(DatabaseManager.getAllPhong());
        cbTinhTrang.getItems().addAll("Tốt", "Hỏng", "Đang sửa");

        form.add(new Label("Phòng:"), 0, 0);
        form.add(cbPhong, 1, 0);
        form.add(new Label("Tên thiết bị:"), 0, 1);
        form.add(tfTenThietBi, 1, 1);
        form.add(new Label("Tình trạng:"), 0, 2);
        form.add(cbTinhTrang, 1, 2);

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

        btnAdd.setOnAction(e -> addThietBi());
        btnUpdate.setOnAction(e -> updateThietBi());
        btnDelete.setOnAction(e -> deleteThietBi());
        btnClear.setOnAction(e -> clearForm());

        buttons.getChildren().addAll(btnAdd, btnUpdate, btnDelete, btnClear);

        return buttons;
    }

    private void addThietBi() {
        if (cbPhong.getValue() == null || tfTenThietBi.getText().isEmpty()) {
            showAlert("Lỗi", "Vui lòng nhập đầy đủ thông tin!");
            return;
        }

        ThietBi tb = new ThietBi();
        tb.setMaPhong(cbPhong.getValue().getMaPhong());
        tb.setTenThietBi(tfTenThietBi.getText().trim());
        tb.setTinhTrang(cbTinhTrang.getValue() != null ? cbTinhTrang.getValue() : "Tốt");

        if (DatabaseManager.insertThietBi(tb)) {
            showAlert("Thành công", "Thêm thiết bị thành công!");
            // Reload data for selected room
            data.clear();
            data.addAll(DatabaseManager.getThietBiByPhong(cbPhong.getValue().getMaPhong()));
            clearForm();
        } else {
            showAlert("Lỗi", "Thêm thiết bị thất bại!");
        }
    }

    private void updateThietBi() {
        if (selectedThietBi == null) {
            showAlert("Lỗi", "Vui lòng chọn thiết bị cần cập nhật!");
            return;
        }

        selectedThietBi.setTenThietBi(tfTenThietBi.getText().trim());
        selectedThietBi.setTinhTrang(cbTinhTrang.getValue());

        if (DatabaseManager.updateThietBi(selectedThietBi)) {
            showAlert("Thành công", "Cập nhật thiết bị thành công!");
            data.clear();
            data.addAll(DatabaseManager.getThietBiByPhong(selectedThietBi.getMaPhong()));
            clearForm();
        } else {
            showAlert("Lỗi", "Cập nhật thiết bị thất bại!");
        }
    }

    private void deleteThietBi() {
        if (selectedThietBi == null) {
            showAlert("Lỗi", "Vui lòng chọn thiết bị cần xóa!");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Xác nhận");
        confirm.setContentText("Bạn có chắc muốn xóa thiết bị này?");

        if (confirm.showAndWait().get() == ButtonType.OK) {
            String maPhong = selectedThietBi.getMaPhong();
            if (DatabaseManager.deleteThietBi(selectedThietBi.getMaThietBi())) {
                showAlert("Thành công", "Xóa thiết bị thành công!");
                data.clear();
                data.addAll(DatabaseManager.getThietBiByPhong(maPhong));
                clearForm();
            } else {
                showAlert("Lỗi", "Xóa thiết bị thất bại!");
            }
        }
    }

    private void clearForm() {
        cbPhong.setValue(null);
        tfTenThietBi.clear();
        cbTinhTrang.setValue(null);
        selectedThietBi = null;
        table.getSelectionModel().clearSelection();
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
