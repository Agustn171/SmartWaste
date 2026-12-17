package com.mycompany.smartwastegui;

import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Scanner;

public class PusatPengelolaan {
    private String namaPusat;
    private FasilitasPengolahan fasilitasUtama;
    private ArrayList<TempatSampah> daftarUnit;
    private HashMap<String, Petugas> dataPetugas;

    public PusatPengelolaan(String namaPusat) {
        this.namaPusat = namaPusat;
        this.fasilitasUtama = new FasilitasPengolahan("Fasilitas Pengolahan Terpadu", 5000);
        this.daftarUnit = new ArrayList<>();
        this.dataPetugas = new HashMap<>();
    }

    public void bukaPusat() {
        System.out.println("\n*** Menginisialisasi sistem " + this.namaPusat + " ***");
        fasilitasUtama.aktifkanFasilitas();
    }

    public void simpanDataKeFile() {
        try {
            FileOutputStream fileKeluar = new FileOutputStream("data_smartwaste.dat");
            ObjectOutputStream mesinPembeku = new ObjectOutputStream(fileKeluar);

            mesinPembeku.writeObject(this.daftarUnit);
            mesinPembeku.writeObject(this.dataPetugas);

            mesinPembeku.close();
            System.out.println("-> [SYSTEM LOG] Seluruh data berhasil disimpan (Serialization) ke dalam Harddisk!");
        } catch (Exception e) {
            System.out.println("-> [SYSTEM ERROR] Gagal menyimpan data: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    public void muatDataDariFile() {
        try {
            File cekFile = new File("data_smartwaste.dat");
            if (!cekFile.exists()) {
                return;
            }

            FileInputStream fileMasuk = new FileInputStream(cekFile);
            ObjectInputStream mesinPembangkit = new ObjectInputStream(fileMasuk);

            this.daftarUnit = (ArrayList<TempatSampah>) mesinPembangkit.readObject();
            this.dataPetugas = (HashMap<String, Petugas>) mesinPembangkit.readObject();

            TempatSampah.totalUnitBerhasilDibuat = this.daftarUnit.size();

            mesinPembangkit.close();
            System.out.println("-> [SYSTEM LOG] Data sistem berhasil dimuat ulang dari penyimpanan.");
        } catch (Exception e) {
            System.out.println("-> [SYSTEM ERROR] Gagal memuat data: " + e.getMessage());
        }
    }

    public void bacaLogPengangkutan() {
        System.out.println("\n--- Riwayat Log Pengangkutan ---");
        try {
            File fileLog = new File("log_pengangkutan.txt");
            if (!fileLog.exists()) {
                System.out.println("Belum ada log pengangkutan sampah.");
                return;
            }
            Scanner mesinBaca = new Scanner(fileLog);
            while (mesinBaca.hasNextLine()) {
                System.out.println(mesinBaca.nextLine());
            }
            mesinBaca.close();
        } catch (FileNotFoundException e) {
            System.out.println("Gagal membuka file log.");
        }
    }

    public void tambahUnit(TempatSampah u) {
        daftarUnit.add(u);
        System.out.println("Sukses! Unit ditambahkan. (Total Unit: " + daftarUnit.size() + ")");
    }

    public void tambahPetugas(Petugas p) {
        dataPetugas.put(p.getIdPetugas(), p);
        System.out.println("Berhasil menambahkan petugas!");
    }

    public void lihatSemuaUnit() {
        if (daftarUnit.isEmpty()) {
            System.out.println("Belum ada unit tempat sampah yang tersimpan.");
            return;
        }
        for (int i = 0; i < daftarUnit.size(); i++) {
            System.out.print((i + 1) + ". ");
            daftarUnit.get(i).tampilkanInfo();
            daftarUnit.get(i).cekStatusSensor();
        }
    }

    public void cariUnit(String idCari) throws UnitTidakDitemukanException {
        System.out.println("Mencari Unit Tempat Sampah dengan ID: " + idCari);
        boolean ditemukan = false;
        for (TempatSampah u : daftarUnit) {
            if (u.getIdLokasi().equalsIgnoreCase(idCari)) {
                u.tampilkanInfo();
                u.cekStatusSensor();
                ditemukan = true;
            }
        }
        if (!ditemukan) {
            throw new UnitTidakDitemukanException("Gagal: Unit dengan ID '" + idCari + "' tidak terdaftar.");
        }
    }

    public void cariPetugas(String idPetugas) {
        if (dataPetugas.containsKey(idPetugas)) {
            System.out.println("Ditemukan! Nama: " + dataPetugas.get(idPetugas).getNamaPetugas());
        } else {
            System.out.println("Petugas dengan ID tersebut tidak terdaftar.");
        }
    }

    public void lihatSemuaPetugas() {
        System.out.println("Total Petugas Terdaftar: " + dataPetugas.size());
        for (Petugas p : dataPetugas.values()) {
            System.out.println("- ID: " + p.getIdPetugas() + " | Nama: " + p.getNamaPetugas());
        }
    }

    public Petugas getPetugas(String idPetugas) {
        return dataPetugas.get(idPetugas);
    }

    public TempatSampah getUnitInt(int index) {
        return daftarUnit.get(index);
    }

    public int getJumlahUnit() {
        return daftarUnit.size();
    }

    public String getNamaPusat() {
        return this.namaPusat;
    }

    public int getJumlahPetugas() {
        return this.dataPetugas.size();
    }

    public String getSemuaUnitTeks() {
        if (daftarUnit.isEmpty()) {
            return "Belum ada unit tempat sampah yang tersimpan di sistem.";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < daftarUnit.size(); i++) {
            sb.append(i + 1).append(". ")
              .append(daftarUnit.get(i).getInfoTeks())
              .append("\n");
        }
        return sb.toString();
    }

    public String cariUnitLiveTeks(String kataKunci) {
        if (kataKunci == null || kataKunci.trim().isEmpty()) {
            return getSemuaUnitTeks();
        }
        StringBuilder sb = new StringBuilder();
        int nomor = 1;
        for (TempatSampah u : daftarUnit) {
            if (u.getIdLokasi().toLowerCase().contains(kataKunci.trim().toLowerCase())
                    || u.getInfoTeks().toLowerCase().contains(kataKunci.trim().toLowerCase())) {
                sb.append(nomor++).append(". ")
                  .append(u.getInfoTeks())
                  .append("\n");
            }
        }
        if (sb.length() == 0) {
            return "Tidak ada unit yang cocok dengan kata kunci: \"" + kataKunci + "\"";
        }
        return sb.toString();
    }

    // --- Helper tambahan untuk DashboardController (GUI) ---
    public ArrayList<TempatSampah> getDaftarUnit() {
        return this.daftarUnit;
    }

    public ArrayList<Petugas> getDaftarPetugas() {
        return new ArrayList<>(this.dataPetugas.values());
    }

    public boolean isPetugasTerdaftar(String idPetugas) {
        return this.dataPetugas.containsKey(idPetugas);
    }

    public TempatSampah cariUnitByKode(String idCari) throws UnitTidakDitemukanException {
        for (TempatSampah u : daftarUnit) {
            if (u.getIdLokasi().equalsIgnoreCase(idCari)) {
                return u;
            }
        }
        throw new UnitTidakDitemukanException("Gagal: Unit dengan ID '" + idCari + "' tidak terdaftar.");
    }
}