package com.jdp.structural.composite;

import java.util.Objects;

public record FileLeaf(String name, long sizeInBytes) implements FileSystemNode {
    public FileLeaf {
        Objects.requireNonNull(name, "name boş olamaz");
        if (sizeInBytes < 0) {
            throw new IllegalArgumentException("Dosya boyutu negatif olamaz: " + sizeInBytes);
        }
    }
}
