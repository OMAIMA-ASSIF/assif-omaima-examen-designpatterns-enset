package net.omaima.domain.model;

public record Colis(String reference, double poidsKg) {
    public Colis {
        if (reference == null || reference.isBlank()) {
            throw new IllegalArgumentException("La référence du colis est obligatoire.");
        }
        if (!Double.isFinite(poidsKg) || poidsKg <= 0) {
            throw new IllegalArgumentException("Le poids du colis doit être strictement positif.");
        }
    }
}
