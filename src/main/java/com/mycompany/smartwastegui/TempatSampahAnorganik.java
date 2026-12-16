package com.mycompany.smartwastegui;

public class TempatSampahAnorganik extends TempatSampah implements DapatDidaurUlang {
    private String jenisMaterial;

    public TempatSampahAnorganik(String idLokasi, int kapasitasMax, int volumeTerisi, String jenisMaterial) throws Exception {
        super(idLokasi, kapasitasMax, volumeTerisi);
        if (jenisMaterial == null || jenisMaterial.trim().isEmpty()) {
            throw new Exception("Jenis material anorganik tidak boleh kosong!");
        }
        this.jenisMaterial = jenisMaterial;
    }

    public String getJenisMaterial() {
        return jenisMaterial;
    }

    @Override
    public String getInfoTeks() {
        return "[ANORGANIK] " + super.getInfoTeks() + " | Material: " + jenisMaterial;
    }

    @Override
    public void tampilkanInfo() {
        System.out.print("[KATEGORI: ANORGANIK] ");
        super.tampilkanInfo();
        System.out.printf("   - Jenis Material: %s%n", jenisMaterial);
    }

    @Override
    public void aksiPengangkutan() {
        System.out.println("-> Info Pengangkutan: Sampah anorganik dikirim ke bank sampah / TPS3R.");
    }

    @Override
    public void hitungBiayaPengelolaan() {
        int biaya = volumeTerisi * 300;
        System.out.println("-> Biaya Pengelolaan Anorganik: Rp " + biaya);
    }

    @Override
    public void prosesDaurUlang() {
        System.out.println("-> [Daur Ulang] Material " + jenisMaterial + " dipilah dan dicacah untuk daur ulang.");
    }
}