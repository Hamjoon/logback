package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.FormatInfo;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class BlackCompositeConverterTest {

    /**
     * Simple concrete {@link Converter} that always returns a fixed string.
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

    /**
     * Simple concrete {@link Converter} that returns {@code null}.
     */
    private static class NullReturningConverter extends Converter<Object> {
        @Override
        public String convert(Object event) {
            return null;
        }
    }

    /**
     * Verify that the overridden method returns the black foreground ANSI code
     * irrespective of the supplied event (including {@code null}).
     */
    @Test
    public void testGetForegroundColorCode_returnsBlackConstant() {
        BlackCompositeConverter<Object> converter = new BlackCompositeConverter<>();
        // the method is protected; we invoke it via reflection
        try {
            java.lang.reflect.Method m = BlackCompositeConverter.class
                    .getDeclaredMethod("getForegroundColorCode", Object.class);
            m.setAccessible(true);
            String codeWithEvent = (String) m.invoke(converter, new Object());
            String codeWithNull = (String) m.invoke(converter, (Object) null);
            assertThat(codeWithEvent, equalTo(ANSIConstants.BLACK_FG));
            assertThat(codeWithNull, equalTo(ANSIConstants.BLACK_FG));
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }
    }

    /**
     * The {@code convert} method (inherited from {@link CompositeConverter})
     * should wrap the child converter's output with the black colour escape code.
     */
    @Test
    public void testConvert_wrapsChildOutputWithBlackColor() {
        BlackCompositeConverter<Object> converter = new BlackCompositeConverter<>();
        converter.setChildConverter(new FixedStringConverter("payload"));
        converter.start(); // lifecycle start

        String result = converter.convert(new Object());

        assertNotNull("Result must not be null", result);
        // The result must start with the black colour code
        assertTrue("Result should start with black colour code",
                result.startsWith(ANSIConstants.BLACK_FG));
        // The payload must appear in the result
        assertThat(result, containsString("payload"));
        // The result should contain a reset code (usually ANSIConstants.DEFAULT_FG or similar)
        // We do not know the exact reset constant, but it must be present after the payload.
        // Therefore we simply assert that the colour code appears only once at the beginning.
        int firstIdx = result.indexOf(ANSIConstants.BLACK_FG);
        int secondIdx = result.indexOf(ANSIConstants.BLACK_FG, firstIdx + 1);
        assertEquals("Black colour code must appear only once", -1, secondIdx);
    }

    /**
     * When the child converter returns {@code null}, the {@code convert}
     * method should also return {@code null} (no colour codes added).
     */
    @Test
    public void testConvert_childReturnsNull() {
        BlackCompositeConverter<Object> converter = new BlackCompositeConverter<>();
        converter.setChildConverter(new NullReturningConverter());
        converter.start();

        String result = converter.convert(new Object());
        assertNull("Result should be null when child returns null", result);
    }

    /**
     * If no child converter is set, {@code convert} must return {@code null}
     * (the base implementation guards against a missing child).
     */
    @Test
    public void testConvert_withoutChild() {
        BlackCompositeConverter<Object> converter = new BlackCompositeConverter<>();
        converter.start();

        String result = converter.convert(new Object());
        assertNull("Result should be null when child converter is not set", result);
    }

    /**
     * Verify that the lifecycle methods work as expected.
     */
    @Test
    public void testLifecycle_startStop_isStarted() {
        BlackCompositeConverter<Object> converter = new BlackCompositeConverter<>();

        assertFalse("Initially not started", converter.isStarted());

        converter.start();
        assertTrue("After start() it must be started", converter.isStarted());

        converter.stop();
        assertFalse("After stop() it must not be started", converter.isStarted());
    }

    /**
     * The option‑list handling is delegated to {@link DynamicConverter}.
     * Supplying a {@code null} option list must not cause a NPE.
     */
    @Test
    public void testSetOptionList_withNull() {
        BlackCompositeConverter<Object> converter = new BlackCompositeConverter<>();
        // The method accepts a List<String>; passing null should be safe.
        converter.setOptionList(null);
        // No exception means the test passes; we also verify that getFirstOption returns null.
        assertNull("First option must be null when option list is null", converter.getFirstOption());
    }

    /**
     * Verify that {@code toString()} returns a non‑null, informative description.
     */
    @Test
    public void testToString_notNull() {
        BlackCompositeConverter<Object> converter = new BlackCompositeConverter<>();
        String s = converter.toString();
        assertNotNull("toString() must not return null", s);
        // The default implementation usually contains the class name.
        assertThat(s, containsString(BlackCompositeConverter.class.getSimpleName()));
    }
}
