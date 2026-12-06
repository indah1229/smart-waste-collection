package model;

/**
 * Tingkat prioritas pengambilan TPS (aturan bisnis 2).
 * Urutan deklarasi dipakai untuk pengurutan: TINGGI paling dulu.
 */
public enum Prioritas {
    TINGGI("Tinggi"),
    SEDANG("Sedang"),
    RENDAH("Rendah");

    private final String label;

    Prioritas(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }
}
