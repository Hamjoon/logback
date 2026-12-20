package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.LiteralConverter;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class LiteralConverterTest {

    /**
     * Verify that {@link LiteralConverter#convert(Object)} returns the literal
     * string supplied at construction time.
     */
    @Test
    public void testConvertReturnsLiteral() {
        String literal = "Hello, World!";
        LiteralConverter<Object> converter = new LiteralConverter<>(literal);
        assertEquals("convert() should return the literal supplied to the constructor",
                     literal, converter.convert(new Object()));
    }

    /**
     * The literal may be an empty string. The converter must still return it
     * unchanged.
     */
    @Test
    public void testConvertWithEmptyString() {
        LiteralConverter<Object> converter = new LiteralConverter<>("");
        assertEquals("Empty literal should be returned unchanged", "", converter.convert(null));
    }

    /**
     * The literal may be {@code null}. In that case {@code convert()} must
     * return {@code null} (the field is stored verbatim).
     */
    @Test
    public void testConvertWithNullLiteral() {
        LiteralConverter<Object> converter = new LiteralConverter<>(null);
        assertNull("convert() should return null when the literal is null", converter.convert(new Object()));
    }

    /**
     * The converter should consistently return the same instance (or {@code null})
     * on repeated calls.
     */
    @Test
    public void testConvertIsStableAcrossCalls() {
        String literal = "stable";
        LiteralConverter<Object> converter = new LiteralConverter<>(literal);
        String first = converter.convert(null);
        String second = converter.convert(new Object());
        assertSame("Repeated convert() calls must return the same String instance",
                   first, second);
    }

    /**
     * Verify the {@link Converter#setNext(Converter)} / {@link Converter#getNext()}
     * contract. Setting a next converter should be reflected by {@code getNext()}.
     */
    @Test
    public void testSetNextAndGetNext() {
        LiteralConverter<Object> first = new LiteralConverter<>("first");
        LiteralConverter<Object> second = new LiteralConverter<>("second");

        // initially there is no next converter
        assertNull("Initially getNext() should return null", first.getNext());

        // set next and verify
        first.setNext(second);
        assertSame("getNext() must return the converter that was set via setNext()", second, first.getNext());

        // chaining more than one level works as well
        LiteralConverter<Object> third = new LiteralConverter<>("third");
        second.setNext(third);
        assertSame("Second converter's next should be third", third, second.getNext());
    }

    /**
     * The default implementation of {@link Converter#write(StringBuilder, Object)}
     * appends the result of {@code convert(event)} to the supplied buffer.
     * This test checks that behaviour.
     */
    @Test
    public void testWriteAppendsConvertedLiteral() {
        String literal = "write-test";
        LiteralConverter<Object> converter = new LiteralConverter<>(literal);
        StringBuilder sb = new StringBuilder("prefix-");

        converter.write(sb, new Object());

        assertEquals("write() should append the literal to the StringBuilder",
                     "prefix-" + literal, sb.toString());
    }

    /**
     * Passing a {@code null} {@link StringBuilder} to {@code write} should
     * result in a {@link NullPointerException} (the contract of the superclass).
     */
    @Test
    public void testWriteWithNullStringBuilderThrowsNPE() {
        LiteralConverter<Object> converter = new LiteralConverter<>("irrelevant");
        try {
            converter.write(null, new Object());
            fail("Expected NullPointerException when write() is called with a null StringBuilder");
        } catch (NullPointerException e) {
            // expected – test passes
        }
    }

    /**
     * Ensure that the type parameter does not affect behaviour – the converter
     * should ignore the event object completely.
     */
    @Test
    public void testConvertIgnoresEventObject() {
        LiteralConverter<String> converter = new LiteralConverter<>("fixed");
        assertEquals("fixed", converter.convert("any string"));
        assertEquals("fixed", converter.convert(""));
        assertEquals("fixed", converter.convert(null));
    }

    /**
     * Verify that the literal field is not accidentally modified by external
     * references. Since the field is a String (immutable), the converter should
     * always return a value equal to the original literal.
     */
    @Test
    public void testLiteralIsImmutable() {
        String mutable = new StringBuilder("mutable").toString(); // creates a distinct String instance
        LiteralConverter<Object> converter = new LiteralConverter<>(mutable);

        // Attempt to modify the original reference (has no effect on the stored string)
        mutable = "changed";

        assertEquals("The stored literal should remain unchanged after external reference modification",
                     "mutable", converter.convert(null));
    }
}
