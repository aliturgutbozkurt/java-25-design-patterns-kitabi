package com.jdp.structural.composite;

/**
 * Sealed interface + record + özyinelemeli switch ile Java 25 Composite örneği.
 * Hem tekil dosya (FileLeaf) hem klasör (DirectoryNode) aynı arayüzü uygular.
 */
public sealed interface FileSystemNode permits FileLeaf, DirectoryNode {

    String name();

    default long totalSize() {
        return switch (this) {
            case FileLeaf(_, long sizeInBytes) -> sizeInBytes;
            case DirectoryNode(_, var children) -> children.stream()
                    .mapToLong(FileSystemNode::totalSize)
                    .sum();
        };
    }

    default int fileCount() {
        return switch (this) {
            case FileLeaf _ -> 1;
            case DirectoryNode(_, var children) -> children.stream()
                    .mapToInt(FileSystemNode::fileCount)
                    .sum();
        };
    }

    default String renderTree() {
        return renderTree(0);
    }

    private String renderTree(int depth) {
        String indent = "  ".repeat(depth);
        return switch (this) {
            case FileLeaf(String name, long size) ->
                    indent + "- " + name + " (" + size + " B)";
            case DirectoryNode(String name, var children) -> {
                StringBuilder sb = new StringBuilder();
                sb.append(indent).append("+ ").append(name).append("/");
                for (FileSystemNode child : children) {
                    sb.append("\n").append(child.renderTree(depth + 1));
                }
                yield sb.toString();
            }
        };
    }
}
