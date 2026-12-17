package com.mycompany.smartwastegui;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Scanner;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;

public class DashboardController {

    private PusatPengelolaan pusat;
    private Runnable onLogoutCallback;

    // Menyimpan indeks asli agar ListView tetap akurat saat difilter Live Search
    private final List<Integer> indeksTampil = new ArrayList<>();

    // Penyimpanan metadata tambahan di UI (tanpa merombak class model lama)
    private final List<String> statusUnitList = new ArrayList<>();
    private final List<String> detailTambahanList = new ArrayList<>();
    private final Map<String, String> emailPetugasMap = new HashMap<>();

    // --- KOMPONEN TOP & BOTTOM ---
    @FXML private Label lblJudulSistem;
    @FXML private Label lblPetugasAktif;
    @FXML private Label lblStatusBar;
    @FXML private Label lblStatistik;

    // --- TAB 1: UNIT TEMPAT SAMPAH ---
    @FXML private ToggleGroup tgJenisUnit;
    @FXML private RadioButton rbOrganik;
    @FXML private RadioButton rbAnorganik;
    @FXML private RadioButton rbB3;

    @FXML private TextField tfKodeUnit;
    @FXML private Label lblErrorKode;
    @FXML private TextField tfLokasi;
    @FXML private Label lblErrorLokasi;
    @FXML private ComboBox<String> cbZona;
    @FXML private Label lblErrorZona;
    @FXML private TextField tfKapasitas;
    @FXML private Label lblErrorKapasitas;
    @FXML private DatePicker dpTanggalPasang;
    @FXML private Label lblErrorTanggal;
    @FXML private Label lblKhusus;
    @FXML private TextField tfKhusus;
    @FXML private Label lblErrorKhusus;
    @FXML private TextArea taCatatan;
    @FXML private CheckBox chkAktif;

    @FXML private TextField tfCariUnit;
    @FXML private ListView<String> lvUnit;

    // --- TAB 2: PETUGAS ---
    @FXML private TextField tfIdPetugas;
    @FXML private Label lblErrorIdPetugas;
    @FXML private TextField tfNamaPetugas;
    @FXML private Label lblErrorNamaPetugas;
    @FXML private TextField tfEmailPetugas;
    @FXML private Label lblErrorEmailPetugas;
    @FXML private CheckBox chkSetujuAturan;
    @FXML private Label lblErrorSetuju;
    @FXML private ListView<String> lvPetugas;

    // --- TAB 3: PENGANGKUTAN & LOG ---
    @FXML private TextField tfIdPetugasAngkut;
    @FXML private ComboBox<String> cbPilihUnit;
    @FXML private DatePicker dpTanggalAngkut;
    @FXML private TextArea taLogPengangkutan;

    @FXML
    public void initialize() {
        cbZona.getItems().addAll("Zona A - Akademik", "Zona B - Kantin", "Zona C - Parkir", "Zona D - Taman", "Zona E - Lab");
        dpTanggalPasang.setValue(LocalDate.now());
        dpTanggalAngkut.setValue(LocalDate.now());
        handlePilihJenis(null);
    }

    public void initData(PusatPengelolaan pusat, String namaPetugas, Runnable onLogout) {
        this.pusat = pusat;
        this.onLogoutCallback = onLogout;

        lblJudulSistem.setText("SMART WASTE MANAGEMENT");
        lblPetugasAktif.setText("Petugas: " + namaPetugas);
        refreshSemuaTampilan();
    }

    // =========================================================
    // TAB 1: EVENT HANDLING, VALIDASI, ERROR HANDLING & DIALOG
    // =========================================================

    @FXML
    private void handlePilihJenis(ActionEvent event) {
        if (rbOrganik.isSelected()) {
            lblKhusus.setText("Metode Kompos:");
            tfKhusus.setPromptText("Contoh: Takakura / Komposter Drum");
        } else if (rbAnorganik.isSelected()) {
            lblKhusus.setText("Jenis Material:");
            tfKhusus.setPromptText("Contoh: Plastik / Logam");
        } else {
            lblKhusus.setText("Kode Protokol B3:");
            tfKhusus.setPromptText("Contoh: B3-TINGGI");
        }
        lblErrorKhusus.setText("");
        tfKhusus.setStyle("");
    }

    @FXML
    private void handleAksiUnit(ActionEvent event) {
        Button sumber = (Button) event.getSource();
        if ("btnTambahUnit".equals(sumber.getId())) {
            prosesTambahUnit();
        } else if ("btnResetUnit".equals(sumber.getId())) {
            resetFormUnit();
            lblStatusBar.setText("Form unit dibersihkan.");
        }
    }

    @FXML
    private void handleKeyFormUnit(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            prosesTambahUnit();
        }
    }

    private void prosesTambahUnit() {
        bersihkanErrorUnit();
        boolean isValid = true;

        String kode = tfKodeUnit.getText().trim();
        String lokasi = tfLokasi.getText().trim();
        String zona = cbZona.getValue();
        String teksKapasitas = tfKapasitas.getText().trim();
        LocalDate tanggalPasang = dpTanggalPasang.getValue();
        String teksKhusus = tfKhusus.getText().trim();

        if (kode.isEmpty()) {
            setErrorField(tfKodeUnit, lblErrorKode, "Kode unit wajib diisi.");
            isValid = false;
        } else if (kode.length() < 3) {
            setErrorField(tfKodeUnit, lblErrorKode, "Kode unit minimal 3 karakter.");
            isValid = false;
        }

        if (lokasi.isEmpty()) {
            setErrorField(tfLokasi, lblErrorLokasi, "Lokasi unit wajib diisi.");
            isValid = false;
        }

        if (zona == null) {
            cbZona.setStyle("-fx-border-color: #dc2626;");
            lblErrorZona.setText("Silakan pilih zona.");
            isValid = false;
        }

        if (tanggalPasang == null) {
            dpTanggalPasang.setStyle("-fx-border-color: #dc2626;");
            lblErrorTanggal.setText("Tanggal pasang wajib dipilih.");
            isValid = false;
        } else if (tanggalPasang.isAfter(LocalDate.now())) {
            dpTanggalPasang.setStyle("-fx-border-color: #dc2626;");
            lblErrorTanggal.setText("Tanggal pasang tidak boleh melebihi hari ini.");
            isValid = false;
        }

        if (teksKapasitas.isEmpty()) {
            setErrorField(tfKapasitas, lblErrorKapasitas, "Kapasitas wajib diisi.");
            isValid = false;
        }

        if (teksKhusus.isEmpty()) {
            setErrorField(tfKhusus, lblErrorKhusus, "Kolom ini wajib diisi.");
            isValid = false;
        }

        if (!isValid) {
            DialogHelper.tampilkanAlert(
                    AlertType.WARNING,
                    "Validasi Gagal",
                    "Data Unit Belum Lengkap",
                    "Periksa kembali kolom yang ditandai warna merah."
            );
            return;
        }

        try {
            int kapasitas = Integer.parseInt(teksKapasitas);
            if (kapasitas < 10 || kapasitas > 5000) {
                throw new IllegalArgumentException("Kapasitas harus di antara 10 hingga 5000 liter.");
            }

            TempatSampah unitBaru;
            if (rbOrganik.isSelected()) {
                unitBaru = new TempatSampahOrganik(kode, kapasitas, 0, teksKhusus);
            } else if (rbAnorganik.isSelected()) {
                unitBaru = new TempatSampahAnorganik(kode, kapasitas, 0, teksKhusus);
            } else {
                unitBaru = new TempatSampahB3(kode, kapasitas, 0, teksKhusus);
            }

            pusat.tambahUnit(unitBaru);

            String statusAwal = chkAktif.isSelected() ? "Aktif - Tersedia" : "Nonaktif";
            String catatan = taCatatan.getText().trim().isEmpty() ? "-" : taCatatan.getText().trim();
            int idxBaru = pusat.getJumlahUnit() - 1;
            while (statusUnitList.size() < idxBaru) statusUnitList.add("Aktif - Tersedia");
            while (detailTambahanList.size() < idxBaru) detailTambahanList.add("-");

            statusUnitList.add(statusAwal);
            detailTambahanList.add("Lokasi: " + lokasi + " | Zona: " + zona + " | Pasang: " + tanggalPasang + " | Catatan: " + catatan);

            resetFormUnit();
            refreshSemuaTampilan();

            lblStatusBar.setText("Unit \"" + kode + "\" berhasil ditambahkan.");
            DialogHelper.tampilkanAlert(
                    AlertType.INFORMATION,
                    "Berhasil",
                    "Unit tempat sampah \"" + kode + "\" berhasil ditambahkan."
            );

        } catch (NumberFormatException e) {
            setErrorField(tfKapasitas, lblErrorKapasitas, "Kapasitas harus berupa angka bulat.");
            DialogHelper.tampilkanAlert(
                    AlertType.ERROR,
                    "Kesalahan Tipe Data",
                    "NumberFormatException Terdeteksi",
                    "Kolom Kapasitas hanya boleh diisi angka bulat."
            );
        } catch (IllegalArgumentException e) {
            setErrorField(tfKapasitas, lblErrorKapasitas, e.getMessage());
            DialogHelper.tampilkanAlert(
                    AlertType.ERROR,
                    "Aturan Bisnis Dilanggar",
                    "Nilai Di Luar Rentang",
                    e.getMessage()
            );
        } catch (Exception e) {
            DialogHelper.tampilkanAlert(
                    AlertType.ERROR,
                    "Kesalahan Sistem",
                    "Gagal Menambahkan Unit",
                    e.getMessage()
            );
            e.printStackTrace();
        }
    }

    @FXML
    private void handleLiveSearch(KeyEvent event) {
        muatListUnit(tfCariUnit.getText());
        lblStatusBar.setText("Filter aktif: \"" + tfCariUnit.getText() + "\"");
    }

    @FXML
    private void handleKlikDaftarUnit(MouseEvent event) {
        int idxList = lvUnit.getSelectionModel().getSelectedIndex();
        if (idxList < 0 || idxList >= indeksTampil.size()) return;

        int idxAsli = indeksTampil.get(idxList);
        TempatSampah terpilih = pusat.getDaftarUnit().get(idxAsli);
        String status = (idxAsli < statusUnitList.size()) ? statusUnitList.get(idxAsli) : "Aktif - Tersedia";
        String ekstra = (idxAsli < detailTambahanList.size()) ? detailTambahanList.get(idxAsli) : "-";

        if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2) {
            String detail = terpilih.getInfoTeks() + "\nStatus: " + status + "\n" + ekstra;
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Detail Unit", "Informasi Tempat Sampah", detail);
        } else if (event.getButton() == MouseButton.SECONDARY) {
            lblStatusBar.setText(String.format(
                    "Klik kanan item #%d di koordinat (%.0f, %.0f) — Gunakan tombol di bawah untuk Ubah Status/Hapus.",
                    idxAsli + 1, event.getX(), event.getY()));
        }
    }

    @FXML
    private void handleCariExact(ActionEvent event) {
        Optional<String> hasil = DialogHelper.tampilkanInputTeks(
                "Cari Unit (Exact)",
                "Pencarian Kode Unit",
                "Masukkan kode lengkap tempat sampah:",
                ""
        );

        hasil.ifPresent(kodeCari -> {
            if (kodeCari.trim().isEmpty()) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Input Kosong", "Kode pencarian tidak boleh kosong.");
                return;
            }
            try {
                TempatSampah ditemukan = pusat.cariUnitByKode(kodeCari.trim());
                DialogHelper.tampilkanAlert(
                        AlertType.INFORMATION,
                        "Unit Ditemukan",
                        "Data Ditemukan",
                        ditemukan.getInfoTeks()
                );
            } catch (UnitTidakDitemukanException e) {
                DialogHelper.tampilkanAlert(
                        AlertType.WARNING,
                        "Tidak Ditemukan",
                        "UnitTidakDitemukanException Tertangkap",
                        e.getMessage()
                );
            }
        });
    }

    @FXML
    private void handleUbahStatus(ActionEvent event) {
        try {
            int idxList = lvUnit.getSelectionModel().getSelectedIndex();
            if (idxList < 0) {
                throw new NullPointerException("Pilih terlebih dahulu satu unit pada daftar sebelum mengubah status.");
            }
            int idxAsli = indeksTampil.get(idxList);
            List<String> opsiStatus = List.of("Aktif - Tersedia", "Hampir Penuh", "Penuh", "Dalam Perawatan");
            String defaultStatus = (idxAsli < statusUnitList.size()) ? statusUnitList.get(idxAsli) : opsiStatus.get(0);

            Optional<String> hasil = DialogHelper.tampilkanPilihan(
                    "Ubah Status Unit",
                    "Pembaruan Kondisi Tempat Sampah",
                    "Pilih status terbaru:",
                    defaultStatus,
                    opsiStatus
            );

            hasil.ifPresent(statusBaru -> {
                while (statusUnitList.size() <= idxAsli) statusUnitList.add("Aktif - Tersedia");
                statusUnitList.set(idxAsli, statusBaru);
                refreshSemuaTampilan();
                lblStatusBar.setText("Status unit #" + (idxAsli + 1) + " diubah menjadi: " + statusBaru);
                DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Status Diperbarui", "Status berhasil diubah ke: " + statusBaru);
            });
        } catch (NullPointerException e) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Belum Ada Pilihan", e.getMessage());
        }
    }

    @FXML
    private void handleHapusUnit(ActionEvent event) {
        int idxList = lvUnit.getSelectionModel().getSelectedIndex();
        if (idxList < 0) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Belum Dipilih", "Pilih unit yang ingin dihapus terlebih dahulu.");
            return;
        }

        int idxAsli = indeksTampil.get(idxList);
        boolean setuju = DialogHelper.tampilkanKonfirmasi(
                "Konfirmasi Penghapusan",
                "Hapus Unit Terpilih",
                "Apakah Anda yakin ingin menghapus unit ini secara permanen?"
        );

        if (setuju) {
            pusat.getDaftarUnit().remove(idxAsli);
            if (idxAsli < statusUnitList.size()) statusUnitList.remove(idxAsli);
            if (idxAsli < detailTambahanList.size()) detailTambahanList.remove(idxAsli);
            refreshSemuaTampilan();
            lblStatusBar.setText("Unit berhasil dihapus.");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Terhapus", "Data unit telah dihapus.");
        }
    }

    // =========================================================
    // TAB 2: REGISTRASI PETUGAS (VALIDASI REGEX & UNIK)
    // =========================================================

    @FXML
    private void handleAksiPetugas(ActionEvent event) {
        Button sumber = (Button) event.getSource();
        if ("btnResetPetugas".equals(sumber.getId())) {
            resetFormPetugas();
            return;
        }

        bersihkanErrorPetugas();
        boolean isValid = true;

        String id = tfIdPetugas.getText().trim();
        String nama = tfNamaPetugas.getText().trim();
        String email = tfEmailPetugas.getText().trim();

        if (id.isEmpty()) {
            setErrorField(tfIdPetugas, lblErrorIdPetugas, "ID Petugas wajib diisi.");
            isValid = false;
        } else if (!id.matches("\\d{6}")) {
            setErrorField(tfIdPetugas, lblErrorIdPetugas, "ID Petugas harus tepat 6 digit angka.");
            isValid = false;
        } else if (pusat.isPetugasTerdaftar(id)) {
            setErrorField(tfIdPetugas, lblErrorIdPetugas, "ID " + id + " sudah terdaftar (duplikasi ditolak).");
            isValid = false;
        }

        if (nama.isEmpty()) {
            setErrorField(tfNamaPetugas, lblErrorNamaPetugas, "Nama lengkap wajib diisi.");
            isValid = false;
        } else if (nama.length() < 3) {
            setErrorField(tfNamaPetugas, lblErrorNamaPetugas, "Nama minimal 3 karakter.");
            isValid = false;
        }

        if (!email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            setErrorField(tfEmailPetugas, lblErrorEmailPetugas, "Format email tidak valid (cth: budi@smartwaste.id).");
            isValid = false;
        }

        if (!chkSetujuAturan.isSelected()) {
            lblErrorSetuju.setText("Wajib menyetujui SOP keselamatan pengangkutan.");
            isValid = false;
        }

        if (!isValid) {
            DialogHelper.tampilkanAlert(
                    AlertType.WARNING,
                    "Validasi Petugas Gagal",
                    "Periksa kembali kolom ID, Nama, Email, dan persetujuan SOP."
            );
            return;
        }

        pusat.tambahPetugas(new Petugas(id, nama));
        emailPetugasMap.put(id, email);
        resetFormPetugas();
        refreshSemuaTampilan();
        lblStatusBar.setText("Petugas baru terdaftar: " + nama + " (" + id + ")");
        DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Pendaftaran Sukses", "Petugas " + nama + " berhasil ditambahkan.");
    }

    // =========================================================
    // TAB 3: PENGANGKUTAN & LOG FILE I/O
    // =========================================================

    @FXML
    private void handleProsesAngkut(ActionEvent event) {
        String idPetugas = tfIdPetugasAngkut.getText().trim();
        int idxUnit = cbPilihUnit.getSelectionModel().getSelectedIndex();
        LocalDate tglAngkut = dpTanggalAngkut.getValue();

        if (idPetugas.isEmpty() || idxUnit < 0 || tglAngkut == null) {
            DialogHelper.tampilkanAlert(
                    AlertType.WARNING,
                    "Form Belum Lengkap",
                    "Lengkapi ID petugas, pilihan unit, dan tanggal pengangkutan."
            );
            return;
        }

        Petugas petugas = pusat.getPetugas(idPetugas);
        if (petugas == null) {
            DialogHelper.tampilkanAlert(
                    AlertType.ERROR,
                    "Petugas Tidak Ditemukan",
                    "ID \"" + idPetugas + "\" belum terdaftar. Daftarkan di tab Manajemen Petugas terlebih dahulu."
            );
            return;
        }

        String infoUnit = cbPilihUnit.getSelectionModel().getSelectedItem();
        String ringkasan = "Petugas : " + idPetugas + " (" + petugas.getNamaPetugas() + ")\n"
                + "Unit    : " + infoUnit + "\n"
                + "Tanggal : " + tglAngkut + "\n"
                + "Status  : Pengangkutan berhasil dicatat.";

        try (FileWriter writer = new FileWriter("log_pengangkutan.txt", true)) {
            writer.write("[" + tglAngkut + "] Petugas ID: " + idPetugas + " | Unit: " + infoUnit + "\n");
        } catch (IOException e) {
            ringkasan += "\n[Peringatan Log] Gagal menulis log_pengangkutan.txt: " + e.getMessage();
        }

        taLogPengangkutan.setText(bacaLogPengangkutan());
        lblStatusBar.setText("Transaksi pengangkutan dicatat untuk ID " + idPetugas + ".");
        DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Struk Pengangkutan", "Transaksi Berhasil", ringkasan);
    }

    @FXML
    private void handleMuatLog(ActionEvent event) {
        taLogPengangkutan.setText(bacaLogPengangkutan());
        lblStatusBar.setText("File log_pengangkutan.txt berhasil dimuat ulang.");
    }

    // =========================================================
    // AKSI TOOLBAR TOP (TEXT INPUT DIALOG, SIMPAN, LOGOUT)
    // =========================================================

    @FXML
    private void handleUbahNamaSistem(ActionEvent event) {
        Optional<String> hasil = DialogHelper.tampilkanInputTeks(
                "Ubah Nama Sistem",
                "Pembaruan Judul Dashboard",
                "Masukkan nama sistem baru:",
                lblJudulSistem.getText()
        );

        hasil.ifPresent(namaBaru -> {
            if (namaBaru.trim().length() < 3) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Nama Terlalu Pendek", "Nama sistem minimal 3 karakter.");
            } else {
                lblJudulSistem.setText(namaBaru.trim().toUpperCase());
                lblStatusBar.setText("Nama sistem diubah menjadi: " + namaBaru.trim());
            }
        });
    }

    @FXML
    public void handleSimpanData() {
        pusat.simpanDataKeFile();
        lblStatusBar.setText("Data berhasil disimpan ke data_smartwaste.dat.");
        DialogHelper.tampilkanAlert(
                AlertType.INFORMATION,
                "Penyimpanan Berhasil",
                "Seluruh data telah disimpan ke data_smartwaste.dat."
        );
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        boolean setuju = DialogHelper.tampilkanKonfirmasi(
                "Konfirmasi Logout",
                "Keluar dari Dashboard",
                "Data akan disimpan sebelum kembali ke halaman Login. Lanjutkan?"
        );
        if (setuju && onLogoutCallback != null) {
            pusat.simpanDataKeFile();
            onLogoutCallback.run();
        }
    }

    // =========================================================
    // HELPER INTERNAL UI & FILE LOG
    // =========================================================

    private void refreshSemuaTampilan() {
        muatListUnit(tfCariUnit.getText());

        lvPetugas.getItems().clear();
        for (Petugas p : pusat.getDaftarPetugas()) {
            String email = emailPetugasMap.get(p.getIdPetugas());
            String tampil = p.getIdPetugas() + " | " + p.getNamaPetugas() + (email != null ? " (" + email + ")" : "");
            lvPetugas.getItems().add(tampil);
        }

        cbPilihUnit.getItems().clear();
        for (TempatSampah t : pusat.getDaftarUnit()) {
            cbPilihUnit.getItems().add(t.getInfoTeks());
        }

        taLogPengangkutan.setText(bacaLogPengangkutan());
        lblStatistik.setText("Unit: " + pusat.getJumlahUnit() + " | Petugas: " + pusat.getJumlahPetugas());
    }

    private void muatListUnit(String filter) {
        lvUnit.getItems().clear();
        indeksTampil.clear();

        String kunci = (filter == null) ? "" : filter.trim().toLowerCase();
        List<TempatSampah> semua = pusat.getDaftarUnit();

        for (int i = 0; i < semua.size(); i++) {
            String teks = semua.get(i).getInfoTeks();
            String status = (i < statusUnitList.size()) ? statusUnitList.get(i) : "Aktif - Tersedia";
            if (kunci.isEmpty() || teks.toLowerCase().contains(kunci)) {
                lvUnit.getItems().add((indeksTampil.size() + 1) + ". " + teks + " [" + status + "]");
                indeksTampil.add(i);
            }
        }
    }

    private String bacaLogPengangkutan() {
        File fileLog = new File("log_pengangkutan.txt");
        if (!fileLog.exists()) {
            return "Belum ada catatan pada log_pengangkutan.txt.";
        }
        StringBuilder sb = new StringBuilder();
        try (Scanner reader = new Scanner(fileLog)) {
            while (reader.hasNextLine()) {
                sb.append(reader.nextLine()).append("\n");
            }
        } catch (FileNotFoundException e) {
            return "Gagal membaca file log: " + e.getMessage();
        }
        return sb.toString();
    }

    private void setErrorField(TextField field, Label labelError, String pesan) {
        field.setStyle("-fx-border-color: #dc2626;");
        labelError.setText(pesan);
    }

    private void bersihkanErrorUnit() {
        tfKodeUnit.setStyle("");
        lblErrorKode.setText("");
        tfLokasi.setStyle("");
        lblErrorLokasi.setText("");
        cbZona.setStyle("");
        lblErrorZona.setText("");
        tfKapasitas.setStyle("");
        lblErrorKapasitas.setText("");
        dpTanggalPasang.setStyle("");
        lblErrorTanggal.setText("");
        tfKhusus.setStyle("");
        lblErrorKhusus.setText("");
    }

    private void resetFormUnit() {
        bersihkanErrorUnit();
        tfKodeUnit.clear();
        tfLokasi.clear();
        cbZona.setValue(null);
        tfKapasitas.clear();
        dpTanggalPasang.setValue(LocalDate.now());
        tfKhusus.clear();
        taCatatan.clear();
        chkAktif.setSelected(true);
        rbOrganik.setSelected(true);
        handlePilihJenis(null);
    }

    private void bersihkanErrorPetugas() {
        tfIdPetugas.setStyle("");
        lblErrorIdPetugas.setText("");
        tfNamaPetugas.setStyle("");
        lblErrorNamaPetugas.setText("");
        tfEmailPetugas.setStyle("");
        lblErrorEmailPetugas.setText("");
        lblErrorSetuju.setText("");
    }

    private void resetFormPetugas() {
        bersihkanErrorPetugas();
        tfIdPetugas.clear();
        tfNamaPetugas.clear();
        tfEmailPetugas.clear();
        chkSetujuAturan.setSelected(false);
    }
}