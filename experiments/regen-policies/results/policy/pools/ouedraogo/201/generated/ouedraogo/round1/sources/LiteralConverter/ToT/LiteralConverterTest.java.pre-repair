package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.LiteralConverter;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class LiteralConverterTest {

    /**
     * Verify that the constructor correctly stores the provided literal,
     * even when it is an empty string or {@code null}.
     */
    @Test
    public void testConstructorStoresLiteral() {
        // regular non‑empty literal
        LiteralConverter<Object> lc1 = new LiteralConverter<>("hello");
        assertThat(lc1.literal, is("hello"));

        // empty literal
        LiteralConverter<Object> lc2 = new LiteralConverter<>("");
        assertThat(lc2.literal, is(""));

        // null literal – the class does not guard against null, so it should be stored as‑is
        LiteralConverter<Object> lc3 = new LiteralConverter<>(null);
        assertNull(lc3.literal);
    }

    /**
     * {@code convert(..)} must always return the literal that was supplied at construction,
     * irrespective of the event argument (including {@code null}).
     */
    @Test
    public void testConvertIgnoresEventAndReturnsLiteral() {
        LiteralConverter<String> converter = new LiteralConverter<>("fixed");

        // event is a normal string
        assertEquals("fixed", converter.convert("any event"));

        // event is null
        assertEquals("fixed", converter.convert(null));

        // event is a completely different type (using raw type to bypass generics)
        @SuppressWarnings("unchecked")
        LiteralConverter rawConverter = new LiteralConverter<>("raw literal");
        assertEquals("raw literal", rawConverter.convert(new Object()));
    }

    /**
     * When the literal stored in the converter is {@code null}, {@code convert(..)} must
     * return {@code null} regardless of the supplied event.
     */
    @Test
    public void testConvertReturnsNullWhenLiteralIsNull() {
        LiteralConverter<Integer> nullLiteralConverter = new LiteralConverter<>(null);
        assertNull(nullLiteralConverter.convert(123));
        assertNull(nullLiteralConverter.convert(null));
    }

    /**
     * The {@code Converter} base class provides a linked‑list like chaining mechanism.
     * Verify that {@code setNext} and {@code getNext} work as expected with a real
     * {@code LiteralConverter} instance used as the next element.
     */
    @Test
    public void testNextLinkage() {
        LiteralConverter<String> first = new LiteralConverter<>("first");
        LiteralConverter<String> second = new LiteralConverter<>("second");

        // initially there is no next converter
        assertNull(first.getNext());

        // link the second converter
        first.setNext(second);
        assertSame(second, first.getNext());

        // chaining further
        LiteralConverter<String> third = new LiteralConverter<>("third");
        second.setNext(third);
        assertSame(third, second.getNext());
    }

    /**
     * Ensure that the inherited {@code write(StringBuilder, E)} method (which
     * delegates to {@code convert}) writes the literal to the supplied buffer.
     * The concrete implementation of {@code write} in {@code Converter} is not
     * shown, but the contract in Logback states that it appends the result of
     * {@code convert} to the buffer. This test validates that contract.
     */
    @Test
    public void testWriteAppendsLiteralToStringBuilder() {
        LiteralConverter<Object> converter = new LiteralConverter<>("payload");
        StringBuilder sb = new StringBuilder("prefix-");

        // The write method is defined in the abstract superclass; we can call it directly.
        converter.write(sb, new Object());

        // Expected result is the original content plus the literal.
        assertEquals("prefix-payload", sb.toString());
    }

    /**
     * Stress test with a very large literal to ensure no unexpected truncation
     * or performance issues in {@code convert} and {@code write}.
     */
    @Test
    public void testLargeLiteralHandling() {
        // build a 10 000‑character string
        StringBuilder large = new StringBuilder(10000);
        for (int i = 0; i < 10000; i++) {
            large.append('x');
        }
        String hugeLiteral = large.toString();

        LiteralConverter<Object> converter = new LiteralConverter<>(hugeLiteral);
        assertEquals(hugeLiteral, converter.convert(new Object()));

        StringBuilder sb = new StringBuilder();
        converter.write(sb, null);
        assertEquals(hugeLiteral, sb.toString());
        assertEquals(10000, sb.length());
    }
}
