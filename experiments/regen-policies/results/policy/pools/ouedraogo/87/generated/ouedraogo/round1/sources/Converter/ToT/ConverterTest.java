package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ConverterTest {

    /**
     * Simple concrete implementation of the abstract {@link Converter} class.
     * It just returns the supplied event (a {@link String}) unchanged.
     */
    private static class IdentityStringConverter extends Converter<String> {
        @Override
        public String convert(String event) {
            // Treat {@code null} as the literal string "null" so that the
            // {@code write} method never throws a NPE when appending.
            return event == null ? "null" : event;
        }
    }

    /**
     * Verify that {@link Converter#write(java.lang.StringBuilder, Object)} appends
     * the result of {@link Converter#convert(Object)} to the supplied buffer.
     */
    @Test
    public void write_appendsConvertedString() {
        Converter<String> converter = new IdentityStringConverter();

        StringBuilder sb = new StringBuilder("prefix-");
        converter.write(sb, "payload");

        // Expected: original prefix + result of convert("payload")
        assertEquals("prefix-payload", sb.toString());
    }

    /**
     * Ensure that {@code write} works correctly when the input buffer is empty
     * and when the event is {@code null}.
     */
    @Test
    public void write_handlesEmptyBufferAndNullEvent() {
        Converter<String> converter = new IdentityStringConverter();

        StringBuilder sb = new StringBuilder();
        converter.write(sb, null);

        // Our {@code convert} implementation returns the literal "null"
        assertEquals("null", sb.toString());
    }

    /**
     * Test the normal chaining behaviour: {@code setNext} stores the supplied
     * converter and {@code getNext} returns it.
     */
    @Test
    public void setNext_and_getNext_workCorrectly() {
        Converter<String> first = new IdentityStringConverter();
        Converter<String> second = new IdentityStringConverter();

        // initially there is no next converter
        assertThat(first.getNext(), is(nullValue()));

        // set the next converter
        first.setNext(second);
        assertSame(second, first.getNext());
    }

    /**
     * Verify that attempting to set the next converter more than once results
     * in an {@link IllegalStateException}.
     */
    @Test(expected = IllegalStateException.class)
    public void setNext_throwsWhenAlreadySet() {
        Converter<String> first = new IdentityStringConverter();
        Converter<String> second = new IdentityStringConverter();
        Converter<String> third = new IdentityStringConverter();

        first.setNext(second);
        // second call must fail
        first.setNext(third);
    }

    /**
     * Confirm that {@code setNext(null)} is allowed (the contract does not forbid it)
     * and that {@code getNext()} subsequently returns {@code null}.
     */
    @Test
    public void setNext_allowsNull() {
        Converter<String> first = new IdentityStringConverter();

        // setNext with null should succeed because the field is still null
        first.setNext(null);
        assertThat(first.getNext(), is(nullValue()));
    }
}
