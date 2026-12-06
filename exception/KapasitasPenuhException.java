package exception;

/**
 * Dilempar saat volume sampah yang masuk melebihi sisa kapasitas TPS
 * (aturan bisnis 7). Dipakai pada UC-01 "Catat Sampah Masuk".
 *
 * Konsep PBO: Exception Handling (custom checked exception).
 */
public class KapasitasPenuhException extends Exception {

    private static final long serialVersionUID = 1L;

    public KapasitasPenuhException(String pesan) {
        super(pesan);
    }
}
