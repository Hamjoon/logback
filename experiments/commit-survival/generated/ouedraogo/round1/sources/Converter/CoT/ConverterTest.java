package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConverterTest {

    /**
     * Simple concrete implementation of the abstract {@link Converter} class.
     * It works with {@link String} events and returns the upper‑cased value,
     * or the literal string “null” when the event itself is {@code null}.
     */
    private static class UpperCaseStringConverter extends Converter<String> {
        @Override
        public String convert(String event) {
            return event == null ? "null" : event.toUpperCase();
        }
    }

    /*** -----------------------------------------------------------------
     *  1. List of public methods (extracted from Converter)
     *  -----------------------------------------------------------------*/
    // public abstract String convert(E event)
    // public void write(StringBuilder buf, E event)
    // public final void setNext(Converter<E> next)
    // public final Converter<E> getNext()

    /*** -----------------------------------------------------------------
     *  2. Basic functionality tests
     *  -----------------------------------------------------------------*/

    @Test
    public void testConvert_upperCasesInput() {
        UpperCaseStringConverter conv = new UpperCaseStringConverter();
        assertEquals("HELLO", conv.convert("hello"));
    }

    @Test
    public void testConvert_nullInputReturnsLiteralNull() {
        UpperCaseStringConverter conv = new UpperCaseStringConverter();
        assertEquals("null", conv.convert(null));
    }

    @Test
    public void testWriteAppendsConvertedValue() {
        UpperCaseStringConverter conv = new UpperCaseStringConverter();
        StringBuilder sb = new StringBuilder("prefix-");
        conv.write(sb, "test");
        assertEquals("prefix-TEST", sb.toString());
    }

    @Test
    public void testWriteAppendsConvertedNull() {
        UpperCaseStringConverter conv = new UpperCaseStringConverter();
        StringBuilder sb = new StringBuilder("start:");
        conv.write(sb, null);
        assertEquals("start:null", sb.toString());
    }

    @Test
    public void testSetAndGetNext() {
        UpperCaseStringConverter first = new UpperCaseStringConverter();
        UpperCaseStringConverter second = new UpperCaseStringConverter();

        first.setNext(second);
        assertSame("getNext should return the instance set via setNext",
                second, first.getNext());
    }

    @Test
    public void testGetNextWhenNotSetReturnsNull() {
        UpperCaseStringConverter conv = new UpperCaseStringConverter();
        assertNull("Initially, next converter should be null", conv.getNext());
    }

    /*** -----------------------------------------------------------------
     *  3. Edge‑case / exception handling tests
     *  -----------------------------------------------------------------*/

    @Test(expected = IllegalStateException.class)
    public void testSetNextWhenAlreadySetThrows() {
        UpperCaseStringConverter first = new UpperCaseStringConverter();
        UpperCaseStringConverter second = new UpperCaseStringConverter();
        UpperCaseStringConverter third = new UpperCaseStringConverter();

        first.setNext(second);   // first assignment – OK
        first.setNext(third);    // second assignment – must throw
    }

    @Test(expected = NullPointerException.class)
    public void testWriteWithNullBufferThrowsNPE() {
        UpperCaseStringConverter conv = new UpperCaseStringConverter();
        // Passing a null StringBuilder should result in NPE when buf.append(...) is invoked
        conv.write(null, "any");
    }

    /*** -----------------------------------------------------------------
     *  4. Additional sanity checks using Hamcrest matchers
     *  -----------------------------------------------------------------*/

    @Test
    public void testWriteResultMatchesPattern() {
        UpperCaseStringConverter conv = new UpperCaseStringConverter();
        StringBuilder sb = new StringBuilder();
        conv.write(sb, "abc123");
        assertThat(sb.toString(), matchesPattern("[A-Z0-9]+"));
    }

    @Test
    public void testSetNextReturnsSameInstanceWhenChained() {
        UpperCaseStringConverter a = new UpperCaseStringConverter();
        UpperCaseStringConverter b = new UpperCaseStringConverter();
        UpperCaseStringConverter c = new UpperCaseStringConverter();

        a.setNext(b);
        b.setNext(c);

        assertSame(b, a.getNext());
        assertSame(c, b.getNext());
    }
}
