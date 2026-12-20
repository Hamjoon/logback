package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.FormatInfo;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class BoldCyanCompositeConverterTest {

    /**
     * Simple {@link Converter} implementation that just returns the supplied event string.
     */
    private static class EchoConverter extends Converter<String> {
        @Override
        public String convert(String event) {
            return event;
        }
    }

    /**
     * Simple {@link Converter} implementation that always returns {@code null}.
     */
    private static class NullReturningConverter extends Converter<String> {
        @Override
        public String convert(String event) {
            return null;
        }
    }

    /**
     * Helper to invoke the protected {@code getForegroundColorCode} method via reflection.
     */
    private String invokeGetForegroundColorCode(BoldCyanCompositeConverter<String> converter, String event) {
        try {
            Method m = BoldCyanCompositeConverter.class.getDeclaredMethod("getForegroundColorCode", Object.class);
            m.setAccessible(true);
            return (String) m.invoke(converter, event);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Verify that {@code getForegroundColorCode} returns the expected ANSI sequence
     * (bold + cyan foreground).
     */
    @Test
    public void testGetForegroundColorCode_ReturnsBoldCyan() {
        BoldCyanCompositeConverter<String> converter = new BoldCyanCompositeConverter<>();
        String code = invokeGetForegroundColorCode(converter, "anyEvent");
        assertThat("Foreground code should be BOLD + CYAN_FG",
                code, is(ANSIConstants.BOLD + ANSIConstants.CYAN_FG));
    }

    /**
     * When a child converter produces a non‑null string, the {@code convert} method
     * must wrap the output with the bold‑cyan ANSI prefix and the default reset code.
     */
    @Test
    public void testConvert_WrapsChildOutputWithBoldCyanAndReset() {
        BoldCyanCompositeConverter<String> converter = new BoldCyanCompositeConverter<>();
        converter.setChildConverter(new EchoConverter());

        String input = "payload";
        String result = converter.convert(input);

        String expected = ANSIConstants.BOLD + ANSIConstants.CYAN_FG + input + ANSIConstants.DEFAULT;
        assertEquals("Converted output should be wrapped with bold cyan and reset codes", expected, result);
    }

    /**
     * If the child converter returns {@code null}, the composite converter should also
     * return {@code null} (no wrapping should be performed).
     */
    @Test
    public void testConvert_WithNullChildResult_ReturnsNull() {
        BoldCyanCompositeConverter<String> converter = new BoldCyanCompositeConverter<>();
        converter.setChildConverter(new NullReturningConverter());

        String result = converter.convert("doesNotMatter");
        assertNull("When child returns null, convert should return null", result);
    }

    /**
     * The protected {@code transform} method should produce the same wrapped string
     * as the public {@code convert} when given a non‑null payload.
     * This test accesses {@code transform} via reflection.
     */
    @Test
    public void testTransform_ProducesSameResultAsConvert() throws Exception {
        BoldCyanCompositeConverter<String> converter = new BoldCyanCompositeConverter<>();
        converter.setChildConverter(new EchoConverter());

        // Use reflection to access the protected transform method
        Method transformMethod = BoldCyanCompositeConverter.class.getSuperclass()
                .getSuperclass() // CompositeConverterBase -> CompositeConverter -> DynamicConverter
                .getDeclaredMethod("transform", Object.class, String.class);
        transformMethod.setAccessible(true);

        String payload = "inner";
        String transformed = (String) transformMethod.invoke(converter, payload, payload);
        String expected = ANSIConstants.BOLD + ANSIConstants.CYAN_FG + payload + ANSIConstants.DEFAULT;
        assertEquals("transform should wrap the supplied string with the correct ANSI codes", expected, transformed);
    }

    /**
     * Verify that the converter correctly propagates the {@code ContextAware} contract
     * (setting and getting a {@link Context}). This does not depend on Logback internals,
     * it simply checks that the default implementations from the super‑classes work
     * without throwing.
     */
    @Test
    public void testContextAware_SetAndGetContext() {
        BoldCyanCompositeConverter<String> converter = new BoldCyanCompositeConverter<>();
        Context dummyContext = new Context() {
            // Minimal stub implementation – all methods are no‑ops for the purpose of this test.
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
            @Override public String getName() { return "dummy"; }
            @Override public void setName(String name) {}
            @Override public void start() {}
            @Override public void stop() {}
            @Override public boolean isStarted() { return true; }
        };

        // No exception should be thrown
        converter.setContext(dummyContext);
        assertSame("Context should be retrievable after being set", dummyContext, converter.getContext());
    }

    /**
     * Ensure that the {@code toString} implementation (inherited from {@link CompositeConverter})
     * does not throw and contains the class name, which aids debugging.
     */
    @Test
    public void testToString_IncludesClassName() {
        BoldCyanCompositeConverter<String> converter = new BoldCyanCompositeConverter<>();
        String s = converter.toString();
        assertNotNull("toString should never return null", s);
        assertThat("toString should contain the simple class name", s, containsString(BoldCyanCompositeConverter.class.getSimpleName()));
    }
}
