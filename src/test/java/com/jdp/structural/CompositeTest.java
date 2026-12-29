package com.jdp.structural;

import com.jdp.structural.composite.DirectoryNode;
import com.jdp.structural.composite.FileLeaf;
import com.jdp.structural.composite.FileSystemNode;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CompositeTest {

    @Test
    void calculatesTotalSizeAndFileCountRecursively() {
        FileSystemNode project = new DirectoryNode(
                "jdp-projesi",
                new FileLeaf("pom.xml", 1_500),
                new DirectoryNode(
                        "src",
                        new FileLeaf("Main.java", 2_400),
                        new FileLeaf("AppConfig.java", 1_100)
                ),
                new DirectoryNode("empty-dir")
        );

        assertEquals(5_000, project.totalSize());
        assertEquals(3, project.fileCount());

        String tree = project.renderTree();
        assertTrue(tree.contains("+ jdp-projesi/"));
        assertTrue(tree.contains("  - pom.xml (1500 B)"));
        assertTrue(tree.contains("    - Main.java (2400 B)"));
    }

    @Test
    void singleFileLeafActsIdenticallyToCompositeTree() {
        FileSystemNode leaf = new FileLeaf("README.md", 800);

        assertEquals(800, leaf.totalSize());
        assertEquals(1, leaf.fileCount());
        assertEquals("- README.md (800 B)", leaf.renderTree());
    }

    @Test
    void rejectsNegativeFileSize() {
        assertThrows(IllegalArgumentException.class, () -> new FileLeaf("bozuk.bin", -1));
    }
}
