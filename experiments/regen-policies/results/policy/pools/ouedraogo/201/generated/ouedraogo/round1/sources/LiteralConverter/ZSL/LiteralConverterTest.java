package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.LiteralConverter;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class LiteralConverterTest {

    /**
     * Verify that {@link LiteralConverter#convert(Object)} always returns the literal
     * supplied at construction time, regardless of the input event.
     */
    @Test
    public void testConvertReturnsLiteral() {
        String literal = "fixed literal";
        LiteralConverter<String> converter = new LiteralConverter<>(literal);

        // Different kinds of input events – all should be ignored.
        assertEquals(literal, converter.convert("any string"));
        assertEquals(literal, converter.convert(null));
        assertEquals(literal, converter.convert("another event"));
    }

    /**
     * The converter must correctly handle a {@code null} literal.
     */
    @Test
    public void testConvertWithNullLiteral() {
        LiteralConverter<Object> converter = new LiteralConverter<>(null);
        assertNull(converter.convert(new Object()));
        assertNull(converter.convert(null));
    }

    /**
     * When the literal is an empty string, {@code convert} should return the empty string.
     */
    @Test
    public void testConvertWithEmptyLiteral() {
        LiteralConverter<Integer> converter = new LiteralConverter<>("");
        assertEquals("", converter.convert(123));
    }

    /**
     * The inherited {@link Converter#write(StringBuilder, Object)} method should
     * append the result of {@code convert(event)} to the supplied {@link StringBuilder}.
     */
    @Test
    public void testWriteAppendsLiteral() {
        String literal = "write-test";
        LiteralConverter<Object> converter = new LiteralConverter<>(literal);
        StringBuilder sb = new StringBuilder();

        converter.write(sb, new Object()); // event is ignored
        assertEquals(literal, sb.toString());
    }

    /**
     * If the {@link StringBuilder} already contains data, {@code write} must
     * append the literal after the existing content.
     */
    @Test
    public void testWriteAppendsToExistingBuilder() {
        String literal = "tail";
        LiteralConverter<String> converter = new LiteralConverter<>(literal);
        StringBuilder sb = new StringBuilder("head-");

        converter.write(sb, "ignored");
        assertEquals("head-" + literal, sb.toString());
    }

    /**
     * Verify the default state of the {@code next} reference – it should be {@code null}
     * before any call to {@link Converter#setNext(Converter)}.
     */
    @Test
    public void testInitialNextIsNull() {
        LiteralConverter<String> converter = new LiteralConverter<>("x");
        assertNull(converter.getNext());
    }

    /**
     * The {@code setNext} / {@code getNext} pair should correctly store and retrieve
     * another {@link Converter} instance.
     */
    @Test
    public void testSetNextAndGetNext() {
        LiteralConverter<String> first = new LiteralConverter<>("first");
        LiteralConverter<String> second = new LiteralConverter<>("second");

        // link the converters
        first.setNext(second);

        // retrieval must give the exact same instance
        assertSame(second, first.getNext());
    }

    /**
     * Setting {@code next} to {@code null} must clear the reference.
     */
    @Test
    public void testSetNextWithNull() {
        LiteralConverter<Integer> converter = new LiteralConverter<>("null-test");
        converter.setNext(new LiteralConverter<>("temp"));
        // now clear it
        converter.setNext(null);
        assertNull(converter.getNext());
    }
}
