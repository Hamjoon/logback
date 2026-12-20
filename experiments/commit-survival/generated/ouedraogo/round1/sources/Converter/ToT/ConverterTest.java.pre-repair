package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConverterTest {

    /**
     * Simple concrete implementation of the abstract Converter class.
     * It returns {@code String.valueOf(event)} which yields "null" for a null event.
     */
    private static class DummyConverter extends Converter<Object> {
        @Override
        public String convert(Object event) {
            return String.valueOf(event);
        }
    }

    /**
     * Verify that {@link Converter#write(StringBuilder, Object)} appends the result
     * of {@link Converter#convert(Object)} to the supplied buffer.
     */
    @Test
    public void testWriteAppendsConvertedValue() {
        DummyConverter converter = new DummyConverter();
        StringBuilder sb = new StringBuilder();

        // normal (non‑null) event
        converter.write(sb, "hello");
        assertEquals("hello", sb.toString());

        // subsequent call should continue appending
        converter.write(sb, "world");
        assertEquals("helloworld", sb.toString());

        // null event – convert returns the string "null"
        converter.write(sb, null);
        assertEquals("helloworldnull", sb.toString());
    }

    /**
     * Ensure that {@link Converter#write(StringBuilder, Object)} correctly handles
     * a converter that returns an empty string.
     */
    @Test
    public void testWriteWithEmptyConversionResult() {
        Converter<Object> emptyConverter = new Converter<Object>() {
            @Override
            public String convert(Object event) {
                return "";
            }
        };
        StringBuilder sb = new StringBuilder("prefix");
        emptyConverter.write(sb, "any");
        assertEquals("prefix", sb.toString()); // nothing appended
    }

    /**
     * Verify that {@link Converter#setNext(Converter)} stores the provided
     * converter and that {@link Converter#getNext()} returns the same instance.
     */
    @Test
    public void testSetAndGetNext() {
        DummyConverter first = new DummyConverter();
        DummyConverter second = new DummyConverter();

        // initially no next converter
        assertNull(first.getNext());

        // set once
        first.setNext(second);
        assertSame(second, first.getNext());

        // chaining further does not affect the first's next
        DummyConverter third = new DummyConverter();
        second.setNext(third);
        assertSame(third, second.getNext());
    }

    /**
     * Confirm that calling {@link Converter#setNext(Converter)} a second time
     * results in an {@link IllegalStateException}.
     */
    @Test(expected = IllegalStateException.class)
    public void testSetNextTwiceThrowsException() {
        DummyConverter first = new DummyConverter();
        DummyConverter second = new DummyConverter();
        DummyConverter third = new DummyConverter();

        first.setNext(second);
        // second call should fail
        first.setNext(third);
    }

    /**
     * Verify that {@link Converter#setNext(Converter)} accepts {@code null}
     * as a legitimate value when the field has not been set yet.
     */
    @Test
    public void testSetNextWithNullIsAllowedInitially() {
        DummyConverter converter = new DummyConverter();

        // Setting null should succeed because the field is still unset
        converter.setNext(null);
        assertNull(converter.getNext());
    }

    /**
     * Ensure that {@link Converter#getNext()} returns {@code null} when no
     * next converter has been assigned.
     */
    @Test
    public void testGetNextWhenUnsetReturnsNull() {
        DummyConverter converter = new DummyConverter();
        assertNull(converter.getNext());
    }
}
