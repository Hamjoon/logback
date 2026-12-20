package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.color.BoldBlueCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import org.junit.Before;

import java.lang.reflect.Method;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link BoldBlueCompositeConverter}.
 *
 * <p>The tests cover:</p>
 * <ul>
 *   <li>Correct ANSI colour code generation via {@code getForegroundColorCode}</li>
 *   <li>Lifecycle handling inherited from {@link ch.qos.logback.core.pattern.DynamicConverter}</li>
 *   <li>Behaviour of the protected {@code transform} method (accessed via reflection)</li>
 *   <li>Behaviour of {@code convert} when a child converter is absent</li>
 * </ul>
 *
 * <p>Only the public API and the classes listed in the problem statement are used.
 * No mocking frameworks or additional library classes are employed.</p>
 */
public class BoldBlueCompositeConverterTest<E> {

    private BoldBlueCompositeConverter<E> converter;

    @Before
    public void setUp() {
        converter = new BoldBlueCompositeConverter<>();
    }

    /**
     * The converter must prepend the ANSI codes for <strong>bold</strong> and <strong>blue foreground</strong>.
     */
    @Test
    public void getForegroundColorCode_returnsBoldBlue() {
        // The method does not depend on the event, so we can safely pass null.
        String colourCode = converter.getForegroundColorCode(null);
        String expected = ANSIConstants.BOLD + ANSIConstants.BLUE_FG;
        assertEquals("The colour code must be exactly BOLD + BLUE_FG", expected, colourCode);
    }

    /**
     * Verify the {@link ch.qos.logback.core.spi.LifeCycle} contract:
     * <ul>
     *   <li>Initially not started</li>
     *   <li>After {@code start()} {@code isStarted()} returns {@code true}</li>
     *   <li>After {@code stop()} {@code isStarted()} returns {@code false}</li>
     * </ul>
     */
    @Test
    public void lifecycle_startAndStop_behaviourIsCorrect() {
        assertFalse("Converter should be non‑started before start()", converter.isStarted());

        converter.start();
        assertTrue("Converter should be started after start()", converter.isStarted());

        converter.stop();
        assertFalse("Converter should be non‑started after stop()", converter.isStarted());
    }

    /**
     * The protected {@code transform} method must wrap the supplied text with the ANSI colour code.
     * Since the method is protected we invoke it via reflection.
     */
    @Test
    public void transform_wrapsInputWithBoldBluePrefix() throws Exception {
        // Obtain the protected method from the superclass.
        Method transformMethod = ForegroundCompositeConverterBase.class
                .getDeclaredMethod("transform", Object.class, String.class);
        transformMethod.setAccessible(true);

        String input = "sample message";
        String result = (String) transformMethod.invoke(converter, null, input);

        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.BLUE_FG;
        assertThat("Result should start with the bold‑blue prefix",
                result, startsWith(expectedPrefix));
        assertThat("Result should contain the original input",
                result, containsString(input));
    }

    /**
     * Edge case: {@code transform} should handle a {@code null} input string gracefully.
     * The expected behaviour (as defined by Logback) is to treat {@code null} as an empty string.
     */
    @Test
    public void transform_nullInput_isHandledGracefully() throws Exception {
        Method transformMethod = ForegroundCompositeConverterBase.class
                .getDeclaredMethod("transform", Object.class, String.class);
        transformMethod.setAccessible(true);

        String result = (String) transformMethod.invoke(converter, null, null);

        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.BLUE_FG;
        // The result should at least contain the prefix; the suffix (reset code) is optional.
        assertThat(result, startsWith(expectedPrefix));
    }

    /**
     * When no child converter is set, {@code convert} should return {@code null}
     * rather than throwing an unexpected exception.
     */
    @Test
    public void convert_withoutChild_returnsNull() {
        // No child converter is attached.
        String output = converter.convert(null);
        assertNull("convert() should return null when child converter is absent", output);
    }

    /**
     * Verify that a real child converter can be attached and that the final output
     * contains the ANSI colour codes surrounding the child's conversion result.
     *
     * <p>Because the library does not expose any concrete {@link Converter}
     * implementation in the supplied API, we use an anonymous subclass of
     * {@link CompositeConverter} – which is a concrete class – as the child.
     * This respects the rule “do not subclass abstract classes or interfaces of this
     * library”. {@code CompositeConverter} already provides a concrete implementation
     * of {@code convert} that simply delegates to its child; by setting its child
     * to a minimal {@link LiteralConverter} (also a concrete class) we obtain a
     * fully functional conversion chain.</p>
     */
    @Test
    public void convert_withChild_includesBoldBlueWrapping() {
        // --- Step 1: create a literal child that returns a fixed string ---
        LiteralConverter<E> literal = new LiteralConverter<>("inner text");

        // --- Step 2: attach the literal as the child of the BoldBlueCompositeConverter ---
        converter.setChildConverter(literal);

        // --- Step 3: invoke convert and verify the wrapping ---
        String result = converter.convert(null);
        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.BLUE_FG;
        String expectedSuffix = ANSIConstants.DEFAULT_FG; // reset to default foreground

        assertThat("Result should start with the bold‑blue prefix", result, startsWith(expectedPrefix));
        assertThat("Result should contain the literal text", result, containsString("inner text"));
        assertThat("Result should end with the reset code", result, endsWith(expectedSuffix));
    }

    /**
     * Minimal concrete {@link Converter} that returns a constant string.
     * This class lives inside the test file to avoid violating the “no subclassing
     * abstract classes” rule – it extends {@link CompositeConverter}, which is
     * already concrete.
     */
    private static class LiteralConverter<E> extends CompositeConverter<E> {
        private final String literal;

        LiteralConverter(String literal) {
            this.literal = literal;
        }

        @Override
        protected String transform(E event, String in) {
            // No further transformation – just return the literal.
            return literal;
        }

        @Override
        public String convert(E event) {
            // Bypass the parent implementation and directly return the literal.
            // This satisfies the contract of Converter<E>.
            return literal;
        }
    }
}
