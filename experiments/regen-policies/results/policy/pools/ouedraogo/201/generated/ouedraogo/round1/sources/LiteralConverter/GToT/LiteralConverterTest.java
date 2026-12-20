package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;

public class LiteralConverterTest {

    /** 
     * Basic functionality: convert should return the literal supplied at construction,
     * regardless of the event object passed.
     */
    @Test
    public void testConvertReturnsLiteral() {
        LiteralConverter<String> converter = new LiteralConverter<>("hello world");
        assertEquals("hello world", converter.convert("any event"));
    }

    /**
     * The event argument is ignored; passing null must not cause a NullPointerException.
     */
    @Test
    public void testConvertIgnoresInputIncludingNull() {
        LiteralConverter<Integer> converter = new LiteralConverter<>("fixed literal");
        assertEquals("fixed literal", converter.convert(42));
        assertEquals("fixed literal", converter.convert(null));
    }

    /**
     * When the literal supplied to the constructor is null, convert should return null.
     */
    @Test
    public void testConvertWithNullLiteral() {
        LiteralConverter<Object> converter = new LiteralConverter<>(null);
        assertNull(converter.convert(new Object()));
        assertNull(converter.convert(null));
    }

    /**
     * Empty string literal should be returned unchanged.
     */
    @Test
    public void testConvertWithEmptyStringLiteral() {
        LiteralConverter<String> converter = new LiteralConverter<>("");
        assertEquals("", converter.convert("does not matter"));
    }

    /**
     * Literal containing whitespace, line breaks and Unicode characters must be preserved.
     */
    @Test
    public void testConvertWithSpecialCharacters() {
        String special = "line1\nline2\t\u2603"; // includes newline, tab and a snowman
        LiteralConverter<Object> converter = new LiteralConverter<>(special);
        assertEquals(special, converter.convert(null));
    }

    /**
     * Verify that the generic type parameter does not affect the behaviour.
     */
    @Test
    public void testConvertWithVariousGenericTypes() {
        LiteralConverter<String> stringConverter = new LiteralConverter<>("string literal");
        assertEquals("string literal", stringConverter.convert("event"));

        LiteralConverter<Integer> intConverter = new LiteralConverter<>("int literal");
        assertEquals("int literal", intConverter.convert(123));

        LiteralConverter<Double> doubleConverter = new LiteralConverter<>("double literal");
        assertEquals("double literal", doubleConverter.convert(45.67));
    }
}
