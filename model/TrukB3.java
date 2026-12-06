package model;

/** Truk khusus B3: hanya boleh mengangkut sampah berbahaya. */
public class TrukB3 extends Kendaraan {

    public static final String NAMA = "Truk B3";

    public TrukB3(String id, String platNomor, double kapasitas) {
        super(id, platNomor, kapasitas);
    }

    @Override
    public boolean bisaMengangkut(Sampah sampah) {
        return sampah.isBerbahaya();
    }

    @Override
    public String getJenisKendaraan() {
        return NAMA;
    }
}
