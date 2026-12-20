package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class GreenCompositeConverterTest {

    /**
     * Simple concrete {@link Converter} that returns a constant string.
     */
    private static class StubConverter extends Converter<String> {
        private final String toReturn;

        StubConverter(String toReturn) {
            this.toReturn = toReturn;
        }

        @Override
        public String convert(String event) {
            return toReturn;
        }
    }

    /**
     * Verify that the protected {@code getForegroundColorCode} method returns the
     * expected ANSI green foreground constant.
     */
    @Test
    public void testGetForegroundColorCode() throws Exception {
        GreenCompositeConverter<String> converter = new GreenCompositeConverter<>();

        Method method = ForegroundCompositeConverterBase.class
                .getDeclaredMethod("getForegroundColorCode", Object.class);
        method.setAccessible(true);

        String result = (String) method.invoke(converter, "anyEvent");
        assertThat(result, is(ANSIConstants.GREEN_FG));
    }

    /**
     * Verify that {@code transform} decorates the incoming string with the green
     * ANSI code and the default (reset) code.
     */
    @Test
    public void testTransformAddsGreenCodes() throws Exception {
        GreenCompositeConverter<String> converter = new GreenCompositeConverter<>();

        Method method = ForegroundCompositeConverterBase.class
                .getDeclaredMethod("transform", Object.class, String.class);
        method.setAccessible(true);

        String payload = "payload";
        String transformed = (String) method.invoke(converter, "event", payload);

        // Expected format: GREEN + original + DEFAULT (reset)
        String expected = ANSIConstants.GREEN_FG + payload + ANSIConstants.DEFAULT;
        assertThat(transformed, is(expected));
    }

    /**
     * Verify that {@code convert} delegates to the child converter and then
     * applies the green colour wrapping.
     */
    @Test
    public void testConvertWrapsChildOutputInGreen() {
        GreenCompositeConverter<String> converter = new GreenCompositeConverter<>();

        // Child that simply returns a known string
        StubConverter child = new StubConverter("child-output");
        converter.setChildConverter(child);

        // Convert with a dummy event (the event itself is irrelevant for colour)
        String result = converter.convert("dummy-event");

        // The result must start with the green code and end with the default code
        assertThat(result, startsWith(ANSIConstants.GREEN_FG));
        assertThat(result, endsWith(ANSIConstants.DEFAULT));

        // The payload inside must be exactly the child output
        String inside = result.substring(ANSIConstants.GREEN_FG.length(),
                result.length() - ANSIConstants.DEFAULT.length());
        assertThat(inside, is("child-output"));
    }

    /**
     * Verify the LifeCycle contract inherited from {@link DynamicConverter}.
     */
    @Test
    public void testLifeCycleBehaviour() {
        GreenCompositeConverter<String> converter = new GreenCompositeConverter<>();

        // Initially not started
        assertFalse(converter.isStarted());

        // After start it must report started
        converter.start();
        assertTrue(converter.isStarted());

        // After stop it must report not started
        converter.stop();
        assertFalse(converter.isStarted());
    }

    /**
     * Ensure that {@code toString} returns a non‑null, informative value.
     * This indirectly checks that the class does not throw when its
     * {@code toString} implementation (in the super‑class) is exercised.
     */
    @Test
    public void testToStringIsNonNull() {
        GreenCompositeConverter<String> converter = new GreenCompositeConverter<>();
        assertNotNull(converter.toString());
        // The string should contain the class name for easier debugging
        assertThat(converter.toString(), containsString(GreenCompositeConverter.class.getSimpleName()));
    }

    /**
     * Verify that the converter works correctly when the child converter returns
     * {@code null}. The expected behaviour (as defined in the parent class) is
     * to return {@code null} without attempting colour wrapping.
     */
    @Test
    public void testConvertWithNullChildOutput() {
        GreenCompositeConverter<String> converter = new GreenCompositeConverter<>();

        // Child that deliberately returns null
        StubConverter nullChild = new StubConverter(null);
        converter.setChildConverter(nullChild);

        String result = converter.convert("event");
        // When the child returns null, the composite should also return null
        assertNull(result);
    }

    /**
     * Verify that {@code setContext} and {@code getContext} work as per the
     * {@link ContextAware} contract.
     */
    @Test
    public void testContextAware() {
        GreenCompositeConverter<String> converter = new GreenCompositeConverter<>();
        Context dummyContext = new Context() {
            // Minimal stub implementation – all methods are no‑ops
            public void addStatus(Status status) {}
            public void addInfo(String msg) {}
            public void addInfo(String msg, Throwable ex) {}
            public void addWarn(String msg) {}
            public void addWarn(String msg, Throwable ex) {}
            public void addError(String msg) {}
            public void addError(String msg, Throwable ex) {}
            public void setContext(Context context) {}
            public Context getContext() { return this; }
        };

        converter.setContext(dummyContext);
        assertSame(dummyContext, converter.getContext());
    }
}
