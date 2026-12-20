package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Comprehensive JUnit‑4 test suite for {@link YellowCompositeConverter}.
 *
 * The tests cover:
 * <ul>
 *   <li>Correct ANSI colour code returned by {@code getForegroundColorCode}</li>
 *   <li>Proper wrapping of a child converter's output by {@code convert}</li>
 *   <li>Behaviour when no child converter is set</li>
 *   <li>Getter / setter for the child converter</li>
 *   <li>Life‑cycle handling (start/stop/isStarted)</li>
 * </ul>
 *
 * No external mocking frameworks are used – only concrete implementations
 * that exist in the public API are instantiated.
 */
public class YellowCompositeConverterTest {

    /**
     * Helper converter that simply returns a predefined string.
     */
    private static class DummyConverter extends Converter<String> {
        private final String toReturn;

        DummyConverter(String toReturn) {
            this.toReturn = toReturn;
        }

        @Override
        public String convert(String event) {
            return toReturn;
        }
    }

    /**
     * Retrieves the value of a static field via reflection.
     */
    private static String getStaticStringField(String className, String fieldName) throws Exception {
        Class<?> clazz = Class.forName(className);
        Field field = clazz.getDeclaredField(fieldName);
        field.setAccessible(true);
        return (String) field.get(null);
    }

    /**
     * Accesses the protected {@code transform} method via reflection.
     */
    private static String invokeTransform(YellowCompositeConverter<String> converter,
                                           String event,
                                           String input) throws Exception {
        Method m = ForegroundCompositeConverterBase.class
                .getDeclaredMethod("transform", Object.class, String.class);
        m.setAccessible(true);
        return (String) m.invoke(converter, event, input);
    }

    @Test
    public void testGetForegroundColorCodeReturnsConstant() throws Exception {
        YellowCompositeConverter<String> converter = new YellowCompositeConverter<>();
        // Expected value from the ANSIConstants class
        String expected = getStaticStringField(
                "ch.qos.logback.core.pattern.color.ANSIConstants",
                "YELLOW_FG");

        String actual = converter.getForegroundColorCode("any-event");
        assertEquals("Foreground colour code must match ANSIConstants.YELLOW_FG",
                expected, actual);
    }

    @Test
    public void testConvertWrapsChildOutputWithAnsiCodes() throws Exception {
        YellowCompositeConverter<String> converter = new YellowCompositeConverter<>();

        // Child that returns a known payload
        DummyConverter child = new DummyConverter("payload");
        converter.setChildConverter(child);

        // Perform conversion
        String result = converter.convert("event");

        // Expected ANSI codes
        String yellow = getStaticStringField(
                "ch.qos.logback.core.pattern.color.ANSIConstants",
                "YELLOW_FG");
        String reset = null;
        try {
            reset = getStaticStringField(
                    "ch.qos.logback.core.pattern.color.ANSIConstants",
                    "DEFAULT_FG");
        } catch (Exception ignored) {
            // If DEFAULT_FG does not exist, we only verify the prefix.
        }

        assertNotNull("Result of convert must not be null", result);
        assertTrue("Result must start with the yellow foreground code",
                result.startsWith(yellow));
        assertTrue("Result must contain the child payload",
                result.contains("payload"));
        if (reset != null) {
            assertTrue("Result must end with the default reset code",
                    result.endsWith(reset));
        }
    }

    @Test
    public void testTransformMethodDirectly() throws Exception {
        YellowCompositeConverter<String> converter = new YellowCompositeConverter<>();

        String input = "inner";
        String transformed = invokeTransform(converter, "event", input);

        String yellow = getStaticStringField(
                "ch.qos.logback.core.pattern.color.ANSIConstants",
                "YELLOW_FG");
        String reset = null;
        try {
            reset = getStaticStringField(
                    "ch.qos.logback.core.pattern.color.ANSIConstants",
                    "DEFAULT_FG");
        } catch (Exception ignored) {
        }

        assertNotNull("Transformed string must not be null", transformed);
        assertTrue("Transformed string must start with yellow code",
                transformed.startsWith(yellow));
        assertTrue("Transformed string must contain the original input",
                transformed.contains(input));
        if (reset != null) {
            assertTrue("Transformed string must end with reset code",
                    transformed.endsWith(reset));
        }
    }

    @Test
    public void testConvertWithNoChildConverter() {
        YellowCompositeConverter<String> converter = new YellowCompositeConverter<>();

        // No child has been set – the implementation in the base class should
        // handle this gracefully (most Logback versions return null).
        String result = converter.convert("event");
        assertNull("When no child converter is set, convert should return null", result);
    }

    @Test
    public void testChildConverterGetterAndSetter() {
        YellowCompositeConverter<String> converter = new YellowCompositeConverter<>();
        DummyConverter child = new DummyConverter("x");
        converter.setChildConverter(child);
        assertSame("Getter must return the same instance that was set",
                child, converter.getChildConverter());
    }

    @Test
    public void testLifeCycleStartStop() {
        YellowCompositeConverter<String> converter = new YellowCompositeConverter<>();

        // Initially not started
        assertFalse("Converter should not be started initially", converter.isStarted());

        // Start the component
        converter.start();
        assertTrue("Converter must be started after start()", converter.isStarted());

        // Stop the component
        converter.stop();
        assertFalse("Converter must not be started after stop()", converter.isStarted());
    }

    @Test
    public void testContextAwareMethodsDoNotThrow() {
        YellowCompositeConverter<String> converter = new YellowCompositeConverter<>();

        // Use a dummy Context implementation (can be null for the purpose of this test)
        Context dummyContext = null;
        converter.setContext(dummyContext);
        assertNull("getContext should return the same null context that was set",
                converter.getContext());

        // Status handling – we simply ensure the methods accept nulls without NPE
        converter.addInfo("info message");
        converter.addWarn("warn message");
        converter.addError("error message");
        converter.addStatus((Status) null);
    }
}
