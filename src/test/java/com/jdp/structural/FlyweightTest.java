package com.jdp.structural;

import com.jdp.structural.flyweight.Forest;
import com.jdp.structural.flyweight.Tree;
import com.jdp.structural.flyweight.TreeTypeFactory;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FlyweightTest {

    @Test
    void sharesIntrinsicTreeTypesAcrossThousandsOfTrees() {
        TreeTypeFactory factory = new TreeTypeFactory();
        Forest forest = new Forest(factory);

        for (int i = 0; i < 1_000; i++) {
            forest.plantTree(i, i * 2, "Çam", "Koyu Yeşil", "pine_mesh_v2.obj");
            forest.plantTree(i, i * 3, "Meşe", "Zümrüt", "oak_mesh_v1.obj");
        }

        assertEquals(2_000, forest.treeCount());
        assertEquals(2, forest.uniqueTypeCount());

        Tree firstPine = forest.trees().get(0);
        Tree secondPine = forest.trees().get(2);
        assertSame(firstPine.type(), secondPine.type());
        assertNotEquals(firstPine.x(), secondPine.x());
        assertEquals("Çam[Koyu Yeşil] @(0,0)", firstPine.render());
    }
}
