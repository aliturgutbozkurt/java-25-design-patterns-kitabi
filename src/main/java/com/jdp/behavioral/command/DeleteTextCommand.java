package com.jdp.behavioral.command;

import java.util.Objects;

/**
 * Belgeden belirli aralıktaki metni silen ve geri alma için silinen metni saklayan somut komut.
 */
public final class DeleteTextCommand implements EditorCommand {

    private final TextDocument document;
    private final int position;
    private final int length;
    private String deletedText = "";

    public DeleteTextCommand(TextDocument document, int position, int length) {
        this.document = Objects.requireNonNull(document);
        this.position = position;
        this.length = length;
    }

    @Override
    public void execute() {
        deletedText = document.delete(position, length);
    }

    @Override
    public void undo() {
        document.insert(position, deletedText);
    }

    @Override
    public String description() {
        return "Sil(%d karakter @%d)".formatted(length, position);
    }
}
