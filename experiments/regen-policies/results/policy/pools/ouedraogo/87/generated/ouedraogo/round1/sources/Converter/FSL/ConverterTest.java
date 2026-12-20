package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConverterTest {

    /**
     * Simple concrete implementation of the abstract {@link Converter} class.
     * It returns the {@code toString()} representation of the supplied event,
     * or the literal string {@code "null"} when the event itself is {@code null}.
     */
    private static class ToStringConverter extends Converter<Object> {
        @Override
        public String convert(Object event) {
            return event == null ? "null" : event.toString();
        }
    }

    @Test
    public void writeAppendsConvertedValue() {
        Converter<Object> converter = new ToStringConverter();
        StringBuilder sb = new StringBuilder("prefix-");
        converter.write(sb, "payload");
        assertEquals("prefix-payload", sb.toString());
    }

    @Test
    public void writeHandlesNullEventGracefully() {
        Converter<Object> converter = new ToStringConverter();
        StringBuilder sb = new StringBuilder();
        converter.write(sb, null);
        assertEquals("null", sb.toString());
    }

    @Test
    public void getNextReturnsNullByDefault() {
        Converter<Object> converter = new ToStringConverter();
        assertNull("Next converter should be null before it is set", converter.getNext());
    }

    @Test
    public void setNextAndGetNextWorkCorrectly() {
        Converter<Object> first = new ToStringConverter();
        Converter<Object> second = new ToStringConverter();

        first.setNext(second);
        assertSame("getNext should return the converter that was set", second, first.getNext());
    }

    @Test(expected = IllegalStateException.class)
    public void setNextThrowsWhenAlreadySet() {
        Converter<Object> first = new ToStringConverter();
        Converter<Object> second = new ToStringConverter();
        Converter<Object> third = new ToStringConverter();

        first.setNext(second);
        // This second call must fail
        first.setNext(third);
    }

    @Test
    public void setNextDoesNotAcceptMultipleAssignmentsEvenIfSameInstance() {
        Converter<Object> first = new ToStringConverter();
        Converter<Object> second = new ToStringConverter();

        first.setNext(second);
        try {
            first.setNext(second);
            fail("Expected IllegalStateException when setting next a second time");
        } catch (IllegalStateException e) {
            assertEquals("Next converter has been already set", e.getMessage());
        }
    }

    @Test
    public void writeDoesNotInteractWithNextConverter() {
        // First converter returns a fixed string
        Converter<Object> first = new Converter<Object>() {
            @Override
            public String convert(Object event) {
                return "first";
            }
        };
        // Second converter would return a different string if it were called
        Converter<Object> second = new Converter<Object>() {
            @Override
            public String convert(Object event) {
                return "second";
            }
        };
        first.setNext(second);

        StringBuilder sb = new StringBuilder();
        first.write(sb, new Object());
        // Only the first converter's output should be present
        assertEquals("first", sb.toString());
    }
}
