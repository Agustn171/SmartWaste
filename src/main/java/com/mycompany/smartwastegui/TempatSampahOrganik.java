package com.mycompany.smartwastegui;

public class TempatSampahOrganik extends TempatSampah implements DapatDidaurUlang {
    private String metodePengomposan;

    public TempatSampahOrganik(String idLokasi, int kapasitasMax, int volumeTerisi, String metodePengomposan) throws Exception {
        super(idLokasi, kapasitasMax, volumeTerisi);
        if (metodePengomposan == null || metodePengomposan.trim().isEmpty()) {
            throw new Exception("Metode pengomposan tidak boleh kosong!");
        }
        this.metodePengomposan = metodePengomposan;
    }

    public String getMetodePengomposan() {
        return metodePengomposan;
    }

    @Override
    public String getInfoTeks() {
        return "[ORGANIK]   " + super.getInfoTeks() + " | Kompos: " + metodePengomposan;
    }

    @Override
    public void tampilkanInfo() {
        System.out.print("[KATEGORI: ORGANIK]   ");
        super.tampilkanInfo();
        System.out.printf("   - Metode Kompos : %s%n", metodePengomposan);
    }

    @Override
    public void aksiPengangkutan() {
        System.out.println("-> Info Pengangkutan: Sampah organik diangkut setiap hari ke rumah kompos.");
    }

    @Override
    public void hitungBiayaPengelolaan() {
        int biaya = volumeTerisi * 500;
        System.out.println("-> Biaya Pengelolaan Organik: Rp " + biaya);
    }

    @Override
    public void prosesDaurUlang() {
        System.out.println("-> [Daur Ulang] Diolah menjadi pupuk kompos metode " + metodePengomposan + ".");
    }
}