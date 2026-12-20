package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.IllegalFormatException;

/**
 * Unit tests for {@link Converter}.
 *
 * The tests cover:
 * 1. Basic functionality of {@code convert}, {@code write}, {@code setNext} and {@code getNext}.
 * 2. Edge‑cases such as null arguments and repeated {@code setNext} calls.
 * 3. Exception handling (IllegalStateException, NullPointerException).
 */
public class ConverterTest {

    /**
     * Simple concrete implementation of {@link Converter} for testing purposes.
     * It works with {@link String} events.
     */
    private static class TestStringConverter extends Converter<String> {
        @Override
        public String convert(String event) {
            // Mimic a realistic implementation:
            // - If the event itself is null we return the literal "null".
            // - If the event equals the special token "RETURN_NULL" we deliberately return null.
            // - Otherwise we return the event unchanged.
            if (event == null) {
                return "null";
            }
            if ("RETURN_NULL".equals(event)) {
                return null;
            }
            return event;
        }
    }

    /*** 1. Basic method tests ***/

    @Test
    public void testConvertReturnsSameString() {
        TestStringConverter conv = new TestStringConverter();
        assertEquals("hello", conv.convert("hello"));
    }

    @Test
    public void testConvertHandlesNullEvent() {
        TestStringConverter conv = new TestStringConverter();
        // According to our implementation null input yields the literal "null"
        assertEquals("null", conv.convert(null));
    }

    @Test
    public void testWriteAppendsConvertedValue() {
        TestStringConverter conv = new TestStringConverter();
        StringBuilder sb = new StringBuilder("prefix-");
        conv.write(sb, "data");
        assertEquals("prefix-data", sb.toString());
    }

    @Test
    public void testWriteWithNullEventAppendsLiteralNull() {
        TestStringConverter conv = new TestStringConverter();
        StringBuilder sb = new StringBuilder();
        conv.write(sb, null);
        // convert(null) returns the literal "null", which is appended.
        assertEquals("null", sb.toString());
    }

    @Test
    public void testWriteWhenConvertReturnsNullAppendsStringNull() {
        TestStringConverter conv = new TestStringConverter();
        StringBuilder sb = new StringBuilder();
        conv.write(sb, "RETURN_NULL"); // convert will return null
        // StringBuilder.append(null) appends the string "null"
        assertEquals("null", sb.toString());
    }

    @Test(expected = NullPointerException.class)
    public void testWriteWithNullStringBuilderThrowsNPE() {
        TestStringConverter conv = new TestStringConverter();
        conv.write(null, "anything");
    }

    /*** 2. Next‑converter chaining tests ***/

    @Test
    public void testSetNextAndGetNext() {
        TestStringConverter first = new TestStringConverter();
        TestStringConverter second = new TestStringConverter();

        first.setNext(second);
        assertSame("getNext should return the converter that was set", second, first.getNext());
    }

    @Test
    public void testSetNextWithNullIsAllowed() {
        TestStringConverter conv = new TestStringConverter();
        conv.setNext(null);
        assertNull("After setting null, getNext should return null", conv.getNext());
    }

    @Test
    public void testSetNextAlreadySetThrowsIllegalStateException() {
        TestStringConverter first = new TestStringConverter();
        TestStringConverter second = new TestStringConverter();
        TestStringConverter third = new TestStringConverter();

        first.setNext(second);
        try {
            first.setNext(third);
            fail("Expected IllegalStateException when setting next twice");
        } catch (IllegalStateException e) {
            assertEquals("Next converter has been already set", e.getMessage());
        }
    }

    /*** 3. Combined scenario test ***/

    @Test
    public void testChainedConvertersWriteSequence() {
        // Create two converters: the first upper‑cases the event,
        // the second adds a suffix. For the purpose of this test we
        // reuse TestStringConverter and wrap its behaviour manually.
        Converter<String> upper = new Converter<String>() {
            @Override
            public String convert(String event) {
                return event == null ? "null" : event.toUpperCase();
            }
        };
        Converter<String> suffix = new Converter<String>() {
            @Override
            public String convert(String event) {
                return event + "-suffix";
            }
        };

        // Chain them: upper -> suffix
        upper.setNext(suffix);

        StringBuilder sb = new StringBuilder();
        // First converter writes its own conversion
        upper.write(sb, "test");
        // Then we manually invoke the next converter to simulate the chain
        if (upper.getNext() != null) {
            upper.getNext().write(sb, "test");
        }

        // Expected: "TEST" from the first, then "test-suffix" from the second
        assertEquals("TESTtest-suffix", sb.toString());
    }
}
