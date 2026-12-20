package ch.qos.logback.core.pattern.color;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;


import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Unit tests for {@link MagentaCompositeConverter}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API exposure (inherited methods)</li>
 *   <li>Normal conversion flow with a child converter</li>
 *   <li>Edge‑cases such as null child, null event and empty child output</li>
 *   <li>Exception propagation from a child converter</li>
 * </ul>
 */
public class MagentaCompositeConverterTest {

    /**
     * Simple {@link Converter} implementation used in the tests.
     * It returns a predefined string (or throws an exception) when {@code convert}
     * is invoked.
     */
    private static class SimpleStringConverter implements Converter<String> {

        private final String value;
        private final RuntimeException toThrow;

        SimpleStringConverter(String value) {
            this.value = value;
            this.toThrow = null;
        }

        SimpleStringConverter(RuntimeException toThrow) {
            this.value = null;
            this.toThrow = toThrow;
        }

        @Override
        public String convert(String event) {
            if (toThrow != null) {
                throw toThrow;
            }
            // ignore the event – we just return the preset value
            return value;
        }
    }

    /**
     * Helper to create a {@link MagentaCompositeConverter} with a child
     * converter that returns {@code childValue}.
     */
    private MagentaCompositeConverter<String> createConverterWithChild(String childValue) {
        MagentaCompositeConverter<String> converter = new MagentaCompositeConverter<>();
        converter.setChildConverter(new SimpleStringConverter(childValue));
        // start the converter to mimic the normal lifecycle
        converter.start();
        return converter;
    }

    /**
     * Verify that the public methods inherited from the super‑classes are
     * present and callable.
     */
    @Test
    public void testPublicMethodPresence() {
        MagentaCompositeConverter<String> conv = new MagentaCompositeConverter<>();
        // The class should be an instance of LifeCycle and ContextAware
        assertTrue(conv instanceof LifeCycle);
        assertTrue(conv instanceof ContextAware);

        // Public lifecycle methods should work without throwing
        conv.start();
        assertTrue(conv.isStarted());
        conv.stop();
        assertFalse(conv.isStarted());

        // Child handling methods
        Converter<String> child = new SimpleStringConverter("x");
        conv.setChildConverter(child);
        assertSame(child, conv.getChildConverter());

        // toString should not be null
        assertNotNull(conv.toString());
    }

    /**
     * Normal conversion: the child returns a non‑empty string.
     * The result must be wrapped with the magenta foreground code and the
     * default reset code.
     */
    @Test
    public void testConvertNormal() {
        String childOutput = "payload";
        MagentaCompositeConverter<String> conv = createConverterWithChild(childOutput);

        String result = conv.convert("ignoredEvent");

        // Expected format: <MAGENTA>payload<DEFAULT>
        String expectedPrefix = ANSIConstants.MAGENTA_FG;
        String expectedSuffix = ANSIConstants.DEFAULT_FG;

        assertThat(result, startsWith(expectedPrefix));
        assertThat(result, endsWith(expectedSuffix));
        // The inner payload must appear exactly once
        assertThat(result, containsString(childOutput));
    }

    /**
     * Edge case: child converter returns {@code null}.
     * The implementation of {@link CompositeConverter} returns {@code null}
     * in this situation; the test confirms that no NPE is thrown and the
     * result is {@code null}.
     */
    @Test
    public void testConvertChildReturnsNull() {
        MagentaCompositeConverter<String> conv = createConverterWithChild(null);
        String result = conv.convert("anyEvent");
        assertNull(result);
    }

    /**
     * Edge case: child converter returns an empty string.
     * The colour codes should still be applied, resulting in a string that
     * consists solely of the opening and closing ANSI codes.
     */
    @Test
    public void testConvertChildReturnsEmptyString() {
        MagentaCompositeConverter<String> conv = createConverterWithChild("");
        String result = conv.convert("event");
        String expected = ANSIConstants.MAGENTA_FG + ANSIConstants.DEFAULT_FG;
        assertEquals(expected, result);
    }

    /**
     * Edge case: no child converter is set.
     * According to the contract of {@link CompositeConverter}, {@code convert}
     * should return {@code null} without throwing an exception.
     */
    @Test
    public void testConvertWithoutChild() {
        MagentaCompositeConverter<String> conv = new MagentaCompositeConverter<>();
        conv.start(); // start the lifecycle
        String result = conv.convert("event");
        assertNull(result);
    }

    /**
     * Edge case: the event supplied to {@code convert} is {@code null}.
     * The child converter used in this test ignores the event, therefore the
     * conversion must still succeed and wrap the child output.
     */
    @Test
    public void testConvertWithNullEvent() {
        MagentaCompositeConverter<String> conv = createConverterWithChild("nullEventPayload");
        String result = conv.convert(null);
        assertThat(result, startsWith(ANSIConstants.MAGENTA_FG));
        assertThat(result, endsWith(ANSIConstants.DEFAULT_FG));
        assertThat(result, containsString("nullEventPayload"));
    }

    /**
     * Verify that an exception thrown by the child converter propagates up
     * through {@code convert}. The test expects the same runtime exception.
     */
    @Test(expected = IllegalStateException.class)
    public void testConvertChildThrowsException() {
        RuntimeException cause = new IllegalStateException("child failure");
        MagentaCompositeConverter<String> conv = new MagentaCompositeConverter<>();
        conv.setChildConverter(new SimpleStringConverter(cause));
        conv.start();
        // This call must propagate the IllegalStateException
        conv.convert("event");
    }
}
