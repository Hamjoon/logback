package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.LiteralConverter;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class LiteralConverterTest {

    /** 
     * Extracted public API of {@link LiteralConverter}:
     * <ul>
     *   <li>public LiteralConverter(String literal)</li>
     *   <li>public String convert(E o)</li>
     *   <li>public void write(StringBuilder buf, E event)          (inherited)</li>
     *   <li>public final void setNext(Converter<E> next)          (inherited)</li>
     *   <li>public final Converter<E> getNext()                  (inherited)</li>
     * </ul>
     */

    // -------------------------------------------------------------------------
    // Basic functionality tests
    // -------------------------------------------------------------------------

    @Test
    public void testConvertReturnsProvidedLiteral() {
        LiteralConverter<Object> converter = new LiteralConverter<>("hello world");
        String result = converter.convert(new Object()); // argument should be ignored
        assertEquals("hello world", result);
    }

    @Test
    public void testConvertIgnoresInputObject() {
        LiteralConverter<String> converter = new LiteralConverter<>("constant");
        // Pass different kinds of objects – the result must stay the same
        assertEquals("constant", converter.convert("any string"));
        assertEquals("constant", converter.convert(null));
        assertEquals("constant", converter.convert(""));
    }

    @Test
    public void testConvertWithEmptyLiteral() {
        LiteralConverter<Object> converter = new LiteralConverter<>("");
        assertEquals("", converter.convert(new Object()));
    }

    @Test
    public void testConvertWithNullLiteral() {
        LiteralConverter<Object> converter = new LiteralConverter<>(null);
        // The contract does not forbid null, so we expect a null return value
        assertNull(converter.convert(new Object()));
    }

    // -------------------------------------------------------------------------
    // Edge‑case / exception handling tests for inherited methods
    // -------------------------------------------------------------------------

    @Test
    public void testSetAndGetNextConverter() {
        LiteralConverter<Object> first = new LiteralConverter<>("first");
        LiteralConverter<Object> second = new LiteralConverter<>("second");

        // setNext should store the reference
        first.setNext(second);
        Converter<Object> retrieved = first.getNext();

        assertSame("getNext should return the exact instance passed to setNext", second, retrieved);
        // The next converter's own convert result should still be its literal
        assertEquals("second", retrieved.convert(new Object()));
    }

    @Test
    public void testSetNextWithNullClearsReference() {
        LiteralConverter<Object> converter = new LiteralConverter<>("solo");
        converter.setNext(null);
        assertNull("getNext should return null after setting null", converter.getNext());
    }

    @Test
    public void testWriteDoesNotThrowAndAppendsLiteral() {
        // The concrete implementation of write() lives in the abstract base class.
        // We only verify that invoking it does not raise an exception and that it
        // appends the literal to the supplied StringBuilder (the behaviour defined
        // by Converter.write in the real library).
        LiteralConverter<Object> converter = new LiteralConverter<>("payload");
        StringBuilder sb = new StringBuilder();

        // The method is expected to be safe for any event object, including null
        converter.write(sb, null);
        assertThat(sb.toString(), is("payload"));
    }
}
