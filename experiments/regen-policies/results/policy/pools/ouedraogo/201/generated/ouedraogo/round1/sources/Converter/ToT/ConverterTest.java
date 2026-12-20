package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConverterTest {

    /**
     * Minimal concrete implementation of {@link Converter} used only for testing.
     * It simply returns the string representation of the event (or the literal
     * “null” if the event itself is {@code null}).
     */
    private static class IdentityConverter extends Converter<Object> {
        @Override
        public String convert(Object event) {
            return event == null ? "null" : event.toString();
        }
    }

    /**
     * Verify that {@link Converter#write(StringBuilder, Object)} delegates to
     * {@link Converter#convert(Object)} and appends the result to the supplied
     * {@link StringBuilder}.
     */
    @Test
    public void writeAppendsConvertedValue() {
        // Arrange
        IdentityConverter conv = new IdentityConverter();
        StringBuilder sb = new StringBuilder("prefix-");
        String event = "eventValue";

        // Act
        conv.write(sb, event);

        // Assert
        assertThat(sb.toString(), is("prefix-eventValue"));
    }

    /**
     * Verify that {@code write} works correctly when the event is {@code null}.
     * The concrete test converter returns the literal string “null”.
     */
    @Test
    public void writeHandlesNullEvent() {
        // Arrange
        IdentityConverter conv = new IdentityConverter();
        StringBuilder sb = new StringBuilder();

        // Act
        conv.write(sb, null);

        // Assert
        assertThat(sb.toString(), is("null"));
    }

    /**
     * Verify the normal behaviour of {@link Converter#setNext(Converter)} and
     * {@link Converter#getNext()} – a converter can have its next link set once
     * and retrieved correctly.
     */
    @Test
    public void setNextAndGetNextWork() {
        // Arrange
        IdentityConverter first = new IdentityConverter();
        IdentityConverter second = new IdentityConverter();

        // Pre‑condition: no next converter initially
        assertThat(first.getNext(), is(nullValue()));

        // Act
        first.setNext(second);

        // Assert
        assertThat(first.getNext(), is(sameInstance(second)));
    }

    /**
     * Ensure that calling {@code setNext} a second time on the same instance
     * throws an {@link IllegalStateException} as documented.
     */
    @Test(expected = IllegalStateException.class)
    public void setNextThrowsIfAlreadySet() {
        // Arrange
        IdentityConverter first = new IdentityConverter();
        IdentityConverter second = new IdentityConverter();
        IdentityConverter third = new IdentityConverter();

        // First assignment succeeds
        first.setNext(second);

        // Second assignment must fail
        first.setNext(third);
    }

    /**
     * Verify that {@code setNext(null)} is allowed (the API does not forbid it)
     * and that {@code getNext()} subsequently returns {@code null}.
     */
    @Test
    public void setNextAcceptsNull() {
        // Arrange
        IdentityConverter conv = new IdentityConverter();

        // Act
        conv.setNext(null);

        // Assert
        assertThat(conv.getNext(), is(nullValue()));
    }
}
