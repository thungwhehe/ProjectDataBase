package view;

import database.DatabaseManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import model.ToaNha;

public class ToaNhaView {

    private TableView<ToaNha> table = new TableView<>();
    private ObservableList<ToaNha> data = FXCollections.observableArrayList();

    private TextField tfMaToa = new TextField();
    private TextField tfTenToa = new TextField();
    private TextField tfSoTang = new TextField();
    private ComboBox<String> cbLoaiToa = new ComboBox<>();

    public Parent getView() {
        VBox layout = new VBox(15);
        layout.setPadding(new Insets(20));

        // Title
        Label title = new Label("QUẢN LÝ TÒA NHÀ");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        // Table
        setupTable();

        // Form
        GridPane form = createForm();

        // Buttons
        HBox buttons = createButtons();

        layout.getChildren().addAll(title, table, form, buttons);

        loadData();

        return layout;
    }

    private void setupTable() {
        TableColumn<ToaNha, String> colMaToa = new TableColumn<>("Mã tòa");
        colMaToa.setCellValueFactory(new PropertyValueFactory<>("maToa"));
        colMaToa.setPrefWidth(100);

        TableColumn<ToaNha, String> colTenToa = new TableColumn<>("Tên tòa");
        colTenToa.setCellValueFactory(new PropertyValueFactory<>("tenToa"));
        colTenToa.setPrefWidth(150);

        TableColumn<ToaNha, Integer> colSoTang = new TableColumn<>("Số tầng");
        colSoTang.setCellValueFactory(new PropertyValueFactory<>("soTang"));
        colSoTang.setPrefWidth(80);

        TableColumn<ToaNha, Integer> colSoPhong = new TableColumn<>("Số phòng");
        colSoPhong.setCellValueFactory(new PropertyValueFactory<>("soPhong"));
        colSoPhong.setPrefWidth(80);

        TableColumn<ToaNha, String> colLoaiToa = new TableColumn<>("Loại tòa");
        colLoaiToa.setCellValueFactory(new PropertyValueFactory<>("loaiToa"));
        colLoaiToa.setPrefWidth(100);

        table.getColumns().addAll(colMaToa, colTenToa, colSoTang, colSoPhong, colLoaiToa);
        table.setItems(data);
        table.setPrefHeight(300);

        // Selection listener
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                tfMaToa.setText(newSel.getMaToa());
                tfTenToa.setText(newSel.getTenToa());
                tfSoTang.setText(String.valueOf(newSel.getSoTang()));
                cbLoaiToa.setValue(newSel.getLoaiToa());
                tfMaToa.setDisable(true);
            }
        });
    }

    private GridPane createForm() {
        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.setPadding(new Insets(10));

        cbLoaiToa.getItems().addAll("Nam", "Nữ", "Chưa xác định");

        form.add(new Label("Mã tòa:"), 0, 0);
        form.add(tfMaToa, 1, 0);
        form.add(new Label("Tên tòa:"), 2, 0);
        form.add(tfTenToa, 3, 0);
        form.add(new Label("Số tầng:"), 0, 1);
        form.add(tfSoTang, 1, 1);
        form.add(new Label("Loại tòa:"), 2, 1);
        form.add(cbLoaiToa, 3, 1);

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

        btnAdd.setOnAction(e -> addToaNha());
        btnUpdate.setOnAction(e -> updateToaNha());
        btnDelete.setOnAction(e -> deleteToaNha());
        btnClear.setOnAction(e -> clearForm());

        buttons.getChildren().addAll(btnAdd, btnUpdate, btnDelete, btnClear);

        return buttons;
    }

    private void loadData() {
        data.clear();
        data.addAll(DatabaseManager.getAllToaNha());
    }

    private void addToaNha() {
        if (tfMaToa.getText().isEmpty() || tfTenToa.getText().isEmpty()) {
            showAlert("Lỗi", "Vui lòng nhập đầy đủ thông tin!");
            return;
        }

        ToaNha t = new ToaNha();
        t.setMaToa(tfMaToa.getText().trim());
        t.setTenToa(tfTenToa.getText().trim());
        t.setSoTang(Integer.parseInt(tfSoTang.getText().trim()));
        t.setLoaiToa(cbLoaiToa.getValue());

        if (DatabaseManager.insertToaNha(t)) {
            showAlert("Thành công", "Thêm tòa nhà thành công!");
            loadData();
            clearForm();
        } else {
            showAlert("Lỗi", "Thêm tòa nhà thất bại!");
        }
    }

    private void updateToaNha() {
        ToaNha selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Lỗi", "Vui lòng chọn tòa nhà cần cập nhật!");
            return;
        }

        selected.setTenToa(tfTenToa.getText().trim());
        selected.setSoTang(Integer.parseInt(tfSoTang.getText().trim()));
        selected.setLoaiToa(cbLoaiToa.getValue());

        if (DatabaseManager.updateToaNha(selected)) {
            showAlert("Thành công", "Cập nhật tòa nhà thành công!");
            loadData();
            clearForm();
        } else {
            showAlert("Lỗi", "Cập nhật tòa nhà thất bại!");
        }
    }

    private void deleteToaNha() {
        ToaNha selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Lỗi", "Vui lòng chọn tòa nhà cần xóa!");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Xác nhận");
        confirm.setContentText("Bạn có chắc muốn xóa tòa nhà " + selected.getMaToa() + "?");

        if (confirm.showAndWait().get() == ButtonType.OK) {
            if (DatabaseManager.deleteToaNha(selected.getMaToa())) {
                showAlert("Thành công", "Xóa tòa nhà thành công!");
                loadData();
                clearForm();
            } else {
                showAlert("Lỗi", "Xóa tòa nhà thất bại! Có thể tòa nhà còn phòng.");
            }
        }
    }

    private void clearForm() {
        tfMaToa.clear();
        tfTenToa.clear();
        tfSoTang.clear();
        cbLoaiToa.setValue(null);
        tfMaToa.setDisable(false);
        table.getSelectionModel().clearSelection();
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
