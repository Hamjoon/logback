package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.LiteralConverter;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Unit tests for {@link LiteralConverter}.
 *
 * The tests cover:
 * <ul>
 *   <li>Correct storage of the literal passed to the constructor.</li>
 *   <li>Behaviour of {@code convert(..)} for various input values and generic types.</li>
 *   <li>Interaction with the {@code Converter} chaining API (setNext / getNext).</li>
 *   <li>Edge cases such as {@code null} literals and {@code null} next converters.</li>
 * </ul>
 */
public class LiteralConverterTest {

    /**
     * Verify that the constructor stores the literal exactly as provided.
     */
    @Test
    public void testConstructorAssignsLiteral() {
        String literal = "TestLiteral";
        LiteralConverter<Object> converter = new LiteralConverter<>(literal);
        // The field is package‑private, so we can access it directly.
        assertEquals("Literal field should match constructor argument", literal, converter.literal);
    }

    /**
     * The {@code convert} method must always return the stored literal,
     * regardless of the event object supplied (including {@code null}).
     */
    @Test
    public void testConvertReturnsLiteralRegardlessOfInput() {
        String literal = "ConstantValue";
        LiteralConverter<Object> converter = new LiteralConverter<>(literal);

        // Various input objects
        assertEquals(literal, converter.convert(null));
        assertEquals(literal, converter.convert(new Object()));
        assertEquals(literal, converter.convert("any string"));
        assertEquals(literal, converter.convert(12345));
        assertEquals(literal, converter.convert(new int[]{1, 2, 3}));
    }

    /**
     * A {@code null} literal is a valid scenario – the converter should
     * simply return {@code null} when {@code convert} is invoked.
     */
    @Test
    public void testConvertWithNullLiteral() {
        LiteralConverter<Object> converter = new LiteralConverter<>(null);
        assertNull("Converter should return null when literal is null", converter.convert(new Object()));
        assertNull("Converter should return null even for null event", converter.convert(null));
    }

    /**
     * Verify that {@code setNext} and {@code getNext} correctly maintain the
     * reference to the next {@link Converter} in the chain.
     */
    @Test
    public void testSetNextAndGetNext() {
        LiteralConverter<Object> first = new LiteralConverter<>("first");
        LiteralConverter<Object> second = new LiteralConverter<>("second");

        // Initially there is no next converter.
        assertNull("Next converter should be null before setting", first.getNext());

        // Set and retrieve the next converter.
        first.setNext(second);
        assertSame("getNext should return the exact instance set via setNext", second, first.getNext());

        // Chaining further
        LiteralConverter<Object> third = new LiteralConverter<>("third");
        second.setNext(third);
        assertSame("Second's next should be third", third, second.getNext());
    }

    /**
     * Setting a {@code null} next converter should be allowed and
     * {@code getNext} must subsequently return {@code null}.
     */
    @Test
    public void testSetNextWithNull() {
        LiteralConverter<Object> converter = new LiteralConverter<>("solo");
        converter.setNext(null);
        assertNull("After setting null, getNext should return null", converter.getNext());
    }

    /**
     * Ensure that multiple instances maintain independent state.
     */
    @Test
    public void testMultipleInstancesIndependence() {
        LiteralConverter<Object> a = new LiteralConverter<>("A");
        LiteralConverter<Object> b = new LiteralConverter<>("B");

        assertEquals("A", a.convert(null));
        assertEquals("B", b.convert(null));

        // Chain a -> b and verify that each still returns its own literal.
        a.setNext(b);
        assertEquals("A", a.convert(null));
        assertEquals("B", b.convert(null));
        assertSame(b, a.getNext());
    }

    /**
     * Demonstrate that the generic type does not affect the behaviour.
     */
    @Test
    public void testGenericTypeIrrelevance() {
        // Using a specific generic type (String)
        LiteralConverter<String> stringConverter = new LiteralConverter<>("StringLiteral");
        assertEquals("StringLiteral", stringConverter.convert("anyString"));
        assertEquals("StringLiteral", stringConverter.convert(null));

        // Using a different generic type (Integer)
        LiteralConverter<Integer> intConverter = new LiteralConverter<>("IntLiteral");
        assertEquals("IntLiteral", intConverter.convert(42));
        assertEquals("IntLiteral", intConverter.convert(null));
    }
}
