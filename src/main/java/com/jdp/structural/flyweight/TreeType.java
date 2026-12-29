package com.jdp.structural.flyweight;

import java.util.Objects;

/**
 * İçsel (Intrinsic) ve paylaşılabilir durum: Tüm çam ağaçları aynı doku ve rengi paylaşır.
 * Record olması sayesinde doğal olarak immutable ve thread-safe'tir.
 */
public record TreeType(String name, String color, String textureMesh) {
    public TreeType {
        Objects.requireNonNull(name, "name boş olamaz");
        Objects.requireNonNull(color, "color boş olamaz");
        Objects.requireNonNull(textureMesh, "textureMesh boş olamaz");
    }
}
