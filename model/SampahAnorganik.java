package model;

/** Sampah anorganik. Konsep PBO: Inheritance + Polymorphism (override hitungBiayaOlah). */
public class SampahAnorganik extends Sampah {

    private static final double BIAYA_PER_KG = 800; // simulasi (Rp/kg)

    public SampahAnorganik(double volume) {
        super(ANORGANIK, volume);
    }

    @Override
    public double hitungBiayaOlah() {
        return getVolume() * BIAYA_PER_KG;
    }
}
