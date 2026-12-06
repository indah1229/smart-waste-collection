package model;

/** Sampah organik. Konsep PBO: Inheritance + Polymorphism (override hitungBiayaOlah). */
public class SampahOrganik extends Sampah {

    private static final double BIAYA_PER_KG = 500; // simulasi (Rp/kg)

    public SampahOrganik(double volume) {
        super(ORGANIK, volume);
    }

    @Override
    public double hitungBiayaOlah() {
        return getVolume() * BIAYA_PER_KG;
    }
}
