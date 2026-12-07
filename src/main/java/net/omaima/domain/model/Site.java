package net.omaima.domain.model;

import net.omaima.domain.enums.TypeSite;

import java.util.Objects;

public record Site(String code, String nom, TypeSite type) {
    public Site {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Le code du site est obligatoire.");
        }
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom du site est obligatoire.");
        }
        Objects.requireNonNull(type, "Le type du site est obligatoire.");
    }
}
