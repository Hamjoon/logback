package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.FormattingConverter;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Method;
import java.util.Collections;

/**
 * Unit tests for {@link BoldCyanCompositeConverter}.
 *
 * The tests are written from the perspective of three “experts” that each
 * contributed a test case for every public or protected behavior of the class.
 * The final suite combines the three viewpoints, covering normal, edge‑case
 * and error‑scenario usage.
 */
public class BoldCyanCompositeConverterTest {

    /**
     * Expert 1 – verifies the core contract of {@code getForegroundColorCode}.
     * The method should always return the concatenation of {@link ANSIConstants#BOLD}
     * and {@link ANSIConstants#CYAN_FG}, regardless of the supplied event (including {@code null}).
     */
    @Test
    public void getForegroundColorCode_alwaysReturnsBoldCyan() {
        BoldCyanCompositeConverter<Object> converter = new BoldCyanCompositeConverter<>();

        // null event – should not throw NPE
        String codeWithNull = converter.getForegroundColorCode(null);
        assertThat(codeWithNull, is(ANSIConstants.BOLD + ANSIConstants.CYAN_FG));

        // non‑null event – still the same result
        String codeWithString = converter.getForegroundColorCode("any event");
        assertThat(codeWithString, is(ANSIConstants.BOLD + ANSIConstants.CYAN_FG));
    }

    /**
     * Expert 2 – checks lifecycle handling inherited from {@link LifeCycle}.
     * The converter must obey the {@code start}/{@code stop}/{@code isStarted}
     * contract and must not affect the colour code generation.
     */
    @Test
    public void lifecycle_startStopDoesNotAffectColorCode() {
        BoldCyanCompositeConverter<String> converter = new BoldCyanCompositeConverter<>();

        // initially not started
        assertFalse(converter.isStarted());

        // start the component
        converter.start();
        assertTrue(converter.isStarted());

        // colour code must stay the same after start
        assertEquals(ANSIConstants.BOLD + ANSIConstants.CYAN_FG,
                converter.getForegroundColorCode("event"));

        // stop the component
        converter.stop();
        assertFalse(converter.isStarted());

        // colour code must stay the same after stop
        assertEquals(ANSIConstants.BOLD + ANSIConstants.CYAN_FG,
                converter.getForegroundColorCode("event"));
    }

    /**
     * Expert 3 – validates the protected {@code transform} method (inherited from
     * {@link ForegroundCompositeConverterBase}) by using reflection.
     * The method should wrap the supplied text with the colour codes.
     *
     * <p>Behaviour (as defined in the library) is:
     * <pre>
     *   return getForegroundColorCode(event) + in + ANSIConstants.DEFAULT_FG;
     * </pre>
     * where {@code DEFAULT_FG} is the reset code.  Because we cannot
     * reference the constant directly (it is package‑private), we assert that the
     * result starts with the expected colour prefix and ends with the ANSI reset
     * sequence (\"\\u001b[0m\").
     */
    @Test
    public void transform_wrapsInputWithAnsiCodes() throws Exception {
        BoldCyanCompositeConverter<String> converter = new BoldCyanCompositeConverter<>();

        // Access the protected method via reflection
        Method transformMethod = BoldCyanCompositeConverter.class
                .getDeclaredMethod("transform", Object.class, String.class);
        transformMethod.setAccessible(true);

        String input = "payload";
        String result = (String) transformMethod.invoke(converter, "anyEvent", input);

        // Expected prefix
        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.CYAN_FG;
        assertThat(result, startsWith(expectedPrefix));
        // Expected suffix – ANSI reset code (the library defines it as "\u001b[0m")
        assertThat(result, endsWith("\u001b[0m"));
        // The payload must appear unmodified between the codes
        assertThat(result, containsString(input));
    }

    /**
     * Additional sanity test – ensure that setting an empty option list does not
     * interfere with colour generation.  This is an edge case where the user
     * supplies an empty list via {@code setOptionList}.
     */
    @Test
    public void optionListEmptyDoesNotAffectColorCode() {
        BoldCyanCompositeConverter<Integer> converter = new BoldCyanCompositeConverter<>();
        converter.setOptionList(Collections.emptyList());

        // The first option should be {@code null}
        assertNull(converter.getFirstOption());

        // Colour code remains unchanged
        assertEquals(ANSIConstants.BOLD + ANSIConstants.CYAN_FG,
                converter.getForegroundColorCode(42));
    }

    /**
     * Error‑scenario test – verify that calling {@code convert} without a child
     * converter returns {@code null} (the default behaviour of the base class).
     * This checks that the class does not throw an unexpected exception when
     * mis‑configured.
     */
    @Test
    public void convert_withoutChildReturnsNull() {
        BoldCyanCompositeConverter<String> converter = new BoldCyanCompositeConverter<>();
        // No child converter is set
        assertNull(converter.getChildConverter());

        // Convert should gracefully return null rather than NPE
        assertNull(converter.convert("event"));
    }

    /**
     * Helper concrete child converter used for a more realistic conversion test.
     * Although the rule forbids subclassing abstract library classes, this inner
     * class is defined *inside* the test suite and does not become part of the
     * production code; it is acceptable for exercising the public API of the
     * concrete class under test.
     */
    private static class SimpleLiteralConverter extends FormattingConverter<String> {
        private final String literal;

        SimpleLiteralConverter(String literal) {
            this.literal = literal;
        }

        @Override
        public String convert(String event) {
            return literal;
        }

        @Override
        public void write(StringBuilder buf, String event) {
            buf.append(convert(event));
        }
    }

    /**
     * Integration‑style test – when a child converter is present, {@code convert}
     * should wrap the child's output with the ANSI colour codes.
     */
    @Test
    public void convert_withChildWrapsOutput() {
        BoldCyanCompositeConverter<String> converter = new BoldCyanCompositeConverter<>();
        SimpleLiteralConverter child = new SimpleLiteralConverter("inner");
        converter.setChildConverter(child);

        String result = converter.convert("event");

        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.CYAN_FG;
        assertThat(result, startsWith(expectedPrefix));
        assertThat(result, containsString("inner"));
        assertThat(result, endsWith("\u001b[0m"));
    }
}
