package exception;

/**
 * Dilempar saat penugasan ditolak karena kendaraan tidak memenuhi syarat:
 * jenis sampah tidak sesuai (aturan 3), muatan melebihi kapasitas kendaraan
 * (aturan 4), atau status kendaraan Bertugas/Rusak (aturan 5).
 * Dipakai pada UC-02 "Tugaskan Kendaraan".
 *
 * Konsep PBO: Exception Handling (custom checked exception).
 */
public class KendaraanTidakSesuaiException extends Exception {

    private static final long serialVersionUID = 1L;

    public KendaraanTidakSesuaiException(String pesan) {
        super(pesan);
    }
}
