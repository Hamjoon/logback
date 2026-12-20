package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.FormatInfo;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.util.Arrays;
import java.util.List;

/**
 * Unit tests for {@link BlackCompositeConverter}.
 *
 * The tests cover:
 * <ul>
 *   <li>the concrete implementation of {@code getForegroundColorCode}</li>
 *   <li>the {@code convert} method when a child converter is present</li>
 *   <li>behaviour when no child converter is set</li>
 *   <li>LifeCycle handling (start/stop)</li>
 *   <li>option list handling inherited from {@link DynamicConverter}</li>
 *   <li>child‑converter getter/setter</li>
 * </ul>
 */
public class BlackCompositeConverterTest {

    /**
     * Simple concrete {@link Converter} used in the tests.
     * It returns a fixed string regardless of the event.
     */
    private static class FixedStringConverter extends Converter<Object> {
        private final String value;

        FixedStringConverter(String value) {
            this.value = value;
        }

        @Override
        public String convert(Object event) {
            return value;
        }
    }

    /**
     * Verify that the overridden method returns the expected ANSI constant.
     */
    @Test
    public void testGetForegroundColorCode() {
        BlackCompositeConverter<Object> converter = new BlackCompositeConverter<>();
        // The method is protected; the test class resides in the same package,
        // therefore it is directly accessible.
        String code = converter.getForegroundColorCode(null);
        assertEquals("Foreground colour code must be BLACK_FG",
                ANSIConstants.BLACK_FG, code);
    }

    /**
     * When a child converter is set, {@code convert} must wrap the child's
     * output with the black foreground code and the default reset code.
     */
    @Test
    public void testConvertWrapsChildOutput() {
        BlackCompositeConverter<Object> converter = new BlackCompositeConverter<>();
        FixedStringConverter child = new FixedStringConverter("payload");
        converter.setChildConverter(child);

        String result = converter.convert(new Object());

        // Expected format: <BLACK_FG>payload<DEFAULT>
        assertThat("Result must start with the black foreground code",
                result, startsWith(ANSIConstants.BLACK_FG));
        assertThat("Result must end with the default reset code",
                result, endsWith(ANSIConstants.DEFAULT));
        assertThat("Result must contain the child's output",
                result, containsString("payload"));
    }

    /**
     * If no child converter is supplied, {@code convert} should return {@code null}
     * (the contract of {@link CompositeConverter} in Logback).
     */
    @Test
    public void testConvertWithoutChildReturnsNull() {
        BlackCompositeConverter<Object> converter = new BlackCompositeConverter<>();
        assertNull("convert should return null when child converter is not set",
                converter.convert(new Object()));
    }

    /**
     * Verify LifeCycle behaviour inherited from {@link DynamicConverter}.
     */
    @Test
    public void testLifeCycle() {
        BlackCompositeConverter<Object> converter = new BlackCompositeConverter<>();
        assertFalse("Initially not started", converter.isStarted());

        converter.start();
        assertTrue("After start() it must be started", converter.isStarted());

        converter.stop();
        assertFalse("After stop() it must not be started", converter.isStarted());
    }

    /**
     * Test option handling – setting a list and retrieving the first option.
     */
    @Test
    public void testOptionListHandling() {
        BlackCompositeConverter<Object> converter = new BlackCompositeConverter<>();
        List<String> options = Arrays.asList("opt1", "opt2");
        converter.setOptionList(options);

        assertEquals("First option must be 'opt1'",
                "opt1", converter.getFirstOption());

        assertSame("Option list must be the same instance that was set",
                options, converter.getOptionList());
    }

    /**
     * Child converter getter/setter round‑trip.
     */
    @Test
    public void testChildConverterGetterSetter() {
        BlackCompositeConverter<Object> converter = new BlackCompositeConverter<>();
        FixedStringConverter child = new FixedStringConverter("child");
        converter.setChildConverter(child);

        Converter<Object> retrieved = converter.getChildConverter();
        assertSame("Getter must return the same instance that was set", child, retrieved);
    }

    /**
     * The {@code toString()} implementation of {@link CompositeConverter}
     * includes the class name; this test simply ensures it does not throw
     * and returns a non‑null, non‑empty string.
     */
    @Test
    public void testToStringNotEmpty() {
        BlackCompositeConverter<Object> converter = new BlackCompositeConverter<>();
        String description = converter.toString();
        assertNotNull("toString must not return null", description);
        assertFalse("toString must not be empty", description.trim().isEmpty());
    }
}
