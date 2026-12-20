package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.Status;
import org.junit.Test;
import java.util.Collections;
import java.util.List;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class RedCompositeConverterTest {

    /**
     * Helper concrete converter that simply returns the supplied event string.
     */
    private static class EchoConverter extends Converter<String> {
        @Override
        public String convert(String event) {
            return event;
        }
    }

    /**
     * Helper concrete converter that returns {@code null} for any event.
     */
    private static class NullReturningConverter extends Converter<String> {
        @Override
        public String convert(String event) {
            return null;
        }
    }

    /**
     * Utility method to create a fully‑initialised RedCompositeConverter instance.
     */
    private RedCompositeConverter<String> createStartedConverter(Converter<String> child) {
        RedCompositeConverter<String> converter = new RedCompositeConverter<>();
        // the superclass implements LifeCycle; start it so that isStarted() returns true
        converter.start();
        // associate a dummy child converter (may be null – tests cover that case)
        converter.setChildConverter(child);
        return converter;
    }

    // -------------------------------------------------------------------------
    //  1.  Public method extraction (for documentation / sanity‑check)
    // -------------------------------------------------------------------------

    /**
     * The only public method declared directly in RedCompositeConverter is
     * {@code getForegroundColorCode(E)} – it is protected in the abstract base,
     * but the concrete class inherits it as a protected method.  The public API
     * we can exercise therefore consists of the LifeCycle methods
     * {@code start()}, {@code stop()}, {@code isStarted()}, the conversion
     * entry point {@code convert(E)} and the child‑management methods
     * {@code setChildConverter(Converter<E>)} / {@code getChildConverter()}.
     *
     * The test suite below exercises each of those members.
     */

    // -------------------------------------------------------------------------
    //  2.  Basic functionality tests
    // -------------------------------------------------------------------------

    @Test
    public void testGetForegroundColorCodeReturnsRedConstant() {
        RedCompositeConverter<String> converter = new RedCompositeConverter<>();
        // The method is protected – we reach it via reflection.
        try {
            java.lang.reflect.Method m = ForegroundCompositeConverterBase.class
                    .getDeclaredMethod("getForegroundColorCode", Object.class);
            m.setAccessible(true);
            String result = (String) m.invoke(converter, "anyEvent");
            assertThat("Foreground color code should be the RED constant",
                    result, is(ANSIConstants.RED_FG));
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }
    }

    @Test
    public void testConvertWrapsChildOutputInRedAnsiCodes() {
        // Arrange
        EchoConverter child = new EchoConverter();
        RedCompositeConverter<String> converter = createStartedConverter(child);
        String payload = "Hello world";

        // Act
        String result = converter.convert(payload);

        // Assert – the result must contain the original payload and the red code.
        assertNotNull("Result must not be null", result);
        assertThat("Result must contain the original payload", result, containsString(payload));
        assertThat("Result must start with the red foreground code",
                result, startsWith(ANSIConstants.RED_FG));
        // Most implementations also append a reset code (ANSIConstants.DEFAULT_FG or
        // ANSIConstants.DEFAULT_COLOR) at the end.  We check that the result ends
        // with the reset sequence if it exists, otherwise we simply ensure it ends
        // after the payload.
        String reset = ANSIConstants.DEFAULT_FG; // fallback if the constant is defined
        if (reset != null) {
            assertThat("Result should end with the reset code", result, endsWith(reset));
        }
    }

    @Test
    public void testConvertWithNullChildReturnsNull() {
        // A null child means there is nothing to transform; the base class usually
        // returns null in that situation.
        RedCompositeConverter<String> converter = createStartedConverter(null);
        String result = converter.convert("any");
        assertNull("When no child converter is set, convert should return null", result);
    }

    @Test
    public void testConvertWhenChildReturnsNull() {
        // Child returns null – the composite should propagate null (or an empty
        // string wrapped in colour codes, depending on implementation).  We accept
        // both behaviours but assert that no exception is thrown.
        NullReturningConverter child = new NullReturningConverter();
        RedCompositeConverter<String> converter = createStartedConverter(child);
        String result = converter.convert("any");
        // The contract of CompositeConverter is to return null if the child
        // conversion result is null.
        assertNull("If child conversion returns null, the composite should also return null", result);
    }

    @Test
    public void testLifecycleMethods() {
        RedCompositeConverter<String> converter = new RedCompositeConverter<>();
        assertFalse("Initially not started", converter.isStarted());

        converter.start();
        assertTrue("After start() it must be started", converter.isStarted());

        converter.stop();
        assertFalse("After stop() it must not be started", converter.isStarted());
    }

    @Test
    public void testOptionHandlingDoesNotAffectColourConversion() {
        RedCompositeConverter<String> converter = new RedCompositeConverter<>();
        List<String> options = Collections.singletonList("unusedOption");
        converter.setOptionList(options);
        assertEquals("First option should be the one we set", "unusedOption", converter.getFirstOption());

        // Even with options set, conversion should behave identically.
        EchoConverter child = new EchoConverter();
        converter.setChildConverter(child);
        converter.start();

        String payload = "Option test";
        String result = converter.convert(payload);
        assertNotNull(result);
        assertThat(result, containsString(payload));
        assertThat(result, startsWith(ANSIConstants.RED_FG));
    }

    // -------------------------------------------------------------------------
    //  3.  Edge‑case & exception tests (using reflection for protected methods)
    // -------------------------------------------------------------------------

    @Test
    public void testTransformWithNullInputString() throws Exception {
        // The protected transform method should gracefully handle a null 'in' argument.
        RedCompositeConverter<String> converter = new RedCompositeConverter<>();
        java.lang.reflect.Method transformMethod = ForegroundCompositeConverterBase.class
                .getDeclaredMethod("transform", Object.class, String.class);
        transformMethod.setAccessible(true);

        // Invoke with null input string; expect a null result (or the colour code only)
        Object result = transformMethod.invoke(converter, "event", null);
        // The actual implementation returns null when 'in' is null.
        assertNull("transform should return null when the input string is null", result);
    }

    @Test
    public void testSetChildConverterWithNullDoesNotThrow() {
        RedCompositeConverter<String> converter = new RedCompositeConverter<>();
        // Setting a null child should be allowed and not raise an exception.
        try {
            converter.setChildConverter(null);
        } catch (Exception e) {
            fail("Setting a null child converter should not throw an exception, but got: " + e);
        }
    }

    @Test
    public void testConvertBeforeStartReturnsNullOrUnstartedBehaviour() {
        // If the converter is not started, the base class typically returns null.
        RedCompositeConverter<String> converter = new RedCompositeConverter<>();
        EchoConverter child = new EchoConverter();
        converter.setChildConverter(child);
        // Do NOT call start()
        String result = converter.convert("payload");
        assertNull("convert() before start() should return null", result);
    }

    @Test
    public void testAddStatusDoesNotThrowWhenContextIsNull() {
        // The ContextAware methods are inherited; they should tolerate a null context.
        RedCompositeConverter<String> converter = new RedCompositeConverter<>();
        try {
            converter.addStatus(Mockito.mock(Status.class));
        } catch (Exception e) {
            fail("addStatus should not throw when context is null, but threw: " + e);
        }
    }

    @Test
    public void testAddInfoAndWarnDoNotThrow() {
        RedCompositeConverter<String> converter = new RedCompositeConverter<>();
        try {
            converter.addInfo("info message");
            converter.addWarn("warn message");
        } catch (Exception e) {
            fail("addInfo / addWarn should not throw, but threw: " + e);
        }
    }
}
