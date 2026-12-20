package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.color.BlackCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Before;
import org.junit.Test;

import static org.hamcrest.CoreMatchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;

public class BlackCompositeConverterTest {

    private static final String CHILD_OUTPUT = "child-output";

    /** 
     * Simple concrete {@link Converter} that always returns {@link #CHILD_OUTPUT}.
     */
    private static class FixedStringConverter extends Converter<Object> {
        @Override
        public String convert(Object event) {
            return CHILD_OUTPUT;
        }
    }

    private BlackCompositeConverter<Object> converter;
    private FixedStringConverter child;

    @Before
    public void setUp() {
        converter = new BlackCompositeConverter<>();
        child = new FixedStringConverter();
        converter.setChildConverter(child);
        // start the converter hierarchy – CompositeConverter’s convert method
        // expects the component to be started.
        converter.start();
    }

    /**
     * Verify that the protected {@code getForegroundColorCode} method returns the
     * ANSI black foreground code defined in {@link ANSIConstants}.
     */
    @Test
    public void getForegroundColorCode_returnsBlackConstant() throws Exception {
        // Use reflection to access the protected method.
        java.lang.reflect.Method method = BlackCompositeConverter.class
                .getDeclaredMethod("getForegroundColorCode", Object.class);
        method.setAccessible(true);
        String result = (String) method.invoke(converter, new Object());
        assertEquals("The foreground color code must match ANSIConstants.BLACK_FG",
                ANSIConstants.BLACK_FG, result);
    }

    /**
     * When a child converter is present, {@code convert} must wrap the child’s
     * output with the black colour prefix and the default colour suffix.
     */
    @Test
    public void convert_wrapsChildOutputWithBlackAnsiCodes() {
        String result = converter.convert(new Object());

        // The result should start with the black foreground code.
        assertThat("Result should start with black ANSI code",
                result, startsWith(ANSIConstants.BLACK_FG));

        // It must contain the raw child output.
        assertThat("Result should contain the child converter output",
                result, containsString(CHILD_OUTPUT));

        // It should end with the default colour reset code (if defined).
        // Some Logback versions use ANSIConstants.DEFAULT_FG for reset.
        if (ANSIConstants.DEFAULT_FG != null) {
            assertThat("Result should end with the default reset code",
                    result, endsWith(ANSIConstants.DEFAULT_FG));
        }
    }

    /**
     * If no child converter is attached, {@code convert} should return {@code null}
     * (the default behaviour of {@link CompositeConverter} when child is missing).
     */
    @Test
    public void convert_withoutChild_returnsNull() {
        BlackCompositeConverter<Object> noChildConverter = new BlackCompositeConverter<>();
        noChildConverter.start(); // start the component even though it has no child
        assertNull("convert should return null when child converter is not set",
                noChildConverter.convert(new Object()));
    }

    /**
     * The component must correctly report its lifecycle state.
     */
    @Test
    public void lifecycle_startAndStop_behaviour() {
        assertTrue("Converter should be started after start()", converter.isStarted());
        converter.stop();
        assertFalse("Converter should not be started after stop()", converter.isStarted());
    }
}
