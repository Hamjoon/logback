package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.FormatInfo;
import ch.qos.logback.core.spi.Context;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import java.lang.reflect.Method;
import java.util.Collections;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class RedCompositeConverterTest {

    /**
     * Helper converter that simply returns the string representation of the event.
     */
    private static class EchoConverter extends Converter<Object> {
        @Override
        public String convert(Object event) {
            return String.valueOf(event);
        }
    }

    /**
     * Verify that the protected {@code getForegroundColorCode} method returns the
     * exact constant defined in {@link ANSIConstants#RED_FG}.
     */
    @Test
    public void testGetForegroundColorCodeReturnsRedConstant() throws Exception {
        RedCompositeConverter<Object> converter = new RedCompositeConverter<>();

        // The method is protected, use reflection to invoke it.
        Method method = ForegroundCompositeConverterBase.class
                .getDeclaredMethod("getForegroundColorCode", Object.class);
        method.setAccessible(true);
        Object result = method.invoke(converter, (Object) null);

        assertEquals("Foreground color code should be RED_FG constant",
                ANSIConstants.RED_FG, result);
    }

    /**
     * Verify that {@code convert} wraps the child converter output with the
     * expected ANSI red foreground code. The exact reset code is not part of the
     * contract of {@code RedCompositeConverter}, therefore we only assert that
     * the output starts with the red code and contains the original child output.
     */
    @Test
    public void testConvertWrapsChildOutputInRed() {
        // Arrange
        RedCompositeConverter<String> redConverter = new RedCompositeConverter<>();
        EchoConverter child = new EchoConverter();

        // The child converter must be set via the public API of CompositeConverter.
        redConverter.setChildConverter(child);

        // Act
        String result = redConverter.convert("payload");

        // Assert
        assertNotNull("Result of convert must not be null", result);
        assertThat("Result should start with the red ANSI code",
                result, startsWith(ANSIConstants.RED_FG));
        assertThat("Result should contain the original child output",
                result, containsString("payload"));
    }

    /**
     * Ensure that the {@code transform} method (inherited from
     * {@link ForegroundCompositeConverterBase}) correctly prefixes the supplied
     * string with the red colour code. We invoke the protected method via
     * reflection.
     */
    @Test
    public void testTransformPrefixesWithRedCode() throws Exception {
        RedCompositeConverter<String> converter = new RedCompositeConverter<>();

        // Access the protected transform method from the base class.
        Method transformMethod = CompositeConverter.class
                .getDeclaredMethod("transform", Object.class, String.class);
        transformMethod.setAccessible(true);

        String original = "original-text";
        String transformed = (String) transformMethod.invoke(converter, "event", original);

        assertNotNull("Transformed string must not be null", transformed);
        assertThat("Transformed string must start with RED_FG",
                transformed, startsWith(ANSIConstants.RED_FG));
        assertThat("Transformed string must contain the original text",
                transformed, containsString(original));
    }

    /**
     * Verify the LifeCycle contract: after {@code start()} the converter reports
     * {@code isStarted()} as {@code true}, and after {@code stop()} it reports
     * {@code false}.
     */
    @Test
    public void testLifeCycleStartStop() {
        RedCompositeConverter<Object> converter = new RedCompositeConverter<>();

        // Initially not started
        assertFalse("Converter should not be started before start()", converter.isStarted());

        // Start the converter
        converter.start();
        assertTrue("Converter should be started after start()", converter.isStarted());

        // Stop the converter
        converter.stop();
        assertFalse("Converter should not be started after stop()", converter.isStarted());
    }

    /**
     * The {@code toString()} method is inherited from {@link CompositeConverter}
     * and should never return {@code null}. We simply verify the contract.
     */
    @Test
    public void testToStringNeverNull() {
        RedCompositeConverter<Object> converter = new RedCompositeConverter<>();
        assertNotNull("toString() must never return null", converter.toString());
    }

    /**
     * Verify that the converter correctly handles a {@code null} child converter.
     * According to the contract of {@link CompositeConverter}, a {@code null}
     * child should result in an empty string (or at least not throw NPE) when
     * {@code convert} is invoked.
     */
    @Test
    public void testConvertWithNullChild() {
        RedCompositeConverter<Object> converter = new RedCompositeConverter<>();
        converter.setChildConverter(null); // explicitly set null

        // The convert method should not throw an exception and should return an
        // empty string (the most defensive behaviour).
        String result = converter.convert(new Object());

        assertNotNull("Result must not be null even when child is null", result);
        assertEquals("When child converter is null, convert should return empty string",
                "", result);
    }

    /**
     * Verify that option handling (inherited from {@link DynamicConverter}) works
     * without throwing exceptions. We set a dummy option list and retrieve the
     * first option.
     */
    @Test
    public void testOptionHandling() {
        RedCompositeConverter<String> converter = new RedCompositeConverter<>();
        converter.setOptionList(Collections.singletonList("dummyOption"));

        assertEquals("First option should be the one we set", "dummyOption", converter.getFirstOption());
    }

    /**
     * Verify that the converter can accept a {@link Context} object without
     * throwing an exception and that the same context can be retrieved back.
     */
    @Test
    public void testContextAware() {
        RedCompositeConverter<Object> converter = new RedCompositeConverter<>();
        Context dummyContext = new Context() {
            // Minimal stub implementation – all methods are defaults.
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

        converter.setContext(dummyContext);
        assertSame("Context returned should be the same instance that was set",
                dummyContext, converter.getContext());
    }
}
