package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConverterTest {

    /** Simple concrete implementation that upper‑cases a String event. */
    private static class UpperCaseConverter extends Converter<String> {
        @Override
        public String convert(String event) {
            return event == null ? "null" : event.toUpperCase();
        }
    }

    /** Simple concrete implementation that returns String.valueOf(event). */
    private static class ToStringConverter<E> extends Converter<E> {
        @Override
        public String convert(E event) {
            return String.valueOf(event);
        }
    }

    /** Concrete implementation that always returns the constant "END". */
    private static class EndConverter extends Converter<Integer> {
        @Override
        public String convert(Integer event) {
            return "END";
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    public void writeAppendsConvertedString() {
        Converter<String> conv = new UpperCaseConverter();
        StringBuilder sb = new StringBuilder("prefix-");
        conv.write(sb, "test");
        assertEquals("prefix-TEST", sb.toString());
    }

    @Test
    public void writeHandlesNullEventGracefully() {
        Converter<String> conv = new UpperCaseConverter();
        StringBuilder sb = new StringBuilder();
        conv.write(sb, null);
        assertEquals("null", sb.toString());
    }

    @Test
    public void getNextIsNullBeforeSetting() {
        Converter<String> conv = new UpperCaseConverter();
        assertNull(conv.getNext());
    }

    @Test
    public void setNextAndGetNextWork() {
        Converter<String> first = new UpperCaseConverter();
        Converter<String> second = new UpperCaseConverter();
        first.setNext(second);
        assertSame(second, first.getNext());
    }

    @Test
    public void setNextThrowsWhenAlreadySet() {
        Converter<String> first = new UpperCaseConverter();
        Converter<String> second = new UpperCaseConverter();
        Converter<String> third = new UpperCaseConverter();

        first.setNext(second);
        try {
            first.setNext(third);
            fail("Expected IllegalStateException when setting next twice");
        } catch (IllegalStateException e) {
            assertEquals("Next converter has been already set", e.getMessage());
        }
    }

    @Test
    public void chainingMultipleConvertersWritesSequentially() {
        // Chain three converters that all work with Integer events.
        Converter<Integer> first  = new ToStringConverter<>();
        Converter<Integer> second = new ToStringConverter<>();
        Converter<Integer> third  = new EndConverter();

        first.setNext(second);
        second.setNext(third);

        StringBuilder sb = new StringBuilder();
        Integer event = 42;

        // Walk the chain manually, invoking write on each converter.
        for (Converter<Integer> cur = first; cur != null; cur = (Converter<Integer>) cur.getNext()) {
            cur.write(sb, event);
        }

        // Expected: "42" from first, "42" from second, and "END" from third.
        assertEquals("4242END", sb.toString());
    }
}
