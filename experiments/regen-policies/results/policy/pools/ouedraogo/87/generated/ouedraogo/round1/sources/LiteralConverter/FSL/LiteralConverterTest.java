package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import org.hamcrest.MatcherAssert;

/**
 * Unit tests for {@link LiteralConverter}.
 *
 * The tests cover:
 * <ul>
 *   <li>Correct handling of the literal supplied at construction time.</li>
 *   <li>Behaviour of {@link #convert(Object)} for various input values.</li>
 *   <li>Behaviour of the inherited {@link Converter#write(StringBuilder, Object)} method.</li>
 *   <li>Linking of converters via {@link Converter#setNext(Converter)} and {@link Converter#getNext()}.</li>
 *   <li>Edge‑cases such as {@code null} literals, empty strings and Unicode characters.</li>
 * </ul>
 */
public class LiteralConverterTest {

    @Test
    public void convert_ShouldReturnLiteral_UnchangedRegardlessOfInput() {
        // ordinary literal
        LiteralConverter<Object> c1 = new LiteralConverter<>("literal-value");
        assertEquals("literal-value", c1.convert(null));
        assertEquals("literal-value", c1.convert("any input"));
        assertEquals("literal-value", c1.convert(123));

        // empty string literal
        LiteralConverter<Object> c2 = new LiteralConverter<>("");
        assertEquals("", c2.convert("something"));
        assertEquals("", c2.convert(null));

        // null literal (allowed by the constructor)
        LiteralConverter<Object> c3 = new LiteralConverter<>(null);
        assertNull(c3.convert("does not matter"));
        assertNull(c3.convert(null));
    }

    @Test
    public void write_ShouldAppendLiteralToStringBuilder() {
        LiteralConverter<Object> converter = new LiteralConverter<>("hello");
        StringBuilder sb = new StringBuilder();

        // The write method is defined in the abstract superclass. It should delegate to convert()
        converter.write(sb, new Object());

        assertEquals("hello", sb.toString());
    }

    @Test
    public void write_WithNextConverter_AppendsBothLiterals() {
        // first converter will write "first", second will write "second"
        LiteralConverter<Object> first = new LiteralConverter<>("first");
        LiteralConverter<Object> second = new LiteralConverter<>("second");

        // link the two converters
        first.setNext(second);
        assertSame(second, first.getNext());

        StringBuilder sb = new StringBuilder();
        first.write(sb, null);

        // Expected concatenation of both literals in order
        assertEquals("firstsecond", sb.toString());
    }

    @Test
    public void setNextAndGetNext_ShouldMaintainChainIntegrity() {
        LiteralConverter<Object> head = new LiteralConverter<>("head");
        LiteralConverter<Object> tail = new LiteralConverter<>("tail");

        // initially no next
        assertNull(head.getNext());

        // set the next converter
        head.setNext(tail);
        assertSame(tail, head.getNext());

        // chaining multiple converters
        LiteralConverter<Object> third = new LiteralConverter<>("third");
        tail.setNext(third);
        assertSame(third, tail.getNext());

        // verify whole chain via write
        StringBuilder sb = new StringBuilder();
        head.write(sb, null);
        assertEquals("headtailthird", sb.toString());
    }

    @Test
    public void convert_ShouldHandleUnicodeAndLongStrings() {
        String unicode = "こんにちは世界 🌍";
        LiteralConverter<Object> unicodeConverter = new LiteralConverter<>(unicode);
        assertEquals(unicode, unicodeConverter.convert(new Object()));

        // Very long string (more than 10,000 characters)
        StringBuilder longBuilder = new StringBuilder();
        for (int i = 0; i < 15000; i++) {
            longBuilder.append('a');
        }
        String longString = longBuilder.toString();
        LiteralConverter<Object> longConverter = new LiteralConverter<>(longString);
        assertEquals(longString, longConverter.convert(null));
    }

    @Test(expected = NullPointerException.class)
    public void write_NullStringBuilder_ShouldThrowNPE() {
        LiteralConverter<Object> converter = new LiteralConverter<>("won't be used");
        // According to the contract of Converter.write, a null StringBuilder is illegal.
        converter.write(null, null);
    }
}
