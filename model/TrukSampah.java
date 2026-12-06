package model;

/** Truk sampah biasa: mengangkut organik dan anorganik, tidak boleh B3. */
public class TrukSampah extends Kendaraan {

    public static final String NAMA = "Truk Sampah";

    public TrukSampah(String id, String platNomor, double kapasitas) {
        super(id, platNomor, kapasitas);
    }

    @Override
    public boolean bisaMengangkut(Sampah sampah) {
        return !sampah.isBerbahaya();
    }

    @Override
    public String getJenisKendaraan() {
        return NAMA;
    }
}
