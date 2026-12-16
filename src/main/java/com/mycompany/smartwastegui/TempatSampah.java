package com.mycompany.smartwastegui;

import java.io.Serializable;

public abstract class TempatSampah implements DapatLaporSensor, Serializable {
    private static final long serialVersionUID = 1L;

    protected String idLokasi;
    protected int kapasitasMax;
    protected int volumeTerisi;

    public static int totalUnitBerhasilDibuat = 0;

    public TempatSampah(String idLokasi, int kapasitasMax, int volumeTerisi) throws Exception {
        if (idLokasi == null || idLokasi.trim().isEmpty()) {
            throw new Exception("ID Lokasi tidak boleh kosong!");
        }
        if (kapasitasMax <= 0) {
            throw new Exception("Kapasitas maksimal harus lebih dari 0 liter!");
        }
        if (volumeTerisi < 0 || volumeTerisi > kapasitasMax) {
            throw new Exception("Volume terisi tidak valid (harus antara 0 sampai " + kapasitasMax + " liter)!");
        }
        this.idLokasi = idLokasi;
        this.kapasitasMax = kapasitasMax;
        this.volumeTerisi = volumeTerisi;
        totalUnitBerhasilDibuat++;
    }

    public String getIdLokasi() {
        return this.idLokasi;
    }

    public int getKapasitasMax() {
        return this.kapasitasMax;
    }

    public int getVolumeTerisi() {
        return this.volumeTerisi;
    }

    public String getInfoTeks() {
        double persen = (volumeTerisi * 100.0) / kapasitasMax;
        String status = persen >= 80.0 ? "PENUH" : "NORMAL";
        return String.format("ID: %-10s | Kapasitas: %d/%d L (%.1f%% - %s)",
                this.idLokasi, this.volumeTerisi, this.kapasitasMax, persen, status);
    }

    public void tampilkanInfo() {
        System.out.printf("ID: %-12s | Kapasitas: %d/%d L%n",
                this.idLokasi, this.volumeTerisi, this.kapasitasMax);
    }

    public void aksiPengangkutan() {
        System.out.println("-> Jadwal pengangkutan reguler dikirim ke pusat.");
    }

    @Override
    public void cekStatusSensor() {
        double persen = (volumeTerisi * 100.0) / kapasitasMax;
        String status = persen >= 80.0 ? "PENUH (Segera Angkut!)" : "NORMAL";
        System.out.printf("-> [Sensor IoT] Terisi %.1f%% - Status: %s%n", persen, status);
    }

    public abstract void hitungBiayaPengelolaan();
}