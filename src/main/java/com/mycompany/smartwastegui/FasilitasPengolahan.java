package com.mycompany.smartwastegui;

public class FasilitasPengolahan {
    private String namaFasilitas;
    private int kapasitasTampung;

    public FasilitasPengolahan(String namaFasilitas, int kapasitasTampung) {
        this.namaFasilitas = namaFasilitas;
        this.kapasitasTampung = kapasitasTampung;
    }

    public void aktifkanFasilitas() {
        System.out.println("-> [" + namaFasilitas + "] diaktifkan. Kapasitas pengolahan: " + kapasitasTampung + " liter.");
    }
}