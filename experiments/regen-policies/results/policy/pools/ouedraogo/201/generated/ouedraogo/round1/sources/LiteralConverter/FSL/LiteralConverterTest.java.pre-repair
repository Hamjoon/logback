package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.LiteralConverter;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Comprehensive tests for {@link LiteralConverter}.
 */
public class LiteralConverterTest {

    /**
     * Verify that {@link LiteralConverter#convert(Object)} always returns the literal
     * supplied at construction time, regardless of the input argument (including {@code null}).
     */
    @Test
    public void testConvertIgnoresInput() {
        // String generic type
        LiteralConverter<String> stringConv = new LiteralConverter<>("fixedLiteral");
        assertEquals("fixedLiteral", stringConv.convert(null));
        assertEquals("fixedLiteral", stringConv.convert("anyString"));
        assertEquals("fixedLiteral", stringConv.convert("anotherString"));

        // Integer generic type
        LiteralConverter<Integer> intConv = new LiteralConverter<>("numberLiteral");
        assertEquals("numberLiteral", intConv.convert(0));
        assertEquals("numberLiteral", intConv.convert(12345));
        assertEquals("numberLiteral", intConv.convert(null));
    }

    /**
     * The literal field is package‑private, therefore the test class (being in the same
     * package) can modify it directly. After mutation, {@code convert} should reflect the
     * new value.
     */
    @Test
    public void testLiteralFieldCanBeMutated() {
        LiteralConverter<Object> conv = new LiteralConverter<>("initial");
        assertEquals("initial", conv.convert(new Object()));

        // Directly change the field
        conv.literal = "changed";
        assertEquals("changed", conv.convert(new Object()));

        // Change to an empty string
        conv.literal = "";
        assertEquals("", conv.convert(new Object()));
    }

    /**
     * The constructor should accept {@code null} literals and {@code convert} must
     * return {@code null} in that case.
     */
    @Test
    public void testConstructorWithNullLiteral() {
        LiteralConverter<Object> conv = new LiteralConverter<>(null);
        assertNull(conv.convert(new Object()));
        assertNull(conv.convert(null));
    }

    /**
     * Verify that the inherited {@code setNext} / {@code getNext} methods work as
     * specified in {@link Converter}. The next element should be stored and
     * retrievable unchanged.
     */
    @Test
    public void testSetNextAndGetNext() {
        LiteralConverter<String> first = new LiteralConverter<>("first");
        LiteralConverter<String> second = new LiteralConverter<>("second");

        // Initially there is no next converter
        assertNull(first.getNext());

        // Set the next converter and verify
        first.setNext(second);
        assertSame(second, first.getNext());

        // Chaining more than one level
        LiteralConverter<String> third = new LiteralConverter<>("third");
        second.setNext(third);
        assertSame(third, second.getNext());
    }

    /**
     * The default implementation of {@link Converter#write(StringBuilder, Object)}
     * appends the result of {@code convert(event)} to the supplied {@link StringBuilder}
     * and then delegates to the next converter (if any). This test asserts that behaviour
     * for a single converter and for a two‑element chain.
     */
    @Test
    public void testWriteAppendsLiteralAndRespectsChain() {
        // Single converter
        LiteralConverter<String> lone = new LiteralConverter<>("LONE");
        StringBuilder sb = new StringBuilder();
        lone.write(sb, "anyEvent");
        assertEquals("LONE", sb.toString());

        // Two converters in a chain: "HEAD" followed by "TAIL"
        LiteralConverter<String> head = new LiteralConverter<>("HEAD");
        LiteralConverter<String> tail = new LiteralConverter<>("TAIL");
        head.setNext(tail);

        StringBuilder chainSb = new StringBuilder();
        head.write(chainSb, "event");
        assertEquals("HEADTAIL", chainSb.toString());
    }

    /**
     * Ensure that {@code write} works correctly when the literal is {@code null}.
     * The expected behaviour is that {@code null} is appended as the string "null".
     */
    @Test
    public void testWriteWithNullLiteral() {
        LiteralConverter<Object> conv = new LiteralConverter<>(null);
        StringBuilder sb = new StringBuilder();
        conv.write(sb, new Object());
        // StringBuilder.append(null) results in the string "null"
        assertEquals("null", sb.toString());
    }

    /**
     * Verify that the generic type parameter does not affect the behaviour of the
     * converter. The same instance should work for any type of event object.
     */
    @Test
    public void testGenericTypeIrrelevance() {
        // Use a literal that looks like a number, but the generic type is String
        LiteralConverter<String> stringConv = new LiteralConverter<>("12345");
        assertEquals("12345", stringConv.convert("ignored"));

        // Same instance used with an Integer event (type erasure makes this legal)
        @SuppressWarnings("unchecked")
        LiteralConverter rawConv = stringConv; // raw type to bypass compile‑time check
        assertEquals("12345", rawConv.convert(999));
    }
}
