package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link RedCompositeConverter}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Correctness of {@code getForegroundColorCode} – it must return the
 *   ANSI red foreground constant.</li>
 *   <li>Behaviour of {@code convert} when a child converter is present:
 *       <ul>
 *         <li>normal (non‑null) payload,</li>
 *         <li>empty string payload,</li>
 *         <li>null payload.</li>
 *       </ul>
 *   </li>
 *   <li>Behaviour of {@code convert} when no child converter has been set
 *   (the contract of {@link CompositeConverter} is to return {@code null}).</li>
 * </ul>
 *
 * <p>All objects are created via their public constructors; no mocking or subclassing
 * of abstract library classes (apart from the minimal {@link Converter}
 * implementation required to exercise the composite) is performed.</p>
 */
public class RedCompositeConverterTest {

    /**
     * Verify that the protected {@code getForegroundColorCode} method returns the exact
     * ANSI constant defined for red foreground.
     */
    @Test
    public void testGetForegroundColorCodeReturnsRedConstant() {
        RedCompositeConverter<Object> converter = new RedCompositeConverter<>();
        // The method is protected, but we can invoke it from the same package (our test is in the same package)
        String actual = converter.getForegroundColorCode(null);
        assertEquals("The foreground color code should be the red ANSI constant",
                ANSIConstants.RED_FG, actual);
    }

    /**
     * Helper that creates a {@link RedCompositeConverter} with a simple child
     * {@link Converter} that returns the supplied event unchanged.
     */
    private RedCompositeConverter<String> createConverterWithIdentityChild() {
        RedCompositeConverter<String> converter = new RedCompositeConverter<>();
        converter.setChildConverter(new Converter<String>() {
            @Override
            public String convert(String event) {
                return event; // identity conversion
            }
        });
        return converter;
    }

    /**
     * When the child converter returns a regular (non‑null, non‑empty) string,
     * the composite must wrap it with the red foreground code and the default
     * foreground reset code.
     */
    @Test
    public void testConvertWrapsNormalStringWithAnsiCodes() {
        RedCompositeConverter<String> converter = createConverterWithIdentityChild();

        String payload = "Hello‑World!";
        String result = converter.convert(payload);

        String expected = ANSIConstants.RED_FG + payload + ANSIConstants.DEFAULT_FG;
        assertEquals("The converted string should be wrapped with red and reset codes", expected, result);
    }

    /**
     * When the child converter returns an empty string, the composite should still
     * emit the opening and resetting ANSI codes (i.e. no visible text between them).
     */
    @Test
    public void testConvertWrapsEmptyStringWithAnsiCodes() {
        RedCompositeConverter<String> converter = createConverterWithIdentityChild();

        String payload = "";
        String result = converter.convert(payload);

        String expected = ANSIConstants.RED_FG + payload + ANSIConstants.DEFAULT_FG;
        assertEquals("Empty payload must still be surrounded by ANSI codes", expected, result);
    }

    /**
     * When the child converter returns {@code null}, the composite should treat it
     * as an empty string – the result must consist only of the opening and resetting
     * ANSI codes.
     */
    @Test
    public void testConvertHandlesNullChildOutputGracefully() {
        RedCompositeConverter<String> converter = new RedCompositeConverter<>();
        converter.setChildConverter(new Converter<String>() {
            @Override
            public String convert(String event) {
                return null; // deliberately return null
            }
        });

        String result = converter.convert("any‑event");

        String expected = ANSIConstants.RED_FG + ANSIConstants.DEFAULT_FG;
        assertEquals("Null child output should be treated as empty and still be wrapped", expected, result);
    }

    /**
     * If no child converter is supplied, {@code convert} must return {@code null}
     * (the default behaviour of {@link CompositeConverter} when {@code getChildConverter()}
     * is {@code null}).
     */
    @Test
    public void testConvertReturnsNullWhenNoChildConverter() {
        RedCompositeConverter<String> converter = new RedCompositeConverter<>();
        // deliberately do NOT set a child converter
        String result = converter.convert("any‑event");
        assertNull("Without a child converter, convert should return null", result);
    }
}
