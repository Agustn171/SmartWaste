package com.mycompany.smartwastegui;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class SmartWaste extends Application {

    private PusatPengelolaan pusatSmartWaste;

    private Stage primaryStage;
    private Scene sceneLogin;
    private Scene sceneDashboard;

    private Label lblPetugasAktif;
    private Label lblStatistik;
    private Label lblStatusBar;
    private TextArea taDaftarUnit;
    private TextField tfCari;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;

        pusatSmartWaste = new PusatPengelolaan("Smart Waste Center Unila");
        pusatSmartWaste.bukaPusat();
        pusatSmartWaste.muatDataDariFile();

        if (pusatSmartWaste.getJumlahUnit() == 0) {
            try {
                pusatSmartWaste.tambahUnit(new TempatSampahOrganik("BIN-ORG-01", 100, 45, "Aerobik"));
                pusatSmartWaste.tambahUnit(new TempatSampahAnorganik("BIN-ANO-01", 120, 100, "Plastik PET"));
                pusatSmartWaste.tambahUnit(new TempatSampahB3("BIN-B3-01", 50, 20, "B3-MEDIS-01"));
                pusatSmartWaste.tambahUnit(new TempatSampahOrganik("BIN-ORG-02", 80, 30, "Takakura"));
            } catch (Exception e) {
                System.out.println("Gagal inisialisasi data awal: " + e.getMessage());
            }

            pusatSmartWaste.tambahPetugas(new Petugas("PTG-01", "Budi Santoso"));
            pusatSmartWaste.tambahPetugas(new Petugas("PTG-02", "Siti Aminah"));
            pusatSmartWaste.tambahPetugas(new Petugas("PTG-03", "Andi Pratama"));
        }

        sceneLogin = buatSceneLogin();
        sceneDashboard = buatSceneDashboard();

        primaryStage.setTitle("Smart Waste System - Login Petugas");
        primaryStage.setScene(sceneLogin);
        primaryStage.setResizable(false);
        primaryStage.setMinWidth(430);
        primaryStage.setMinHeight(330);
        primaryStage.centerOnScreen();

        primaryStage.setOnCloseRequest(event -> {
            pusatSmartWaste.simpanDataKeFile();
            System.out.println("Aplikasi ditutup. Data otomatis tersimpan.");
        });

        primaryStage.show();
    }

    private Scene buatSceneLogin() {
        VBox rootLogin = new VBox(15);
        rootLogin.setPadding(new Insets(25));
        rootLogin.setAlignment(Pos.CENTER);
        rootLogin.setStyle("-fx-background-color: #f0fdf4;");

        Label lblJudul = new Label("SMART WASTE SYSTEM UNILA");
        lblJudul.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #166534;");
        Label lblSubjudul = new Label("Silakan login menggunakan akun petugas (admin / 1234)");
        lblSubjudul.setStyle("-fx-font-size: 12px; -fx-text-fill: #4b5563;");

        GridPane gridForm = new GridPane();
        gridForm.setHgap(10);
        gridForm.setVgap(10);
        gridForm.setAlignment(Pos.CENTER);

        Label lblUser = new Label("Username:");
        TextField tfUsername = new TextField();
        tfUsername.setPromptText("Masukkan username...");
        tfUsername.setPrefWidth(210);

        Label lblPass = new Label("Password:");
        PasswordField pfPassword = new PasswordField();
        pfPassword.setPromptText("Masukkan password...");
        pfPassword.setPrefWidth(210);

        gridForm.add(lblUser, 0, 0);
        gridForm.add(tfUsername, 1, 0);
        gridForm.add(lblPass, 0, 1);
        gridForm.add(pfPassword, 1, 1);

        Label lblInfoLogin = new Label("Tips: Tekan Enter untuk masuk, atau ESC untuk reset form.");
        lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #6b7280;");

        Button btnLogin = new Button("Masuk");
        btnLogin.setStyle("-fx-background-color: #16a34a; -fx-text-fill: white; -fx-font-weight: bold;");
        btnLogin.setPrefWidth(100);

        Button btnReset = new Button("Reset");
        btnReset.setStyle("-fx-background-color: #e2e8f0; -fx-text-fill: #1e293b;");
        btnReset.setPrefWidth(100);

        HBox boxTombol = new HBox(10, btnLogin, btnReset);
        boxTombol.setAlignment(Pos.CENTER);

        rootLogin.getChildren().addAll(lblJudul, lblSubjudul, gridForm, boxTombol, lblInfoLogin);
        Scene scene = new Scene(rootLogin, 430, 330);

        Runnable aksiLogin = () -> {
            String user = tfUsername.getText().trim();
            String pass = pfPassword.getText();

            if (user.equalsIgnoreCase("admin") && pass.equals("1234")) {
                lblPetugasAktif.setText("Petugas: " + user);
                perbaruiTampilanUnit();
                lblStatusBar.setText("Berhasil login sebagai " + user + ".");

                primaryStage.setTitle("Smart Waste System - Dashboard Utama");
                primaryStage.setScene(sceneDashboard);
                primaryStage.setResizable(true);
                primaryStage.setMinWidth(880);
                primaryStage.setMinHeight(560);
                primaryStage.centerOnScreen();

                tfUsername.clear();
                pfPassword.clear();
                lblInfoLogin.setText("Tips: Tekan Enter untuk masuk, atau ESC untuk reset form.");
                lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #6b7280;");
            } else {
                lblInfoLogin.setText("Login gagal! Gunakan username 'admin' dan password '1234'.");
                lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #dc2626;");
            }
        };

        btnLogin.setOnAction(event -> aksiLogin.run());
        pfPassword.setOnAction(event -> aksiLogin.run());
        btnReset.setOnAction(event -> {
            tfUsername.clear();
            pfPassword.clear();
            lblInfoLogin.setText("Form login telah dibersihkan.");
            lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #6b7280;");
        });

        btnLogin.setOnMouseEntered(event ->
                btnLogin.setStyle("-fx-background-color: #15803d; -fx-text-fill: white; -fx-font-weight: bold;"));
        btnLogin.setOnMouseExited(event ->
                btnLogin.setStyle("-fx-background-color: #16a34a; -fx-text-fill: white; -fx-font-weight: bold;"));

        scene.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                tfUsername.clear();
                pfPassword.clear();
                lblInfoLogin.setText("Shortcut [ESC] ditekan: Form direset.");
                lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #0284c7;");
            }
        });

        return scene;
    }

    private Scene buatSceneDashboard() {
        BorderPane rootDashboard = new BorderPane();

        HBox navbar = new HBox(15);
        navbar.setPadding(new Insets(12, 20, 12, 20));
        navbar.setAlignment(Pos.CENTER_LEFT);
        navbar.setStyle("-fx-background-color: #166534;");

        Label lblAppTitle = new Label("SMART WASTE MANAGEMENT - DASHBOARD");
        lblAppTitle.setStyle("-fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        lblPetugasAktif = new Label("Petugas: -");
        lblPetugasAktif.setStyle("-fx-text-fill: #dcfce7; -fx-font-size: 13px;");

        Button btnLogout = new Button("Logout");
        btnLogout.setStyle("-fx-background-color: #ef4444; -fx-text-fill: white; -fx-font-weight: bold;");

        navbar.getChildren().addAll(lblAppTitle, spacer, lblPetugasAktif, btnLogout);
        rootDashboard.setTop(navbar);

        VBox sidebar = new VBox(12);
        sidebar.setPadding(new Insets(15));
        sidebar.setPrefWidth(220);
        sidebar.setStyle("-fx-background-color: #f0fdf4; -fx-border-color: #bbf7d0; -fx-border-width: 0 1 0 0;");

        Label lblMenu = new Label("PANEL KONTROL");
        lblMenu.setStyle("-fx-font-weight: bold; -fx-text-fill: #166534;");

        lblStatistik = new Label();
        lblStatistik.setWrapText(true);
        lblStatistik.setStyle("-fx-font-size: 12px; -fx-text-fill: #1e293b;");

        Button btnSimpanFile = new Button("Simpan Data (.dat)");
        btnSimpanFile.setMaxWidth(Double.MAX_VALUE);

        Button btnRefresh = new Button("Muat Ulang Daftar");
        btnRefresh.setMaxWidth(Double.MAX_VALUE);

        Label lblHintMouse = new Label("Tip: Klik ganda area daftar unit untuk refresh cepat.");
        lblHintMouse.setWrapText(true);
        lblHintMouse.setStyle("-fx-font-size: 11px; -fx-text-fill: #4b5563;");

        sidebar.getChildren().addAll(lblMenu, lblStatistik, btnSimpanFile, btnRefresh, lblHintMouse);
        rootDashboard.setLeft(sidebar);

        VBox kontenUtama = new VBox(12);
        kontenUtama.setPadding(new Insets(15));

        Label lblFormHeader = new Label("Registrasi Unit Tempat Sampah Baru");
        lblFormHeader.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #166534;");

        GridPane gridUnit = new GridPane();
        gridUnit.setHgap(10);
        gridUnit.setVgap(8);

        ComboBox<String> cbJenis = new ComboBox<>();
        cbJenis.getItems().addAll("Organik", "Anorganik", "Limbah B3");
        cbJenis.setValue("Organik");
        cbJenis.setPrefWidth(230);

        TextField tfIdLokasi = new TextField();
        tfIdLokasi.setPromptText("Contoh: BIN-ORG-03");
        tfIdLokasi.setPrefWidth(230);

        TextField tfKapasitas = new TextField();
        tfKapasitas.setPromptText("Contoh: 100");

        TextField tfVolume = new TextField();
        tfVolume.setPromptText("Contoh: 40");

        Label lblKhusus = new Label("Metode Kompos:");
        TextField tfKhusus = new TextField();
        tfKhusus.setPromptText("Contoh: Aerobik / Takakura");

        Button btnTambah = new Button("Tambah Unit");
        btnTambah.setStyle("-fx-background-color: #16a34a; -fx-text-fill: white; -fx-font-weight: bold;");

        gridUnit.add(new Label("Kategori Unit:"), 0, 0);
        gridUnit.add(cbJenis, 1, 0);
        gridUnit.add(new Label("ID Lokasi:"), 0, 1);
        gridUnit.add(tfIdLokasi, 1, 1);
        gridUnit.add(new Label("Kapasitas Max (L):"), 0, 2);
        gridUnit.add(tfKapasitas, 1, 2);
        gridUnit.add(new Label("Volume Terisi (L):"), 0, 3);
        gridUnit.add(tfVolume, 1, 3);
        gridUnit.add(lblKhusus, 0, 4);
        gridUnit.add(tfKhusus, 1, 4);
        gridUnit.add(btnTambah, 1, 5);

        HBox barCari = new HBox(10);
        barCari.setAlignment(Pos.CENTER_LEFT);
        tfCari = new TextField();
        tfCari.setPromptText("Ketik ID Lokasi atau kategori untuk Live Search...");
        HBox.setHgrow(tfCari, Priority.ALWAYS);
        barCari.getChildren().addAll(new Label("Cari Unit:"), tfCari);

        taDaftarUnit = new TextArea();
        taDaftarUnit.setEditable(false);
        taDaftarUnit.setPrefRowCount(8);
        taDaftarUnit.setStyle("-fx-font-family: 'Monospaced'; -fx-font-size: 12px;");
        VBox.setVgrow(taDaftarUnit, Priority.ALWAYS);

        kontenUtama.getChildren().addAll(lblFormHeader, gridUnit, barCari, taDaftarUnit);
        rootDashboard.setCenter(kontenUtama);

        HBox statusBar = new HBox();
        statusBar.setPadding(new Insets(8, 15, 8, 15));
        statusBar.setStyle("-fx-background-color: #f1f5f9; -fx-border-color: #cbd5e1; -fx-border-width: 1 0 0 0;");
        lblStatusBar = new Label("Siap digunakan.");
        lblStatusBar.setStyle("-fx-font-size: 12px; -fx-text-fill: #334155;");
        statusBar.getChildren().add(lblStatusBar);
        rootDashboard.setBottom(statusBar);

        cbJenis.setOnAction(event -> {
            String jenis = cbJenis.getValue();
            if ("Organik".equals(jenis)) {
                lblKhusus.setText("Metode Kompos:");
                tfKhusus.setPromptText("Contoh: Aerobik / Takakura");
            } else if ("Anorganik".equals(jenis)) {
                lblKhusus.setText("Jenis Material:");
                tfKhusus.setPromptText("Contoh: Plastik PET / Logam");
            } else {
                lblKhusus.setText("Kode Protokol B3:");
                tfKhusus.setPromptText("Contoh: B3-KIMIA-02");
            }
        });

        btnTambah.setOnAction(event -> {
            try {
                String jenis = cbJenis.getValue();
                String idLokasi = tfIdLokasi.getText().trim();
                int kapasitas = Integer.parseInt(tfKapasitas.getText().trim());
                int volume = Integer.parseInt(tfVolume.getText().trim());
                String khusus = tfKhusus.getText().trim();

                if (idLokasi.isEmpty() || khusus.isEmpty()) {
                    lblStatusBar.setText("Gagal: Semua kolom wajib diisi!");
                    return;
                }

                if ("Organik".equals(jenis)) {
                    pusatSmartWaste.tambahUnit(new TempatSampahOrganik(idLokasi, kapasitas, volume, khusus));
                } else if ("Anorganik".equals(jenis)) {
                    pusatSmartWaste.tambahUnit(new TempatSampahAnorganik(idLokasi, kapasitas, volume, khusus));
                } else {
                    pusatSmartWaste.tambahUnit(new TempatSampahB3(idLokasi, kapasitas, volume, khusus));
                }

                tfIdLokasi.clear();
                tfKapasitas.clear();
                tfVolume.clear();
                tfKhusus.clear();
                perbaruiTampilanUnit();
                lblStatusBar.setText("Sukses: Unit \"" + idLokasi + "\" berhasil ditambahkan.");
            } catch (NumberFormatException e) {
                lblStatusBar.setText("Error: Kapasitas Max dan Volume Terisi harus berupa angka!");
            } catch (Exception e) {
                lblStatusBar.setText("Error: " + e.getMessage());
            }
        });

        btnSimpanFile.setOnAction(event -> {
            pusatSmartWaste.simpanDataKeFile();
            lblStatusBar.setText("Data unit & petugas berhasil disimpan ke data_smartwaste.dat.");
        });

        btnRefresh.setOnAction(event -> {
            tfCari.clear();
            perbaruiTampilanUnit();
            lblStatusBar.setText("Daftar unit berhasil dimuat ulang.");
        });

        btnLogout.setOnAction(event -> {
            pusatSmartWaste.simpanDataKeFile();
            primaryStage.setTitle("Smart Waste System - Login Petugas");
            primaryStage.setScene(sceneLogin);
            primaryStage.setResizable(false);
            primaryStage.setMinWidth(430);
            primaryStage.setMinHeight(330);
            primaryStage.setWidth(430);
            primaryStage.setHeight(340);
            primaryStage.centerOnScreen();
        });

        tfCari.setOnKeyReleased(event -> {
            String kataKunci = tfCari.getText();
            taDaftarUnit.setText(pusatSmartWaste.cariUnitLiveTeks(kataKunci));
            lblStatusBar.setText("Filter pencarian aktif: \"" + kataKunci + "\"");
        });

        btnTambah.setOnMouseEntered(event -> {
            btnTambah.setStyle("-fx-background-color: #15803d; -fx-text-fill: white; -fx-font-weight: bold;");
            lblStatusBar.setText("Klik untuk menambahkan unit tempat sampah baru ke sistem.");
        });
        btnTambah.setOnMouseExited(event ->
                btnTambah.setStyle("-fx-background-color: #16a34a; -fx-text-fill: white; -fx-font-weight: bold;"));

        taDaftarUnit.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                tfCari.clear();
                perbaruiTampilanUnit();
                lblStatusBar.setText("Double-click terdeteksi: Daftar unit disegarkan.");
            }
        });

        return new Scene(rootDashboard, 880, 560);
    }

    private void perbaruiTampilanUnit() {
        taDaftarUnit.setText(pusatSmartWaste.getSemuaUnitTeks());
        lblStatistik.setText(
                "Pusat: " + pusatSmartWaste.getNamaPusat() + "\n\n"
                + "Total Unit    : " + pusatSmartWaste.getJumlahUnit() + "\n"
                + "Total Petugas : " + pusatSmartWaste.getJumlahPetugas()
        );
    }

    public static void main(String[] args) {
        launch(args);
    }
}