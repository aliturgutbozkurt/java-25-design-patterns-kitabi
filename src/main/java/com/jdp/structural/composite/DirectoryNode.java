package com.jdp.structural.composite;

import java.util.List;
import java.util.Objects;

public record DirectoryNode(String name, List<FileSystemNode> children) implements FileSystemNode {
    public DirectoryNode {
        Objects.requireNonNull(name, "name boş olamaz");
        Objects.requireNonNull(children, "children boş olamaz");
        children = List.copyOf(children);
    }

    public DirectoryNode(String name, FileSystemNode... children) {
        this(name, List.of(children));
    }
}
