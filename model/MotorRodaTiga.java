package model;

/** Motor roda tiga: kapasitas kecil, untuk organik dan anorganik (tidak boleh B3). */
public class MotorRodaTiga extends Kendaraan {

    public static final String NAMA = "Motor Roda Tiga";

    public MotorRodaTiga(String id, String platNomor, double kapasitas) {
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
