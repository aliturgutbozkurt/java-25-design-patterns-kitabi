package com.jdp.behavioral.command;

import java.util.Objects;

/**
 * Belgeye belirli bir konumdan metin ekleyen somut komut.
 */
public final class InsertTextCommand implements EditorCommand {

    private final TextDocument document;
    private final int position;
    private final String text;

    public InsertTextCommand(TextDocument document, int position, String text) {
        this.document = Objects.requireNonNull(document);
        this.position = position;
        this.text = Objects.requireNonNull(text);
    }

    @Override
    public void execute() {
        document.insert(position, text);
    }

    @Override
    public void undo() {
        document.delete(position, text.length());
    }

    @Override
    public String description() {
        return "Ekle('%s' @%d)".formatted(text, position);
    }
}
