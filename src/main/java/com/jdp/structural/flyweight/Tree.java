package com.jdp.structural.flyweight;

import java.util.Objects;

/**
 * Dışsal (Extrinsic) durum: Her ağacın kendine özgü (x, y) konumu vardır,
 * ama ağır TreeType nesnesini referans olarak paylaşır.
 */
public record Tree(int x, int y, TreeType type) {
    public Tree {
        Objects.requireNonNull(type, "type boş olamaz");
    }

    public String render() {
        return type.name() + "[" + type.color() + "] @(" + x + "," + y + ")";
    }
}
