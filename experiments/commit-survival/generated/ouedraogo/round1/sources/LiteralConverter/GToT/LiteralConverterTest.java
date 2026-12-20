package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.LiteralConverter;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class LiteralConverterTest {

    /*** 1. Verify that the constructor stores the literal correctly ***/
    @Test
    public void testConstructorStoresLiteral() {
        String literal = "Hello World";
        LiteralConverter<Object> lc = new LiteralConverter<>(literal);
        // The only way to observe the stored literal is via convert()
        assertEquals(literal, lc.convert(null));
    }

    /*** 2. Convert should always return the literal, ignoring the input ***/
    @Test
    public void testConvertReturnsLiteralIgnoringInput() {
        String literal = "static text";
        LiteralConverter<Object> lc = new LiteralConverter<>(literal);

        assertEquals(literal, lc.convert(new Object()));
        assertEquals(literal, lc.convert(null));
        assertEquals(literal, lc.convert("any string"));
        assertEquals(literal, lc.convert(12345));
    }

    /*** 3. Constructor with a null literal should be allowed and convert() should return null ***/
    @Test
    public void testConstructorWithNullLiteral() {
        LiteralConverter<Object> lc = new LiteralConverter<>(null);
        assertNull(lc.convert(new Object()));
        assertNull(lc.convert(null));
    }

    /*** 4. Empty string literal handling ***/
    @Test
    public void testEmptyLiteral() {
        LiteralConverter<Object> lc = new LiteralConverter<>("");
        assertEquals("", lc.convert(new Object()));
        assertEquals("", lc.convert(null));
    }

    /*** 5. Very large literal (stress test) ***/
    @Test
    public void testLargeLiteral() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 10_000; i++) {
            sb.append("x");
        }
        String largeLiteral = sb.toString();
        LiteralConverter<Object> lc = new LiteralConverter<>(largeLiteral);
        assertEquals(largeLiteral, lc.convert(new Object()));
    }

    /*** 6. setNext/getNext inherited from Converter should link converters correctly ***/
    @Test
    public void testSetNextAndGetNext() {
        LiteralConverter<Object> first = new LiteralConverter<>("first");
        LiteralConverter<Object> second = new LiteralConverter<>("second");

        // Link the two converters
        first.setNext(second);

        // Verify that getNext returns the exact instance we set
        assertThat(first.getNext(), is((Converter<Object>) second));
    }

    /*** 7. setNext with null should clear the next reference ***/
    @Test
    public void testSetNextWithNull() {
        LiteralConverter<Object> lc = new LiteralConverter<>("test");
        lc.setNext(null);
        assertNull(lc.getNext());
    }

    /*** 8. Verify that convert does not throw when the event argument is null ***/
    @Test
    public void testConvertWithNullEventDoesNotThrow() {
        LiteralConverter<Object> lc = new LiteralConverter<>("no-event");
        // No exception should be thrown
        assertEquals("no-event", lc.convert(null));
    }
}
