package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.pattern.FormattingConverter;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import org.junit.Before;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class BoldMagentaCompositeConverterTest {

    private static final String CHILD_OUTPUT = "child-output";

    /**
     * A minimal concrete {@link Converter} used as a child for the
     * {@link BoldMagentaCompositeConverter}. It simply returns a constant
     * string irrespective of the input event.
     */
    private static class FixedStringConverter extends Converter<Object> {
        @Override
        public String convert(Object event) {
            return CHILD_OUTPUT;
        }
    }

    /**
     * A thin subclass exposing the protected {@code transform} method so that
     * it can be exercised directly in tests.
     */
    private static class TestableBoldMagentaCompositeConverter extends BoldMagentaCompositeConverter<Object> {
        @Override
        public String transform(Object event, String in) {
            return super.transform(event, in);
        }
    }

    private BoldMagentaCompositeConverter<Object> converter;
    private FixedStringConverter childConverter;

    @Before
    public void setUp() {
        converter = new BoldMagentaCompositeConverter<>();
        childConverter = new FixedStringConverter();
        converter.setChildConverter(childConverter);
    }

    /**
     * Verify that the concrete implementation returns the expected ANSI colour
     * code (bold + magenta) for any event.
     */
    @Test
    public void getForegroundColorCode_ReturnsBoldMagenta() {
        String code = converter.getForegroundColorCode(new Object());
        assertEquals(ANSIConstants.BOLD + ANSIConstants.MAGENTA_FG, code);
    }

    /**
     * The {@code convert} method should delegate to the child converter,
     * then wrap the result with the colour code returned by
     * {@code getForegroundColorCode}. The exact reset sequence is defined
     * by the parent class; we only assert that the prefix is present and that
     * the child output appears exactly once.
     */
    @Test
    public void convert_WrapsChildOutputWithColorCodes() {
        String result = converter.convert(new Object());

        // Expected prefix
        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.MAGENTA_FG;
        assertThat("Result should start with the colour prefix", result, startsWith(expectedPrefix));

        // Child output must be present exactly once
        assertEquals(1, countOccurrences(result, CHILD_OUTPUT));

        // The result must be longer than just the prefix + child output
        // (there should be a reset suffix added by the base class)
        assertTrue("Result should contain more characters than prefix + child output",
                result.length() > expectedPrefix.length() + CHILD_OUTPUT.length());
    }

    /**
     * Directly exercise the protected {@code transform} method via the testable
     * subclass. This ensures the colour code is applied correctly even when the
     * child converter is bypassed.
     */
    @Test
    public void transform_UsesForegroundColorCode() {
        TestableBoldMagentaCompositeConverter testable = new TestableBoldMagentaCompositeConverter();
        String input = "raw-text";
        String transformed = testable.transform(new Object(), input);

        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.MAGENTA_FG;
        assertThat(transformed, startsWith(expectedPrefix));
        assertThat(transformed, containsString(input));
    }

    /**
     * When the child converter returns {@code null}, the composite converter
     * should also return {@code null} (as per Logback's contract). This guards
     * against NPEs in the colour‑wrapping logic.
     */
    @Test
    public void convert_NullChildOutputReturnsNull() {
        Converter<Object> nullReturningChild = new Converter<Object>() {
            @Override
            public String convert(Object event) {
                return null;
            }
        };
        converter.setChildConverter(nullReturningChild);
        assertNull("convert should return null when child returns null", converter.convert(new Object()));
    }

    /**
     * Verify the LifeCycle behaviour inherited from {@link DynamicConverter}.
     */
    @Test
    public void lifeCycle_StartStopBehaviour() {
        assertFalse("Initially not started", converter.isStarted());
        converter.start();
        assertTrue("After start it should be started", converter.isStarted());
        converter.stop();
        assertFalse("After stop it should not be started", converter.isStarted());
    }

    /**
     * Verify that option handling works: after setting an option list,
     * {@code getFirstOption} should return the first element.
     */
    @Test
    public void optionHandling_FirstOptionReturned() {
        List<String> options = Arrays.asList("opt1", "opt2");
        converter.setOptionList(options);
        assertEquals("opt1", converter.getFirstOption());
    }

    /**
     * Helper that counts how many times {@code sub} occurs within {@code str}.
     */
    private int countOccurrences(String str, String sub) {
        if (sub.isEmpty()) {
            return 0;
        }
        int count = 0;
        int idx = 0;
        while ((idx = str.indexOf(sub, idx)) != -1) {
            count++;
            idx += sub.length();
        }
        return count;
    }
}
