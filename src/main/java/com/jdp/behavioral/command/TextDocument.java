package com.jdp.behavioral.command;

/**
 * Komutların üzerinde işlem yaptığı alıcı (Receiver) sınıf: Metin Belgesi.
 */
public final class TextDocument {

    private final StringBuilder buffer = new StringBuilder();

    public void insert(int position, String text) {
        validatePosition(position);
        buffer.insert(position, text);
    }

    public String delete(int position, int length) {
        validatePosition(position);
        if (length < 0 || position + length > buffer.length()) {
            throw new IndexOutOfBoundsException(
                    "Silme aralığı geçersiz: konum=%d, uzunluk=%d, toplam=%d"
                            .formatted(position, length, buffer.length())
            );
        }
        String deleted = buffer.substring(position, position + length);
        buffer.delete(position, position + length);
        return deleted;
    }

    public String content() {
        return buffer.toString();
    }

    public int length() {
        return buffer.length();
    }

    private void validatePosition(int position) {
        if (position < 0 || position > buffer.length()) {
            throw new IndexOutOfBoundsException(
                    "Geçersiz imleç konumu: %d (belge uzunluğu: %d)".formatted(position, buffer.length())
            );
        }
    }
}
