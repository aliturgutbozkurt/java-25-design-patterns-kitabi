package com.jdp.behavioral.command;

/**
 * Geri alınabilir (undoable) metin editörü komutu arayüzü.
 */
public interface EditorCommand {

    void execute();

    void undo();

    String description();
}
