package com.jdp.behavioral.command;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CommandTest {

    @Test
    void executesInsertsAndSupportsUndoRedo() {
        TextDocument document = new TextDocument();
        CommandHistory history = new CommandHistory();

        history.execute(new InsertTextCommand(document, 0, "Merhaba "));
        history.execute(new InsertTextCommand(document, 8, "Java 25!"));
        assertEquals("Merhaba Java 25!", document.content());
        assertTrue(history.canUndo());
        assertFalse(history.canRedo());

        assertTrue(history.undo());
        assertEquals("Merhaba ", document.content());
        assertTrue(history.canRedo());

        assertTrue(history.undo());
        assertEquals("", document.content());
        assertFalse(history.canUndo());

        assertTrue(history.redo());
        assertEquals("Merhaba ", document.content());

        assertTrue(history.redo());
        assertEquals("Merhaba Java 25!", document.content());
        assertFalse(history.canRedo());
    }

    @Test
    void deleteCommandRestoresDeletedTextOnUndo() {
        TextDocument document = new TextDocument();
        CommandHistory history = new CommandHistory();

        history.execute(new InsertTextCommand(document, 0, "Tasarım Desenleri"));
        history.execute(new DeleteTextCommand(document, 0, 8));
        assertEquals("Desenleri", document.content());

        history.undo();
        assertEquals("Tasarım Desenleri", document.content());

        history.redo();
        assertEquals("Desenleri", document.content());
    }

    @Test
    void newCommandClearsRedoStack() {
        TextDocument document = new TextDocument();
        CommandHistory history = new CommandHistory();

        history.execute(new InsertTextCommand(document, 0, "Bir"));
        history.execute(new InsertTextCommand(document, 3, " İki"));
        history.undo();
        assertTrue(history.canRedo());

        history.execute(new InsertTextCommand(document, 3, " Üç"));
        assertFalse(history.canRedo());
        assertEquals("Bir Üç", document.content());
        assertEquals(List.of("Ekle(' Üç' @3)", "Ekle('Bir' @0)"), history.undoDescriptions());
    }
}
