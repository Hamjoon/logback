package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConverterTest {

    /**
     * A minimal concrete implementation of {@link Converter} for testing purposes.
     * It simply returns the string representation of the event (or the literal
     * "null" when the event itself is {@code null}).
     */
    private static class SimpleStringConverter extends Converter<String> {
        @Override
        public String convert(String event) {
            return event == null ? "null" : event;
        }
    }

    /**
     * Verify that {@link Converter#write(StringBuilder, Object)} appends the
     * result of {@link Converter#convert(Object)} to the supplied buffer.
     */
    @Test
    public void testWriteAppendsConvertedString() {
        SimpleStringConverter conv = new SimpleStringConverter();
        StringBuilder sb = new StringBuilder("prefix-");
        conv.write(sb, "value");
        assertEquals("prefix-value", sb.toString());
    }

    /**
     * Verify that {@link Converter#setNext(Converter)} stores the supplied
     * converter and that {@link Converter#getNext()} returns the same instance.
     */
    @Test
    public void testSetAndGetNext() {
        SimpleStringConverter conv = new SimpleStringConverter();
        SimpleStringConverter nextConv = new SimpleStringConverter();

        // initially there is no next converter
        assertNull(conv.getNext());

        conv.setNext(nextConv);
        assertSame(nextConv, conv.getNext());
    }

    /**
     * Verify that calling {@link Converter#setNext(Converter)} a second time
     * throws {@link IllegalStateException}.
     */
    @Test(expected = IllegalStateException.class)
    public void testSetNextThrowsWhenAlreadySet() {
        SimpleStringConverter conv = new SimpleStringConverter();
        conv.setNext(new SimpleStringConverter());
        // second call should fail
        conv.setNext(new SimpleStringConverter());
    }

    /**
     * Verify that {@link Converter#setNext(Converter)} accepts {@code null}
     * as a valid argument (the contract does not forbid it) and that
     * {@link Converter#getNext()} subsequently returns {@code null}.
     */
    @Test
    public void testSetNextAllowsNull() {
        SimpleStringConverter conv = new SimpleStringConverter();
        conv.setNext(null);
        assertNull(conv.getNext());
    }

    /**
     * Edge‑case: passing a {@code null} event to {@link Converter#write}.
     * The concrete converter returns the literal string "null", which should be
     * appended to the buffer.
     */
    @Test
    public void testWriteWithNullEvent() {
        SimpleStringConverter conv = new SimpleStringConverter();
        StringBuilder sb = new StringBuilder();
        conv.write(sb, null);
        assertEquals("null", sb.toString());
    }

    /**
     * Edge‑case: passing a {@code null} {@link StringBuilder} to {@link Converter#write}
     * should result in a {@link NullPointerException} (the method dereferences the
     * buffer without a null‑check).
     */
    @Test(expected = NullPointerException.class)
    public void testWriteWithNullBufferThrowsNPE() {
        SimpleStringConverter conv = new SimpleStringConverter();
        conv.write(null, "anything");
    }
}
