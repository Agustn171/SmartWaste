package com.mycompany.smartwastegui;

import java.io.FileWriter;
import java.io.IOException;

public class TransaksiPengangkutan {
    public static void prosesAngkut(Petugas petugas, TempatSampah unit) {
        System.out.println("\n===== STRUK TRANSAKSI PENGANGKUTAN =====");
        System.out.println("Petugas : " + petugas.getNamaPetugas() + " (" + petugas.getIdPetugas() + ")");
        System.out.println("Unit    : " + unit.getIdLokasi() + " (" + unit.getVolumeTerisi() + "/" + unit.getKapasitasMax() + " L)");
        System.out.println("Status  : Berhasil dicatat di sistem.");

        unit.aksiPengangkutan();
        unit.hitungBiayaPengelolaan();

        if (unit instanceof DapatDidaurUlang) {
            ((DapatDidaurUlang) unit).prosesDaurUlang();
        }
        System.out.println("========================================");

        // FILE I/O (WRITE): Mencatat riwayat pengangkutan ke file teks (append = true)
        try (FileWriter pipaTulis = new FileWriter("log_pengangkutan.txt", true)) {
            String log = "Petugas: " + petugas.getNamaPetugas() + " (" + petugas.getIdPetugas()
                    + ") | Unit: " + unit.getIdLokasi()
                    + " | Volume: " + unit.getVolumeTerisi() + "/" + unit.getKapasitasMax() + " L\n";
            pipaTulis.write(log);
        } catch (IOException e) {
            System.out.println("Peringatan: Gagal menulis log pengangkutan ke file. " + e.getMessage());
        }
    }
}