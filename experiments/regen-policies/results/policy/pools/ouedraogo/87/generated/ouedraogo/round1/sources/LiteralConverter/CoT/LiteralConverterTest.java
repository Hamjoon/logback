package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class LiteralConverterTest {

    // ------------------------------------------------------------------------
    // 1. Public methods extracted from LiteralConverter
    // ------------------------------------------------------------------------
    // public LiteralConverter(String literal)
    // public String convert(E o)

    // ------------------------------------------------------------------------
    // 2. Basic functionality tests
    // ------------------------------------------------------------------------

    @Test
    public void testConvertReturnsLiteral() {
        String literal = "fixed text";
        LiteralConverter<Object> converter = new LiteralConverter<>(literal);
        // the argument to convert should be ignored
        String result = converter.convert(new Object());
        assertEquals("convert() must return the literal supplied at construction", literal, result);
    }

    @Test
    public void testConvertIgnoresInputObject() {
        String literal = "ignore me";
        LiteralConverter<String> converter = new LiteralConverter<>(literal);
        // pass a different type/value – result must still be the literal
        String result = converter.convert("any input");
        assertEquals(literal, result);
    }

    @Test
    public void testConstructorWithNullLiteral() {
        LiteralConverter<Object> converter = new LiteralConverter<>(null);
        // According to the implementation, null is stored and returned unchanged
        assertNull("convert() should return null when the literal is null", converter.convert(new Object()));
    }

    @Test
    public void testEmptyLiteral() {
        LiteralConverter<Object> converter = new LiteralConverter<>("");
        assertEquals("Empty literal must be returned unchanged", "", converter.convert(null));
    }

    @Test
    public void testSpecialCharactersLiteral() {
        String special = "Line1\nLine2\t\u2603"; // newline, tab, Unicode snowman
        LiteralConverter<Object> converter = new LiteralConverter<>(special);
        assertEquals("Literal with special characters must be preserved", special, converter.convert(new Object()));
    }

    @Test
    public void testVeryLongLiteral() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 10_000; i++) {
            sb.append("x");
        }
        String longLiteral = sb.toString();
        LiteralConverter<Object> converter = new LiteralConverter<>(longLiteral);
        assertEquals("Long literal must be returned unchanged", longLiteral, converter.convert(null));
    }

    // ------------------------------------------------------------------------
    // 3. Edge‑case & exception handling tests (based on inherited behaviour)
    // ------------------------------------------------------------------------

    @Test
    public void testSetAndGetNextConverter() {
        LiteralConverter<Object> first = new LiteralConverter<>("first");
        LiteralConverter<Object> second = new LiteralConverter<>("second");

        // setNext is final in the parent class; it should accept null or another converter
        first.setNext(second);
        assertSame("getNext() must return the converter that was set", second, first.getNext());

        // resetting to null
        first.setNext(null);
        assertNull("getNext() must return null after resetting", first.getNext());
    }

    @Test
    public void testWriteAppendsLiteralToStringBuilder() {
        String literal = "written text";
        LiteralConverter<Object> converter = new LiteralConverter<>(literal);
        StringBuilder sb = new StringBuilder();

        // The default implementation of Converter.write() is expected to call convert()
        // and append the result to the supplied StringBuilder.
        converter.write(sb, new Object());

        assertThat("StringBuilder must contain the literal after write()", sb.toString(),
                is(literal));
    }

    @Test
    public void testWriteWithNullLiteralProducesNullStringBuilderContent() {
        LiteralConverter<Object> converter = new LiteralConverter<>(null);
        StringBuilder sb = new StringBuilder();

        // If the literal is null, the parent write() should append the string "null"
        // (the behavior of StringBuilder.append(null) is to append "null").
        converter.write(sb, new Object());

        assertEquals("When literal is null, write() should append the string \"null\"",
                "null", sb.toString());
    }

    @Test
    public void testWriteWithNullEventDoesNotThrow() {
        LiteralConverter<Object> converter = new LiteralConverter<>("no‑event");
        StringBuilder sb = new StringBuilder();

        // The event argument is ignored; passing null must not cause NPE.
        converter.write(sb, null);

        assertEquals("Literal must be written even when event is null", "no‑event", sb.toString());
    }
}
