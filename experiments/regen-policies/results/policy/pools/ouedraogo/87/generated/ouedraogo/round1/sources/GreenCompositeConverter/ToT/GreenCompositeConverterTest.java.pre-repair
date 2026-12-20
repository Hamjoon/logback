package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Unit tests for {@link GreenCompositeConverter}.
 *
 * The tests cover:
 * <ul>
 *   <li>Correct retrieval of the ANSI green foreground code.</li>
 *   <li>Proper wrapping of a child converter's output with the green code.</li>
 *   <li>Graceful handling when the child converter returns {@code null}.</li>
 * </ul>
 *
 * No external mocking frameworks are used – concrete objects are instantiated
 * directly as required by the problem statement.
 */
public class GreenCompositeConverterTest {

    /**
     * Retrieves the expected green ANSI code via reflection.
     * The constant lives in {@code ANSIConstants.GREEN_FG}; using reflection
     * keeps the test independent of the exact package layout while still
     * verifying the value returned by the converter.
     */
    private static final String EXPECTED_GREEN_CODE = fetchGreenCode();

    private static String fetchGreenCode() {
        try {
            Class<?> ansiClass = Class.forName("ch.qos.logback.core.pattern.color.ANSIConstants");
            return (String) ansiClass.getField("GREEN_FG").get(null);
        } catch (Exception e) {
            throw new AssertionError("Unable to obtain ANSIConstants.GREEN_FG via reflection", e);
        }
    }

    /**
     * Verifies that {@code getForegroundColorCode} returns the exact constant
     * defined in {@code ANSIConstants}.
     */
    @Test
    public void testGetForegroundColorCode_ReturnsGreenConstant() {
        GreenCompositeConverter<Object> converter = new GreenCompositeConverter<>();
        String code = converter.getForegroundColorCode(null); // event is irrelevant for this implementation
        assertEquals("The foreground color code should match ANSIConstants.GREEN_FG", EXPECTED_GREEN_CODE, code);
    }

    /**
     * Ensures that the {@code convert} method decorates the child converter's
     * output with the green ANSI code. The exact reset/ending code is not
     * asserted because it may differ between Logback versions; we only check
     * that the green code and the original payload are present and in the
     * expected order.
     */
    @Test
    public void testConvert_WrapsChildOutputWithGreenCode() {
        GreenCompositeConverter<Object> converter = new GreenCompositeConverter<>();

        // Simple child converter that returns a known string.
        Converter<Object> child = new Converter<Object>() {
            @Override
            public String convert(Object event) {
                return "child-output";
            }
        };
        converter.setChildConverter(child);

        String result = converter.convert(new Object());

        assertNotNull("Result of convert should never be null", result);
        // The result must contain the green code and the child output.
        assertThat("Result should contain the ANSI green code", result, Matchers.containsString(EXPECTED_GREEN_CODE));
        assertThat("Result should contain the child converter's output", result, Matchers.containsString("child-output"));
        // The green code should appear before the child output.
        assertTrue("Green code should precede child output",
                result.indexOf(EXPECTED_GREEN_CODE) < result.indexOf("child-output"));
    }

    /**
     * Checks that the converter does not throw an exception when the child
     * converter returns {@code null}. In this situation the implementation
     * should treat the payload as an empty string while still applying the
     * colour code.
     */
    @Test
    public void testConvert_ChildReturnsNull_HandledGracefully() {
        GreenCompositeConverter<Object> converter = new GreenCompositeConverter<>();

        Converter<Object> childReturningNull = new Converter<Object>() {
            @Override
            public String convert(Object event) {
                return null; // Simulate a mis‑behaving child
            }
        };
        converter.setChildConverter(childReturningNull);

        String result = converter.convert(new Object());

        assertNotNull("Result should still be a non‑null string even if child returns null", result);
        assertThat("Result must still contain the ANSI green code", result, Matchers.containsString(EXPECTED_GREEN_CODE));
        // Since the payload is null, we only expect the colour code (and possibly a reset code)
        // No additional characters should be present besides whitespace.
        String stripped = result.replace(EXPECTED_GREEN_CODE, "").trim();
        // If a reset code is appended it will be non‑empty, but we cannot assert its exact value.
        // Therefore we only assert that the stripped string does not contain the literal "null".
        assertFalse("Result should not contain the string \"null\"", stripped.contains("null"));
    }
}
