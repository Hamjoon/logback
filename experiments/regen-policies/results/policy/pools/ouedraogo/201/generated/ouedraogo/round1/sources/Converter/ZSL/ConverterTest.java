package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConverterTest {

    /**
     * Simple concrete implementation of {@link Converter} used only for testing.
     * It converts a {@link String} event to its upper‑case representation.
     */
    private static class UpperCaseStringConverter extends Converter<String> {
        @Override
        public String convert(String event) {
            // Handle null explicitly to avoid NPE in tests that pass null.
            return event == null ? "null" : event.toUpperCase();
        }
    }

    @Test
    public void write_AppendsConvertedString_ToBuffer() {
        // Arrange
        Converter<String> converter = new UpperCaseStringConverter();
        StringBuilder buf = new StringBuilder("prefix-");
        String event = "hello";

        // Act
        converter.write(buf, event);

        // Assert
        assertEquals("prefix-HELLO", buf.toString());
    }

    @Test
    public void write_HandlesNullEvent_Gracefully() {
        // Arrange
        Converter<String> converter = new UpperCaseStringConverter();
        StringBuilder buf = new StringBuilder();

        // Act
        converter.write(buf, null);

        // Assert
        assertEquals("null", buf.toString());
    }

    @Test
    public void setNext_And_getNext_WorkAsExpected() {
        // Arrange
        Converter<String> first = new UpperCaseStringConverter();
        Converter<String> second = new UpperCaseStringConverter();

        // Pre‑condition: no next converter yet
        assertNull(first.getNext());

        // Act
        first.setNext(second);

        // Assert
        assertSame("getNext should return the instance set via setNext", second, first.getNext());
    }

    @Test
    public void setNext_WhenAlreadySet_ThrowsIllegalStateException() {
        // Arrange
        Converter<String> first = new UpperCaseStringConverter();
        Converter<String> second = new UpperCaseStringConverter();
        Converter<String> third = new UpperCaseStringConverter();

        first.setNext(second);

        // Act & Assert
        try {
            first.setNext(third);
            fail("Expected IllegalStateException because next was already set");
        } catch (IllegalStateException e) {
            assertEquals("Next converter has been already set", e.getMessage());
        }
    }

    @Test
    public void write_DoesNotAffectNextReference() {
        // Arrange
        Converter<String> first = new UpperCaseStringConverter();
        Converter<String> second = new UpperCaseStringConverter();
        first.setNext(second);
        StringBuilder buf = new StringBuilder();

        // Act
        first.write(buf, "test");

        // Assert
        assertEquals("TEST", buf.toString());
        // The next reference must stay unchanged
        assertSame(second, first.getNext());
    }

    @Test
    public void getNext_ReturnsNull_WhenNotSet() {
        // Arrange
        Converter<String> converter = new UpperCaseStringConverter();

        // Act & Assert
        assertNull("Initially, next should be null", converter.getNext());
    }
}
