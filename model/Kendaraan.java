package model;

/**
 * Kelas abstrak untuk semua kendaraan pengangkut.
 *
 * Konsep PBO:
 *  - Abstraction   : bisaMengangkut() dan getJenisKendaraan() abstract.
 *  - Encapsulation : atribut private; setter memvalidasi (kapasitas > 0, status sah).
 *  - Inheritance   : diturunkan TrukSampah, TrukB3, MotorRodaTiga.
 *  - Polymorphism  : tiap turunan punya aturan bisaMengangkut() sendiri.
 */
public abstract class Kendaraan {

    public static final String TERSEDIA = "Tersedia";
    public static final String BERTUGAS = "Bertugas";
    public static final String RUSAK = "Rusak";

    private final String id;
    private String platNomor;
    private double kapasitas; // kg
    private String status;

    protected Kendaraan(String id, String platNomor, double kapasitas) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("ID kendaraan wajib diisi.");
        }
        this.id = id;
        setPlatNomor(platNomor);
        setKapasitas(kapasitas);
        this.status = TERSEDIA;
    }

    /** Apakah kendaraan ini boleh mengangkut sampah tersebut? (aturan bisnis 3) */
    public abstract boolean bisaMengangkut(Sampah sampah);

    /** Nama jenis kendaraan untuk tampilan dan penyimpanan file. */
    public abstract String getJenisKendaraan();

    public boolean isTersedia() {
        return TERSEDIA.equals(status);
    }

    public String getId() {
        return id;
    }

    public String getPlatNomor() {
        return platNomor;
    }

    public final void setPlatNomor(String platNomor) {
        if (platNomor == null || platNomor.isBlank()) {
            throw new IllegalArgumentException("Plat nomor wajib diisi.");
        }
        this.platNomor = platNomor.trim();
    }

    public double getKapasitas() {
        return kapasitas;
    }

    public final void setKapasitas(double kapasitas) {
        if (kapasitas <= 0) {
            throw new IllegalArgumentException("Kapasitas kendaraan harus lebih dari 0.");
        }
        this.kapasitas = kapasitas;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        if (!TERSEDIA.equals(status) && !BERTUGAS.equals(status) && !RUSAK.equals(status)) {
            throw new IllegalArgumentException("Status kendaraan tidak valid: " + status);
        }
        this.status = status;
    }

    /** Factory: membuat kendaraan sesuai nama jenis (dipakai form dan pemuatan file). */
    public static Kendaraan buat(String jenis, String id, String platNomor, double kapasitas) {
        if (jenis == null) {
            throw new IllegalArgumentException("Jenis kendaraan wajib dipilih.");
        }
        switch (jenis.trim()) {
            case TrukSampah.NAMA:
                return new TrukSampah(id, platNomor, kapasitas);
            case TrukB3.NAMA:
                return new TrukB3(id, platNomor, kapasitas);
            case MotorRodaTiga.NAMA:
                return new MotorRodaTiga(id, platNomor, kapasitas);
            default:
                throw new IllegalArgumentException("Jenis kendaraan tidak dikenal: " + jenis);
        }
    }

    @Override
    public String toString() {
        return platNomor + " (" + getJenisKendaraan() + ", " + kapasitas + " kg, " + status + ")";
    }
}
