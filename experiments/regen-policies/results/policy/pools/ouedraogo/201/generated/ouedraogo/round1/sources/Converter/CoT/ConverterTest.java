package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConverterTest {

    /**
     * Simple concrete implementation of the abstract Converter class for testing.
     * It works with {@code String} events and appends “-converted” to non‑null
     * inputs. A {@code null} event is converted to the literal string “null”.
     */
    private static class TestStringConverter extends Converter<String> {
        @Override
        public String convert(String event) {
            return (event == null) ? "null" : event + "-converted";
        }
    }

    /**
     * 1. List of public methods (extracted from the source):
     *
     *    - public abstract String convert(E event)
     *    - public void write(StringBuilder buf, E event)
     *    - public final void setNext(Converter<E> next)
     *    - public final Converter<E> getNext()
     *
     * The tests below verify the normal behaviour as well as edge‑case and
     * exception scenarios for each of these methods.
     */

    // ------------------------------------------------------------------------
    // Basic functionality tests
    // ------------------------------------------------------------------------

    @Test
    public void testConvert_NormalInput() {
        TestStringConverter conv = new TestStringConverter();
        String result = conv.convert("abc");
        assertEquals("abc-converted", result);
    }

    @Test
    public void testWrite_AppendsConvertedValue() {
        TestStringConverter conv = new TestStringConverter();
        StringBuilder sb = new StringBuilder("prefix-");
        conv.write(sb, "data");
        assertEquals("prefix-data-converted", sb.toString());
    }

    @Test
    public void testSetNext_And_GetNext() {
        TestStringConverter first = new TestStringConverter();
        TestStringConverter second = new TestStringConverter();

        first.setNext(second);
        assertSame(second, first.getNext());
    }

    // ------------------------------------------------------------------------
    // Edge case / exception handling tests
    // ------------------------------------------------------------------------

    @Test(expected = IllegalStateException.class)
    public void testSetNext_AlreadySet_ThrowsException() {
        TestStringConverter first = new TestStringConverter();
        TestStringConverter second = new TestStringConverter();
        TestStringConverter third = new TestStringConverter();

        first.setNext(second);
        // second call must fail
        first.setNext(third);
    }

    @Test
    public void testSetNext_WithNull_IsAllowedOnce() {
        TestStringConverter conv = new TestStringConverter();

        // Setting null the first time should succeed
        conv.setNext(null);
        assertNull(conv.getNext());

        // Second attempt must throw IllegalStateException
        try {
            conv.setNext(null);
            fail("Expected IllegalStateException when setting next a second time");
        } catch (IllegalStateException e) {
            // expected
        }
    }

    @Test(expected = NullPointerException.class)
    public void testWrite_NullStringBuilder_ThrowsNPE() {
        TestStringConverter conv = new TestStringConverter();
        conv.write(null, "any");
    }

    @Test
    public void testConvert_NullEvent_ReturnsLiteralNullString() {
        TestStringConverter conv = new TestStringConverter();
        String result = conv.convert(null);
        assertEquals("null", result);
    }

    @Test
    public void testWrite_WithNullEvent_AppendsLiteralNull() {
        TestStringConverter conv = new TestStringConverter();
        StringBuilder sb = new StringBuilder();
        conv.write(sb, null);
        assertEquals("null", sb.toString());
    }

    @Test
    public void testWrite_EmptyStringBuilder_AppendsOnlyConvertedValue() {
        TestStringConverter conv = new TestStringConverter();
        StringBuilder sb = new StringBuilder();
        conv.write(sb, "x");
        assertEquals("x-converted", sb.toString());
    }

    @Test
    public void testGetNext_WithoutSetting_ReturnsNull() {
        TestStringConverter conv = new TestStringConverter();
        assertNull(conv.getNext());
    }

    // ------------------------------------------------------------------------
    // Additional sanity checks (not strictly required but increase confidence)
    // ------------------------------------------------------------------------

    @Test
    public void testWrite_MultipleCalls_AccumulatesCorrectly() {
        TestStringConverter conv = new TestStringConverter();
        StringBuilder sb = new StringBuilder();
        conv.write(sb, "a");
        conv.write(sb, "b");
        conv.write(sb, "c");
        assertEquals("a-convertedb-convertedc-converted", sb.toString());
    }

    @Test
    public void testSetNext_ChainingMultipleConverters() {
        TestStringConverter first = new TestStringConverter();
        TestStringConverter second = new TestStringConverter();
        TestStringConverter third = new TestStringConverter();

        first.setNext(second);
        second.setNext(third);

        assertSame(second, first.getNext());
        assertSame(third, second.getNext());
        assertNull(third.getNext());
    }
}
