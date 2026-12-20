package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.Status;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link RedCompositeConverter}.
 *
 * The suite covers:
 * <ul>
 *   <li>Public behaviour inherited from {@link CompositeConverter}</li>
 *   <li>Protected {@code getForegroundColorCode} implementation</li>
 *   <li>Edge‑case handling (e.g. {@code null} events)</li>
 *   <li>Correct ANSI wrapping performed by the {@code transform} method</li>
 * </ul>
 *
 * The tests deliberately avoid using any third‑party mocking framework for the
 * Logback classes – they create a tiny concrete {@link Converter} implementation
 * that returns a deterministic string.  This is the only concrete subclass of an
 * abstract Logback class that the test needs.
 */
public class RedCompositeConverterTest {

    private RedCompositeConverter<Object> redConverter;

    /**
     * Minimal concrete {@link Converter} that always returns the same string.
     */
    private static class FixedStringConverter extends Converter<Object> {
        private final String fixed;

        FixedStringConverter(String fixed) {
            this.fixed = fixed;
        }

        @Override
        public String convert(Object event) {
            return fixed;
        }
    }

    @Before
    public void setUp() {
        redConverter = new RedCompositeConverter<>();
    }

    /**
     * Helper to invoke the protected {@code getForegroundColorCode} method via reflection.
     */
    private String invokeGetForegroundColorCode(Object event) throws Exception {
        Method m = ForegroundCompositeConverterBase.class
                .getDeclaredMethod("getForegroundColorCode", Object.class);
        m.setAccessible(true);
        return (String) m.invoke(redConverter, event);
    }

    /**
     * Helper to invoke the protected {@code transform} method via reflection.
     * The {@code transform} method is defined in {@link ForegroundCompositeConverterBase}
     * and prefixes the supplied text with the ANSI colour code and suffixes it with
     * the reset code.
     */
    private String invokeTransform(Object event, String in) throws Exception {
        Method m = ForegroundCompositeConverterBase.class
                .getDeclaredMethod("transform", Object.class, String.class);
        m.setAccessible(true);
        return (String) m.invoke(redConverter, event, in);
    }

    // ----------------------------------------------------------------------
    //  Tests for the protected getForegroundColorCode implementation
    // ----------------------------------------------------------------------

    @Test
    public void getForegroundColorCode_returnsRedCode() throws Exception {
        String colour = invokeGetForegroundColorCode(new Object());
        // The constant is defined in ANSIConstants; we only assert that it is non‑null
        // and starts with the ESC character (0x1B) which is typical for ANSI codes.
        assertNotNull("Colour code must not be null", colour);
        assertTrue("Colour code should start with ESC character", colour.startsWith("\u001b"));
    }

    @Test
    public void getForegroundColorCode_handlesNullEvent() throws Exception {
        String colour = invokeGetForegroundColorCode(null);
        assertNotNull("Colour code must not be null even for null event", colour);
        assertTrue("Colour code should start with ESC character", colour.startsWith("\u001b"));
    }

    // ----------------------------------------------------------------------
    //  Tests for the transform method (colour wrapping)
    // ----------------------------------------------------------------------

    @Test
    public void transform_wrapsInputWithRedAndResetCodes() throws Exception {
        String input = "sample text";
        String result = invokeTransform(new Object(), input);

        // Expected format: RED_FG + input + RESET
        // The reset code is defined in ANSIConstants as RESET.
        // We cannot reference the constant directly (it is package‑private), but we
        // know that the reset code ends with "m" and that the result must contain the input.
        assertTrue("Result must contain the original input", result.contains(input));
        assertTrue("Result must start with an ANSI escape sequence", result.startsWith("\u001b"));
        assertTrue("Result must end with an ANSI reset sequence", result.endsWith("\u001b[0m"));
    }

    @Test
    public void transform_withNullInput_returnsOnlyColourCodes() throws Exception {
        String result = invokeTransform(new Object(), null);
        // When the incoming string is null the base implementation should still emit
        // the colour code followed directly by the reset code.
        assertEquals("\u001b[31m\u001b[0m", result);
    }

    // ----------------------------------------------------------------------
    //  Tests for the public convert(...) method inherited from CompositeConverter
    // ----------------------------------------------------------------------

    @Test
    public void convert_delegatesToChildAndAppliesRedWrapping() {
        // Arrange: a child converter that returns a known string
        FixedStringConverter child = new FixedStringConverter("child-output");
        redConverter.setChildConverter(child);

        // Act
        String converted = redConverter.convert(new Object());

        // Assert
        // The output must be wrapped with the red colour code and reset code.
        assertNotNull(converted);
        assertTrue(converted.startsWith("\u001b"));
        assertTrue(converted.endsWith("\u001b[0m"));
        assertTrue("Wrapped output must contain child result", converted.contains("child-output"));
    }

    @Test
    public void convert_withoutChildConverter_returnsNull() {
        // No child converter is set
        String result = redConverter.convert(new Object());
        assertNull("When no child is set, convert should return null", result);
    }

    // ----------------------------------------------------------------------
    //  Lifecycle related sanity checks (inherited from DynamicConverter)
    // ----------------------------------------------------------------------

    @Test
    public void lifecycle_startStop_isIdempotent() {
        // The default implementation of start/stop in DynamicConverter is a no‑op,
        // but we assert the contract defined by LifeCycle.
        assertFalse(redConverter.isStarted());

        redConverter.start();
        assertTrue(redConverter.isStarted());

        // second start must not break the state
        redConverter.start();
        assertTrue(redConverter.isStarted());

        redConverter.stop();
        assertFalse(redConverter.isStarted());

        // second stop must also be safe
        redConverter.stop();
        assertFalse(redConverter.isStarted());
    }

    @Test
    public void setAndGetContext_preservesReference() {
        Context mockContext = new Context() {
            // Minimal anonymous implementation – all methods are no‑ops.
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
            @Override public Context getContext() { return this; }
            @Override public void setContext(Context context) {}
        };

        redConverter.setContext(mockContext);
        assertSame("Context getter must return the same instance that was set", mockContext, redConverter.getContext());
    }
}
