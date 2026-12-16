package com.mycompany.smartwastegui;

public class TempatSampahB3 extends TempatSampah {
    private String kodeProtokolB3;

    public TempatSampahB3(String idLokasi, int kapasitasMax, int volumeTerisi, String kodeProtokolB3) throws Exception {
        super(idLokasi, kapasitasMax, volumeTerisi);
        if (kodeProtokolB3 == null || kodeProtokolB3.trim().isEmpty()) {
            throw new Exception("Kode protokol limbah B3 tidak boleh kosong!");
        }
        this.kodeProtokolB3 = kodeProtokolB3;
    }

    public String getKodeProtokolB3() {
        return kodeProtokolB3;
    }

    @Override
    public String getInfoTeks() {
        return "[LIMBAH B3] " + super.getInfoTeks() + " | Protokol: " + kodeProtokolB3;
    }

    @Override
    public void tampilkanInfo() {
        System.out.print("[KATEGORI: LIMBAH B3] ");
        super.tampilkanInfo();
        System.out.printf("   - Kode Protokol : %s%n", kodeProtokolB3);
    }

    @Override
    public void aksiPengangkutan() {
        System.out.println("-> Info Pengangkutan: Limbah B3 wajib diangkut armada khusus berizin!");
    }

    @Override
    public void hitungBiayaPengelolaan() {
        int biaya = volumeTerisi * 1500;
        System.out.println("-> Biaya Pengelolaan Limbah B3: Rp " + biaya);
    }
}