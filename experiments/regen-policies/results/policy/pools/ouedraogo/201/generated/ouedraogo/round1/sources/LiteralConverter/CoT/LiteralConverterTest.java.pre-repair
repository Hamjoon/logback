package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.LiteralConverter;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test suite for {@link LiteralConverter}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API extraction</li>
 *   <li>Basic functionality of the constructor and {@code convert}</li>
 *   <li>Edge‑case handling such as {@code null} literals, empty strings,
 *       whitespace, and special characters.</li>
 *   <li>Verification that the input argument to {@code convert} is ignored.</li>
 * </ul>
 */
public class LiteralConverterTest {

    // ------------------------------------------------------------------------
    // 1. List of public methods (extracted from the source)
    // ------------------------------------------------------------------------
    // public LiteralConverter(String literal)
    // public String convert(E o)

    // ------------------------------------------------------------------------
    // 2. Basic functionality tests
    // ------------------------------------------------------------------------

    @Test
    public void testConvertReturnsLiteralProvidedInConstructor() {
        String expected = "static literal";
        LiteralConverter<Object> converter = new LiteralConverter<>(expected);
        // The argument to convert should be ignored; we pass a non‑null object.
        String actual = converter.convert(new Object());
        assertEquals("convert() should return the literal supplied at construction",
                     expected, actual);
    }

    @Test
    public void testConvertIgnoresInputObject() {
        LiteralConverter<String> converter = new LiteralConverter<>("ignored");
        // Pass several different objects, including null.
        assertEquals("ignored", converter.convert("any string"));
        assertEquals("ignored", converter.convert(""));
        assertEquals("ignored", converter.convert(null));
        assertEquals("ignored", converter.convert(new Object()));
    }

    // ------------------------------------------------------------------------
    // 3. Edge‑case tests
    // ------------------------------------------------------------------------

    @Test
    public void testEmptyStringLiteral() {
        LiteralConverter<Object> converter = new LiteralConverter<>("");
        assertEquals("Empty literal should be returned unchanged", "", converter.convert(new Object()));
    }

    @Test
    public void testWhitespaceLiteral() {
        String spaces = "   \t\n";
        LiteralConverter<Object> converter = new LiteralConverter<>(spaces);
        assertEquals("Whitespace literal should be returned unchanged", spaces, converter.convert(null));
    }

    @Test
    public void testSpecialCharactersLiteral() {
        String special = "©µß∂ƒ©™✓\u2603"; // includes Unicode chars
        LiteralConverter<Object> converter = new LiteralConverter<>(special);
        assertEquals("Special‑character literal should be returned unchanged",
                     special, converter.convert(new Object()));
    }

    @Test
    public void testNullLiteral() {
        // The constructor accepts null; convert should return null.
        LiteralConverter<Object> converter = new LiteralConverter<>(null);
        assertNull("convert() should return null when the literal is null", converter.convert(new Object()));
        // Also verify that passing null as the event does not cause NPE.
        assertNull("convert() should still return null when both literal and event are null",
                   converter.convert(null));
    }

    // ------------------------------------------------------------------------
    // 4. Additional sanity checks (final class, inheritance)
    // ------------------------------------------------------------------------

    @Test
    public void testClassIsFinal() {
        // The class declaration contains the 'final' modifier; reflection can confirm it.
        assertTrue("LiteralConverter should be final", java.lang.reflect.Modifier.isFinal(LiteralConverter.class.getModifiers()));
    }

    @Test
    public void testIsSubclassOfConverter() {
        LiteralConverter<Object> converter = new LiteralConverter<>("test");
        assertTrue("LiteralConverter must extend Converter",
                   converter instanceof Converter);
    }

    // ------------------------------------------------------------------------
    // 5. Verify that the inherited write() method uses convert()
    //    (Assuming the default implementation of Converter.write delegates to convert)
    // ------------------------------------------------------------------------

    @Test
    public void testWriteMethodAppendsLiteralToStringBuilder() {
        LiteralConverter<Object> converter = new LiteralConverter<>("written");
        StringBuilder sb = new StringBuilder("prefix-");
        // The abstract class Converter provides a concrete write method that calls convert().
        // We invoke it and check that the literal is appended.
        converter.write(sb, new Object());
        assertEquals("prefix-written", sb.toString());
    }
}
