package model;

/**
 * Sampah berbahaya (B3). Biaya olah lebih mahal dan hanya boleh diangkut
 * kendaraan khusus B3. Konsep PBO: Inheritance + Polymorphism.
 */
public class SampahB3 extends Sampah {

    private static final double BIAYA_PER_KG = 5000; // simulasi (Rp/kg)

    public SampahB3(double volume) {
        super(B3, volume);
    }

    @Override
    public double hitungBiayaOlah() {
        return getVolume() * BIAYA_PER_KG;
    }

    @Override
    public boolean isBerbahaya() {
        return true;
    }
}
