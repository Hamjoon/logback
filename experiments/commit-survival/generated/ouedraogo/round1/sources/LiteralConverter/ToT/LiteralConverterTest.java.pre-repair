package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class LiteralConverterTest {

    /**
     * Verify that {@link LiteralConverter#convert(Object)} always returns the literal
     * supplied at construction time, regardless of the argument passed.
     */
    @Test
    public void testConvertReturnsLiteral() {
        // normal string
        LiteralConverter<String> lc1 = new LiteralConverter<>("Hello World");
        assertEquals("Hello World", lc1.convert("ignored"));
        assertEquals("Hello World", lc1.convert(null));

        // empty string
        LiteralConverter<Integer> lc2 = new LiteralConverter<>("");
        assertEquals("", lc2.convert(123));

        // whitespace only
        LiteralConverter<Object> lc3 = new LiteralConverter<>("   \t\n");
        assertEquals("   \t\n", lc3.convert(new Object()));

        // Unicode / special characters
        String unicode = "ΔλπΩßçñ🚀";
        LiteralConverter<Object> lc4 = new LiteralConverter<>(unicode);
        assertEquals(unicode, lc4.convert(new Object()));

        // very long string
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 10_000; i++) {
            sb.append('a');
        }
        String longString = sb.toString();
        LiteralConverter<Object> lc5 = new LiteralConverter<>(longString);
        assertEquals(longString, lc5.convert(new Object()));

        // null literal – allowed by constructor, should return null
        LiteralConverter<Object> lc6 = new LiteralConverter<>(null);
        assertNull(lc6.convert(new Object()));
    }

    /**
     * Verify that {@link Converter#write(StringBuilder, Object)} (inherited by
     * {@link LiteralConverter}) appends the literal to the supplied StringBuilder.
     */
    @Test
    public void testWriteAppendsLiteral() {
        LiteralConverter<String> lc = new LiteralConverter<>("testLiteral");

        StringBuilder buf = new StringBuilder();
        lc.write(buf, "anyEvent"); // the event argument is ignored
        assertEquals("testLiteral", buf.toString());

        // calling write again should append, not replace
        lc.write(buf, null);
        assertEquals("testLiteraltestLiteral", buf.toString());

        // when the literal is empty, buffer should stay unchanged
        LiteralConverter<String> emptyLc = new LiteralConverter<>("");
        StringBuilder emptyBuf = new StringBuilder("prefix");
        emptyLc.write(emptyBuf, null);
        assertEquals("prefix", emptyBuf.toString());

        // null literal – write should append the string "null" or nothing?
        // The default implementation of Converter.write delegates to convert(),
        // which returns null. StringBuilder.append(null) appends the string "null".
        LiteralConverter<String> nullLc = new LiteralConverter<>(null);
        StringBuilder nullBuf = new StringBuilder();
        nullLc.write(nullBuf, null);
        assertEquals("null", nullBuf.toString());
    }

    /**
     * Verify the chaining behavior provided by {@link Converter#setNext(Converter)}
     * and {@link Converter#getNext()}.
     */
    @Test
    public void testSetNextAndGetNext() {
        LiteralConverter<String> first = new LiteralConverter<>("first");
        LiteralConverter<String> second = new LiteralConverter<>("second");

        // Initially there is no next converter
        assertNull(first.getNext());

        // Set the next converter and verify retrieval
        first.setNext(second);
        assertSame(second, first.getNext());

        // Changing the next converter should replace the previous reference
        LiteralConverter<String> third = new LiteralConverter<>("third");
        first.setNext(third);
        assertSame(third, first.getNext());

        // The next converter's own next should still be null
        assertNull(third.getNext());
    }

    /**
     * Ensure that the generic type parameter does not affect behaviour.
     * The literal is always returned as a String, independent of the event type.
     */
    @Test
    public void testGenericTypeIrrelevance() {
        LiteralConverter<Integer> intConverter = new LiteralConverter<>("intLiteral");
        assertEquals("intLiteral", intConverter.convert(42));

        LiteralConverter<Object> objConverter = new LiteralConverter<>("objLiteral");
        assertEquals("objLiteral", objConverter.convert(new Object()));

        LiteralConverter<String> strConverter = new LiteralConverter<>("strLiteral");
        assertEquals("strLiteral", strConverter.convert("anyString"));
    }
}
