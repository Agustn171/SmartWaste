package com.mycompany.smartwastegui;

import java.net.URL;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class SmartWaste extends Application {

    private final PusatPengelolaan pusat = new PusatPengelolaan("SmartWaste");

    @Override
    public void start(Stage stage) {
        pusat.muatDataDariFile();

        // WindowEvent saat tombol silang (X) diklik
        stage.setOnCloseRequest(event -> {
            boolean yakinKeluar = DialogHelper.tampilkanKonfirmasi(
                    "Konfirmasi Keluar",
                    "Tutup Aplikasi SmartWaste",
                    "Apakah Anda yakin ingin menutup aplikasi? Pastikan data sudah disimpan."
            );
            if (!yakinKeluar) {
                event.consume(); // Membatalkan penutupan jendela
            }
        });

        tampilkanHalamanLogin(stage);
    }

    // Scene 1: Halaman Login (Java Programmatic)
    private void tampilkanHalamanLogin(Stage stage) {
        Label lblJudul = new Label("SMART WASTE MANAGEMENT");
        lblJudul.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #14532d;");

        Label lblSub = new Label("Silakan login untuk masuk ke Dashboard");
        lblSub.setStyle("-fx-font-size: 12px; -fx-text-fill: #475569;");

        TextField tfUsername = new TextField();
        tfUsername.setPromptText("Username (default: admin)");
        tfUsername.setMaxWidth(260);

        PasswordField pfPassword = new PasswordField();
        pfPassword.setPromptText("Password (default: 1234)");
        pfPassword.setMaxWidth(260);

        Label lblError = new Label("");
        lblError.setStyle("-fx-text-fill: #dc2626; -fx-font-size: 11px;");
        lblError.setWrapText(true);

        Button btnLogin = new Button("Login");
        btnLogin.setPrefWidth(260);
        btnLogin.setStyle("-fx-background-color: #16a34a; -fx-text-fill: white; -fx-font-weight: bold;");

        Label lblInfo = new Label("Akun demo: admin / 1234");
        lblInfo.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748b;");

        Runnable prosesLogin = () -> {
            lblError.setText("");
            tfUsername.setStyle("");
            pfPassword.setStyle("");

            String user = tfUsername.getText().trim();
            String pass = pfPassword.getText().trim();

            if (user.isEmpty() || pass.isEmpty()) {
                if (user.isEmpty()) {
                    tfUsername.setStyle("-fx-border-color: #dc2626;");
                }
                if (pass.isEmpty()) {
                    pfPassword.setStyle("-fx-border-color: #dc2626;");
                }
                lblError.setText("Username dan password wajib diisi.");
                DialogHelper.tampilkanAlert(
                        AlertType.WARNING,
                        "Validasi Gagal",
                        "Data Login Belum Lengkap",
                        "Username dan password wajib diisi sebelum login."
                );
                return;
            }

            if (pass.length() < 4) {
                pfPassword.setStyle("-fx-border-color: #dc2626;");
                lblError.setText("Password minimal terdiri dari 4 karakter.");
                return;
            }

            if (user.equals("admin") && pass.equals("1234")) {
                tampilkanDashboard(stage, user);
            } else {
                lblError.setText("Username atau password salah.");
                DialogHelper.tampilkanAlert(
                        AlertType.ERROR,
                        "Login Gagal",
                        "Kredensial Tidak Sesuai",
                        "Periksa kembali username dan password Anda (default: admin / 1234)."
                );
            }
        };

        btnLogin.setOnAction(event -> prosesLogin.run());
        tfUsername.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                pfPassword.requestFocus();
            }
        });
        pfPassword.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                prosesLogin.run();
            }
        });

        VBox root = new VBox(10, lblJudul, lblSub, tfUsername, pfPassword, lblError, btnLogin, lblInfo);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));
        root.setStyle("-fx-background-color: #f8fafc;");

        Scene scene = new Scene(root, 440, 340);
        stage.setTitle("Login - SmartWaste");
        stage.setScene(scene);
        stage.centerOnScreen();
        stage.show();
    }

    // Scene 2: Memuat DashboardView.fxml + Controller
    private void tampilkanDashboard(Stage stage, String namaPetugas) {
        try {
            URL fxmlUrl = getClass().getResource("/com/mycompany/smartwastegui/DashboardView.fxml");
            if (fxmlUrl == null) {
                throw new IllegalStateException(
                        "File DashboardView.fxml tidak ditemukan di src/main/resources/com/mycompany/smartwastegui/"
                );
            }

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent root = loader.load();

            DashboardController controller = loader.getController();
            controller.initData(pusat, namaPetugas, () -> tampilkanHalamanLogin(stage));

            Scene scene = new Scene(root, 960, 660);

            // Pintasan keyboard Ctrl+S untuk menyimpan data
            scene.setOnKeyPressed(event -> {
                if (event.isControlDown() && event.getCode() == KeyCode.S) {
                    controller.handleSimpanData();
                }
            });

            stage.setTitle("SmartWaste Dashboard (FXML)");
            stage.setScene(scene);
            stage.centerOnScreen();
            stage.show();

        } catch (Exception e) {
            DialogHelper.tampilkanAlert(
                    AlertType.ERROR,
                    "Gagal Memuat FXML",
                    "DashboardView.fxml tidak dapat dibuka",
                    e.getMessage()
            );
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}