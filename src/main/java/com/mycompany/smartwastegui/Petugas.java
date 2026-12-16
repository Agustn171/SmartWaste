package com.mycompany.smartwastegui;

import java.io.Serializable;

public class Petugas implements Serializable {
    private static final long serialVersionUID = 1L;

    private String idPetugas;
    private String namaPetugas;

    public Petugas(String idPetugas, String namaPetugas) {
        this.idPetugas = idPetugas;
        this.namaPetugas = namaPetugas;
    }

    public String getIdPetugas() {
        return idPetugas;
    }

    public String getNamaPetugas() {
        return namaPetugas;
    }
}