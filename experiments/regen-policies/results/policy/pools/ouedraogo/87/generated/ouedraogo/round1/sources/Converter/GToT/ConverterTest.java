package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConverterTest {

    /** Concrete implementation of the abstract Converter for testing purposes */
    private static class TestStringConverter extends Converter<String> {
        @Override
        public String convert(String event) {
            // deterministic behaviour – upper‑case or the literal "null"
            return event == null ? "null" : event.toUpperCase();
        }
    }

    /* ---------- basic functionality tests ---------- */

    @Test
    public void testConvert_nonNull() {
        Converter<String> c = new TestStringConverter();
        assertEquals("HELLO", c.convert("hello"));
    }

    @Test
    public void testConvert_null() {
        Converter<String> c = new TestStringConverter();
        assertEquals("null", c.convert(null));
    }

    @Test
    public void testWrite_appendsConvertedText() {
        Converter<String> c = new TestStringConverter();
        StringBuilder sb = new StringBuilder("prefix-");
        c.write(sb, "data");
        assertEquals("prefix-DATA", sb.toString());
    }

    @Test
    public void testWrite_withNullEvent() {
        Converter<String> c = new TestStringConverter();
        StringBuilder sb = new StringBuilder();
        c.write(sb, null);               // should not throw
        assertEquals("null", sb.toString());
    }

    @Test
    public void testSetNext_andGetNext() {
        TestStringConverter first = new TestStringConverter();
        TestStringConverter second = new TestStringConverter();
        first.setNext(second);
        assertSame(second, first.getNext());
    }

    @Test
    public void testGetNext_initiallyNull() {
        Converter<String> c = new TestStringConverter();
        assertNull(c.getNext());
    }

    /* ---------- edge‑case / exception tests ---------- */

    @Test
    public void testSetNext_twiceThrowsIllegalStateException() {
        TestStringConverter first = new TestStringConverter();
        TestStringConverter second = new TestStringConverter();
        TestStringConverter third = new TestStringConverter();

        first.setNext(second);
        try {
            first.setNext(third);
            fail("Expected IllegalStateException when setting next twice");
        } catch (IllegalStateException ise) {
            assertEquals("Next converter has been already set", ise.getMessage());
        }
    }

    @Test
    public void testWrite_nullStringBuilderThrowsNPE() {
        Converter<String> c = new TestStringConverter();
        try {
            c.write(null, "anything");
            fail("Expected NullPointerException when StringBuilder is null");
        } catch (NullPointerException npe) {
            // expected
        }
    }
}
