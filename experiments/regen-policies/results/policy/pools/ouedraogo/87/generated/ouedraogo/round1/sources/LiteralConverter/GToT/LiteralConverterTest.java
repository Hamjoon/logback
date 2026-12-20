package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class LiteralConverterTest {

    /**
     * List of public methods (including inherited) for reference:
     *  - LiteralConverter(String literal)               // constructor
     *  - String convert(E o)                            // overrides abstract method
     *  - void write(StringBuilder buf, E event)        // inherited (no override)
     *  - final void setNext(Converter<E> next)         // inherited
     *  - final Converter<E> getNext()                  // inherited
     */

    /**
     * Basic test: verify that the literal passed to the constructor is returned
     * unchanged by convert(), regardless of the input argument.
     */
    @Test
    public void testConvertReturnsLiteral() {
        String literal = "STATIC_TEXT";
        LiteralConverter<Object> converter = new LiteralConverter<>(literal);

        // Input can be any object; it should be ignored.
        assertEquals(literal, converter.convert(new Object()));
        assertEquals(literal, converter.convert(null));
        assertEquals(literal, converter.convert("any string"));
    }

    /**
     * Edge case: constructor receives a null literal.
     * The convert method should return null (the stored literal) without throwing.
     */
    @Test
    public void testNullLiteral() {
        LiteralConverter<Object> converter = new LiteralConverter<>(null);
        assertNull("convert should return null when literal is null", converter.convert(new Object()));
        assertNull("convert should return null even when input is null", converter.convert(null));
    }

    /**
     * Verify that the generic type parameter does not affect behaviour.
     * We instantiate the converter with different type arguments and ensure
     * convert still returns the stored literal.
     */
    @Test
    public void testGenericTypeVariations() {
        LiteralConverter<String> stringConverter = new LiteralConverter<>("stringLiteral");
        assertEquals("stringLiteral", stringConverter.convert("inputString"));

        LiteralConverter<Integer> intConverter = new LiteralConverter<>("intLiteral");
        assertEquals("intLiteral", intConverter.convert(123));

        LiteralConverter<CustomEvent> customConverter = new LiteralConverter<>("customLiteral");
        assertEquals("customLiteral", customConverter.convert(new CustomEvent("payload")));
    }

    /**
     * Verify inherited methods do not interfere with the core behaviour.
     * The write method should append the literal to the supplied StringBuilder.
     */
    @Test
    public void testWriteAppendsLiteral() {
        String literal = "WRITE_ME";
        LiteralConverter<Object> converter = new LiteralConverter<>(literal);
        StringBuilder sb = new StringBuilder("prefix-");
        converter.write(sb, new Object()); // write is defined in Converter
        assertEquals("prefix-WRITE_ME", sb.toString());
    }

    /**
     * Verify that setNext/getNext work as defined in the abstract base class.
     * Even though LiteralConverter does not use the chain, the methods should
     * correctly store and retrieve the next converter.
     */
    @Test
    public void testSetNextAndGetNext() {
        LiteralConverter<Object> head = new LiteralConverter<>("head");
        LiteralConverter<Object> next = new LiteralConverter<>("next");

        head.setNext(next);
        Converter<Object> retrieved = head.getNext();

        assertSame("getNext should return the exact instance passed to setNext", next, retrieved);
    }

    // Simple custom event class used for generic type testing
    private static class CustomEvent {
        private final String payload;
        CustomEvent(String payload) {
            this.payload = payload;
        }
        public String getPayload() {
            return payload;
        }
    }
}
