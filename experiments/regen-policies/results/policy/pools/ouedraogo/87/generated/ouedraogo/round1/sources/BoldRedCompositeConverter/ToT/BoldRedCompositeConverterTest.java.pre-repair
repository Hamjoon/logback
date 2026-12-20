package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.color.BoldRedCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link BoldRedCompositeConverter}.
 *
 * <p>The tests focus on the only concrete behaviour that {@code BoldRedCompositeConverter}
 * introduces – the foreground colour code.  All other behaviour (the surrounding
 * {@code CompositeConverter} implementation) is exercised indirectly by wiring a
 * simple {@link Converter} implementation as a child and asserting that the
 * resulting string contains the expected ANSI prefix and the child output.</p>
 *
 * <p>Only classes, constructors and methods that appear in the supplied source
 * or in the public API excerpts are used – no additional mocking frameworks are
 * employed.</p>
 */
public class BoldRedCompositeConverterTest {

    private static final String EVENT = "any-event";

    /** Simple {@link Converter} that returns a constant string irrespective of the event. */
    private static class ConstantConverter extends Converter<String> {
        private final String value;

        ConstantConverter(String value) {
            this.value = value;
        }

        @Override
        public String convert(String event) {
            return value;
        }
    }

    private BoldRedCompositeConverter<String> converter;

    @Before
    public void setUp() {
        converter = new BoldRedCompositeConverter<>();
    }

    /**
     * Verifies that the protected {@code getForegroundColorCode} method returns the
     * exact ANSI sequence for bold red (BOLD + RED_FG).
     */
    @Test
    public void getForegroundColorCode_returnsBoldRed() throws Exception {
        // Use reflection to access the protected method.
        Method method = BoldRedCompositeConverter.class
                .getDeclaredMethod("getForegroundColorCode", Object.class);
        method.setAccessible(true);
        String result = (String) method.invoke(converter, EVENT);

        String expected = ANSIConstants.BOLD + ANSIConstants.RED_FG;
        assertEquals("Foreground colour code must be bold red", expected, result);
    }

    /**
     * Checks that {@code convert} delegates to the child converter and prefixes the
     * result with the bold‑red colour code.
     *
     * The exact suffix (reset code) is implementation‑dependent; the test only
     * asserts that the child output appears after the colour prefix.
     */
    @Test
    public void convert_wrapsChildOutputWithBoldRedPrefix() {
        String childOutput = "payload";
        ConstantConverter child = new ConstantConverter(childOutput);
        converter.setChildConverter(child);
        converter.start();   // LifeCycle start – many CompositeConverter implementations require it.

        String result = converter.convert(EVENT);

        // The result must start with the bold‑red ANSI sequence.
        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.RED_FG;
        assertTrue("Result should start with the bold‑red prefix", result.startsWith(expectedPrefix));

        // The child output must be present exactly once after the prefix.
        assertTrue("Result should contain the child converter output", result.contains(childOutput));

        // No other unexpected characters should be introduced before the child output.
        int prefixEnd = expectedPrefix.length();
        assertEquals("Child output must directly follow the prefix", childOutput,
                result.substring(prefixEnd, prefixEnd + childOutput.length()));
    }

    /**
     * Ensures that when the child converter returns an empty string the converter
     * still produces a non‑null result containing only the colour prefix (and any
     * implementation‑specific suffix).
     */
    @Test
    public void convert_withEmptyChildOutput_returnsOnlyColourCode() {
        ConstantConverter child = new ConstantConverter("");
        converter.setChildConverter(child);
        converter.start();

        String result = converter.convert(EVENT);

        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.RED_FG;
        assertTrue("Result must start with the colour prefix even when child output is empty",
                result.startsWith(expectedPrefix));

        // The length should be at least the prefix length (suffix may be added by the base class).
        assertTrue("Result length should be >= prefix length", result.length() >= expectedPrefix.length());
    }

    /**
     * Confirms that calling {@code convert} without a child converter results in a
     * {@link NullPointerException}.  This mirrors the contract of {@link CompositeConverter}
     * where a child is mandatory for proper operation.
     */
    @Test(expected = NullPointerException.class)
    public void convert_withoutChild_throwsNullPointerException() {
        // No child set on purpose.
        converter.start();
        converter.convert(EVENT);
    }

    /**
     * Validates that {@code getForegroundColorCode} tolerates a {@code null} event
     * argument – the method does not depend on the event content.
     */
    @Test
    public void getForegroundColorCode_acceptsNullEvent() throws Exception {
        Method method = BoldRedCompositeConverter.class
                .getDeclaredMethod("getForegroundColorCode", Object.class);
        method.setAccessible(true);
        String result = (String) method.invoke(converter, (Object) null);

        String expected = ANSIConstants.BOLD + ANSIConstants.RED_FG;
        assertEquals("Foreground colour code must be the same even for null event", expected, result);
    }
}
