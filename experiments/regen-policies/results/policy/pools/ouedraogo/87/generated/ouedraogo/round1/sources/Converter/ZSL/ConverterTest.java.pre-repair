package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConverterTest {

    /**
     * Simple concrete implementation of {@link Converter} that returns the
     * event string unchanged (or a placeholder for {@code null}).
     */
    private static class EchoConverter extends Converter<String> {
        @Override
        public String convert(String event) {
            return event == null ? "null-event" : event;
        }
    }

    /**
     * Concrete implementation that deliberately returns {@code null}
     * to verify how {@link Converter#write(StringBuilder, Object)} behaves.
     */
    private static class NullReturningConverter extends Converter<String> {
        @Override
        public String convert(String event) {
            return null;
        }
    }

    @Test
    public void testWriteAppendsConvertedString() {
        EchoConverter converter = new EchoConverter();
        StringBuilder sb = new StringBuilder();

        converter.write(sb, "hello");
        assertEquals("hello", sb.toString());

        // calling write again should append further data
        converter.write(sb, "world");
        assertEquals("helloworld", sb.toString());
    }

    @Test
    public void testWriteWithExistingContent() {
        EchoConverter converter = new EchoConverter();
        StringBuilder sb = new StringBuilder("prefix-");

        converter.write(sb, "data");
        assertEquals("prefix-data", sb.toString());
    }

    @Test
    public void testWriteWhenConvertReturnsNull() {
        NullReturningConverter converter = new NullReturningConverter();
        StringBuilder sb = new StringBuilder();

        converter.write(sb, "anything");
        // StringBuilder.append(null) appends the string "null"
        assertEquals("null", sb.toString());
    }

    @Test
    public void testSetNextAndGetNext() {
        EchoConverter first = new EchoConverter();
        EchoConverter second = new EchoConverter();

        // initially there is no next converter
        assertNull(first.getNext());

        // set the next converter
        first.setNext(second);
        assertSame(second, first.getNext());

        // the second converter's next is still null
        assertNull(second.getNext());
    }

    @Test
    public void testSetNextAlreadySetThrows() {
        EchoConverter first = new EchoConverter();
        EchoConverter second = new EchoConverter();
        EchoConverter third = new EchoConverter();

        first.setNext(second);
        try {
            first.setNext(third);
            fail("Expected IllegalStateException when setting next twice");
        } catch (IllegalStateException ise) {
            assertThat(ise.getMessage(), containsString("Next converter has been already set"));
        }
    }

    @Test
    public void testSetNextWithNullIsAllowedOnce() {
        EchoConverter first = new EchoConverter();

        // Setting null as the next converter should be allowed
        first.setNext(null);
        assertNull(first.getNext());

        // Trying to set again (even to a non‑null) must still fail
        try {
            first.setNext(new EchoConverter());
            fail("Expected IllegalStateException when setting next after it was already set to null");
        } catch (IllegalStateException ise) {
            // expected
        }
    }
}
