package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class MagentaCompositeConverterTest {

    /**
     * Helper converter that simply returns a predefined string.
     */
    private static class StubConverter extends Converter<String> {
        private final String value;

        StubConverter(String value) {
            this.value = value;
        }

        @Override
        public String convert(String event) {
            return value;
        }
    }

    /**
     * 1. Verify that the overridden getForegroundColorCode() method
     *    always returns the magenta ANSI code, irrespective of the event
     *    (including a null event).
     */
    @Test
    public void testGetForegroundColorCodeReturnsMagenta() {
        MagentaCompositeConverter<String> converter = new MagentaCompositeConverter<>();

        // the method is protected in the base class, we can access it via reflection
        try {
            Method method = ForegroundCompositeConverterBase.class
                    .getDeclaredMethod("getForegroundColorCode", Object.class);
            method.setAccessible(true);

            String codeWithNull = (String) method.invoke(converter, (Object) null);
            String codeWithEvent = (String) method.invoke(converter, "anyEvent");

            assertThat("ANSI magenta code should be returned", codeWithNull,
                    equalTo(ANSIConstants.MAGENTA_FG));
            assertThat("ANSI magenta code should be returned for any event", codeWithEvent,
                    equalTo(ANSIConstants.MAGENTA_FG));
        } catch (Exception e) {
            fail("Reflection failed: " + e.getMessage());
        }
    }

    /**
     * 2. The protected transform() method should wrap the incoming string
     *    with the magenta foreground code and the reset code.
     */
    @Test
    public void testTransformWrapsWithColorCodes() {
        MagentaCompositeConverter<String> converter = new MagentaCompositeConverter<>();

        try {
            Method transformMethod = ForegroundCompositeConverterBase.class
                    .getDeclaredMethod("transform", Object.class, String.class);
            transformMethod.setAccessible(true);

            String input = "payload";
            String result = (String) transformMethod.invoke(converter, "anyEvent", input);

            String expected = ANSIConstants.MAGENTA_FG + input + ANSIConstants.DEFAULT_FG;
            assertThat("Transform should prepend magenta code and append reset code",
                    result, equalTo(expected));
        } catch (Exception e) {
            fail("Reflection failed while testing transform: " + e.getMessage());
        }
    }

    /**
     * 3. Edge case: transform() receives a null input string.
     *    Expected behaviour – it should not throw NPE and should still
     *    produce a correctly wrapped (null‑treated‑as‑empty) result.
     */
    @Test
    public void testTransformHandlesNullInputGracefully() {
        MagentaCompositeConverter<String> converter = new MagentaCompositeConverter<>();

        try {
            Method transformMethod = ForegroundCompositeConverterBase.class
                    .getDeclaredMethod("transform", Object.class, String.class);
            transformMethod.setAccessible(true);

            String result = (String) transformMethod.invoke(converter, "anyEvent", null);

            // When the input is null, the base implementation usually treats it as empty string.
            String expected = ANSIConstants.MAGENTA_FG + "" + ANSIConstants.DEFAULT_FG;
            assertThat("Transform should handle null input without throwing", result, equalTo(expected));
        } catch (Exception e) {
            fail("Reflection failed while testing transform with null input: " + e.getMessage());
        }
    }

    /**
     * 4. Verify LifeCycle behaviour inherited from DynamicConverter.
     *    start() should set isStarted() to true; stop() should revert it.
     */
    @Test
    public void testLifecycleStartStop() {
        MagentaCompositeConverter<String> converter = new MagentaCompositeConverter<>();

        // initially not started
        assertFalse("Converter should not be started initially", converter.isStarted());

        // start and verify
        converter.start();
        assertTrue("Converter should be started after start()", converter.isStarted());

        // stop and verify
        converter.stop();
        assertFalse("Converter should not be started after stop()", converter.isStarted());
    }

    /**
     * 5. When a child converter is attached, convert() should delegate to the child,
     *    then apply the magenta colour wrapping.
     */
    @Test
    public void testConvertWithChildConverter() {
        MagentaCompositeConverter<String> converter = new MagentaCompositeConverter<>();
        StubConverter child = new StubConverter("child-output");
        converter.setChildConverter(child);

        // invoke the public convert method
        String result = converter.convert("event");

        // Expected: magenta code + child output + reset code
        String expected = ANSIConstants.MAGENTA_FG + "child-output" + ANSIConstants.DEFAULT_FG;
        assertThat("convert() should wrap child output with magenta ANSI codes", result, equalTo(expected));
    }

    /**
     * 6. Edge case: no child converter is set. According to the contract of
     *    CompositeConverter, convert() should return null (or empty) rather than
     *    throwing an exception.
     */
    @Test
    public void testConvertWithoutChildConverter() {
        MagentaCompositeConverter<String> converter = new MagentaCompositeConverter<>();

        // No child is set
        String result = converter.convert("event");

        // The exact contract of CompositeConverter is that a null child yields null.
        // We assert that the method does not throw and returns null.
        assertNull("convert() should return null when no child converter is set", result);
    }

    /**
     * 7. Verify that the toString() implementation (inherited from CompositeConverter)
     *    does not throw and contains class name information.
     */
    @Test
    public void testToStringDoesNotThrow() {
        MagentaCompositeConverter<String> converter = new MagentaCompositeConverter<>();
        String description = converter.toString();

        assertNotNull("toString() should not return null", description);
        assertThat("toString() should contain class name", description, containsString("MagentaCompositeConverter"));
    }
}
