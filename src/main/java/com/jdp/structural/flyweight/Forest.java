package com.jdp.structural.flyweight;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Forest {

    private final TreeTypeFactory factory;
    private final List<Tree> trees = new ArrayList<>();

    public Forest(TreeTypeFactory factory) {
        this.factory = Objects.requireNonNull(factory, "factory boş olamaz");
    }

    public Tree plantTree(int x, int y, String name, String color, String textureMesh) {
        TreeType sharedType = factory.getTreeType(name, color, textureMesh);
        Tree tree = new Tree(x, y, sharedType);
        trees.add(tree);
        return tree;
    }

    public int treeCount() {
        return trees.size();
    }

    public int uniqueTypeCount() {
        return factory.cachedTypeCount();
    }

    public List<Tree> trees() {
        return Collections.unmodifiableList(trees);
    }
}
