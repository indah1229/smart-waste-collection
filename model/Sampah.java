package model;

/**
 * Kelas abstrak untuk semua jenis sampah.
 *
 * Konsep PBO:
 *  - Abstraction   : kelas abstract + method abstract hitungBiayaOlah().
 *  - Encapsulation : atribut private, diakses lewat getter, volume divalidasi.
 *  - Inheritance   : diturunkan oleh SampahOrganik, SampahAnorganik, SampahB3.
 *  - Polymorphism  : hitungBiayaOlah() dan isBerbahaya() di-override tiap turunan.
 */
public abstract class Sampah {

    public static final String ORGANIK = "Organik";
    public static final String ANORGANIK = "Anorganik";
    public static final String B3 = "B3";

    private final String jenis;
    private double volume; // kg

    protected Sampah(String jenis, double volume) {
        if (volume <= 0) {
            throw new IllegalArgumentException("Volume sampah harus lebih dari 0.");
        }
        this.jenis = jenis;
        this.volume = volume;
    }

    /** Biaya pengolahan (simulasi), bergantung jenis sampah. */
    public abstract double hitungBiayaOlah();

    /** True untuk sampah B3 (hanya boleh diangkut kendaraan khusus B3). */
    public boolean isBerbahaya() {
        return false;
    }

    public String getJenis() {
        return jenis;
    }

    public double getVolume() {
        return volume;
    }

    /** Dipakai TempatPenampungan saat sebagian sampah diangkut (package-private). */
    void kurangiVolume(double jumlah) {
        this.volume -= jumlah;
    }

    /**
     * Factory: membuat objek Sampah sesuai nama jenis.
     * Dipakai saat input dari form dan saat memuat data dari file.
     */
    public static Sampah buat(String jenis, double volume) {
        if (jenis == null) {
            throw new IllegalArgumentException("Jenis sampah wajib dipilih.");
        }
        switch (jenis.trim().toLowerCase()) {
            case "organik":
                return new SampahOrganik(volume);
            case "anorganik":
                return new SampahAnorganik(volume);
            case "b3":
                return new SampahB3(volume);
            default:
                throw new IllegalArgumentException("Jenis sampah tidak dikenal: " + jenis);
        }
    }

    @Override
    public String toString() {
        return jenis + " " + volume + " kg";
    }
}
