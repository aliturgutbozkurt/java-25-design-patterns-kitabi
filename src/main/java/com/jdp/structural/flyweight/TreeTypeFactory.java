package com.jdp.structural.flyweight;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Flyweight Factory: Aynı TreeType kombinasyonunu ConcurrentHashMap içinde tek kopya olarak önbellekler.
 */
public class TreeTypeFactory {

    private final ConcurrentMap<String, TreeType> cache = new ConcurrentHashMap<>();

    public TreeType getTreeType(String name, String color, String textureMesh) {
        String key = name + "|" + color + "|" + textureMesh;
        return cache.computeIfAbsent(key, _ -> new TreeType(name, color, textureMesh));
    }

    public int cachedTypeCount() {
        return cache.size();
    }
}
