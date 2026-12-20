package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConverterTest {

    /**
     * Simple concrete implementation of the abstract Converter class.
     * It converts the event to a string, returning the literal "null"
     * when the supplied event is {@code null}.
     */
    private static class SimpleConverter extends Converter<Object> {
        @Override
        public String convert(Object event) {
            return (event == null) ? "null" : event.toString();
        }
    }

    /* --------------------------------------------------------------------- */
    /*  Basic functionality tests                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void write_AppendsConvertedString() {
        SimpleConverter conv = new SimpleConverter();
        StringBuilder buf = new StringBuilder();
        String event = "hello";

        conv.write(buf, event);

        assertEquals("hello", buf.toString());
    }

    @Test
    public void write_AppendsStringWhenEventIsNull() {
        SimpleConverter conv = new SimpleConverter();
        StringBuilder buf = new StringBuilder();

        conv.write(buf, null);

        assertEquals("null", buf.toString());
    }

    @Test
    public void setNext_And_getNext_WorkAsExpected() {
        SimpleConverter first = new SimpleConverter();
        SimpleConverter second = new SimpleConverter();

        first.setNext(second);

        assertSame(second, first.getNext());
    }

    @Test
    public void getNext_ReturnsNullWhenNotSet() {
        SimpleConverter conv = new SimpleConverter();
        assertNull(conv.getNext());
    }

    @Test
    public void setNext_AllowsNullArgument() {
        SimpleConverter conv = new SimpleConverter();
        conv.setNext(null);               // should not throw
        assertNull(conv.getNext());
    }

    /* --------------------------------------------------------------------- */
    /*  Exception / edge‑case tests                                           */
    /* --------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void write_ThrowsNPE_WhenBufferIsNull() {
        SimpleConverter conv = new SimpleConverter();
        conv.write(null, "anything"); // NPE expected
    }

    @Test(expected = IllegalStateException.class)
    public void setNext_ThrowsWhenAlreadySet() {
        SimpleConverter first = new SimpleConverter();
        SimpleConverter second = new SimpleConverter();
        SimpleConverter third = new SimpleConverter();

        first.setNext(second);   // first assignment – ok
        first.setNext(third);    // second assignment – must fail
    }

    /* --------------------------------------------------------------------- */
    /*  Additional sanity checks (using Hamcrest for illustration)           */
    /* --------------------------------------------------------------------- */

    @Test
    public void write_UsesConvertResultInBuffer() {
        SimpleConverter conv = new SimpleConverter();
        StringBuilder buf = new StringBuilder("prefix-");
        conv.write(buf, 12345); // 12345 -> "12345"

        assertThat(buf.toString(), startsWith("prefix-"));
        assertThat(buf.toString(), endsWith("12345"));
    }
}
