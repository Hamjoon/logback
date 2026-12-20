package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class BoldBlueCompositeConverterTest {

    /**
     * Simple concrete {@link Converter} that returns a predefined string.
     */
    private static class FixedStringConverter<E> extends Converter<E> {
        private final String value;

        FixedStringConverter(String value) {
            this.value = value;
        }

        @Override
        public String convert(E event) {
            return value;
        }
    }

    /**
     * Verify that {@link BoldBlueCompositeConverter#getForegroundColorCode(Object)}
     * returns the concatenation of the {@code BOLD} and {@code BLUE_FG} constants.
     */
    @Test
    public void testGetForegroundColorCode() {
        BoldBlueCompositeConverter<Object> converter = new BoldBlueCompositeConverter<>();
        // The method is protected in the superclass, but we can reach it through
        // a subclass that exposes it for testing.
        class Exposer extends BoldBlueCompositeConverter<Object> {
            String expose(Object e) {
                return super.getForegroundColorCode(e);
            }
        }
        Exposer exposer = new Exposer();
        String code = exposer.expose(new Object());
        assertEquals(ANSIConstants.BOLD + ANSIConstants.BLUE_FG, code);
    }

    /**
     * The {@code convert} method should wrap the child converter's output with the
     * bold‑blue ANSI codes and terminate with the reset code.
     */
    @Test
    public void testConvertWrapsWithBoldBlueAndReset() {
        // Arrange
        BoldBlueCompositeConverter<Object> converter = new BoldBlueCompositeConverter<>();
        FixedStringConverter<Object> child = new FixedStringConverter<>("payload");
        converter.setChildConverter(child);
        converter.start(); // ensure the converter is in the started state

        // Act
        String result = converter.convert(null); // event is irrelevant for our child

        // Assert
        String expected = ANSIConstants.BOLD + ANSIConstants.BLUE_FG
                + "payload"
                + ANSIConstants.DEFAULT; // reset / default colour
        assertEquals(expected, result);
    }

    /**
     * When the child converter returns {@code null}, the composite converter should
     * also return {@code null} (no wrapping should be performed).
     */
    @Test
    public void testConvertPropagatesNullFromChild() {
        // Arrange
        BoldBlueCompositeConverter<Object> converter = new BoldBlueCompositeConverter<>();
        FixedStringConverter<Object> child = new FixedStringConverter<>(null);
        converter.setChildConverter(child);
        converter.start();

        // Act
        String result = converter.convert(new Object());

        // Assert
        assertNull(result);
    }

    /**
     * Verify that the protected {@code transform} method correctly handles an empty
     * string (it should still prepend the colour codes and append the reset code).
     */
    @Test
    public void testTransformWithEmptyString() throws Exception {
        // Arrange
        BoldBlueCompositeConverter<Object> converter = new BoldBlueCompositeConverter<>();
        // Use reflection to access the protected method defined in the superclass
        java.lang.reflect.Method transformMethod = BoldBlueCompositeConverter.class
                .getSuperclass() // ForegroundCompositeConverterBase
                .getDeclaredMethod("transform", Object.class, String.class);
        transformMethod.setAccessible(true);

        // Act
        String transformed = (String) transformMethod.invoke(converter, new Object(), "");

        // Assert
        String expected = ANSIConstants.BOLD + ANSIConstants.BLUE_FG
                + "" // empty payload
                + ANSIConstants.DEFAULT;
        assertEquals(expected, transformed);
    }

    /**
     * The {@code toString} implementation inherited from {@link CompositeConverter}
     * should contain the class name of the concrete converter.
     */
    @Test
    public void testToStringContainsClassName() {
        BoldBlueCompositeConverter<Object> converter = new BoldBlueCompositeConverter<>();
        String description = converter.toString();
        assertThat(description, containsString(BoldBlueCompositeConverter.class.getSimpleName()));
    }

    /**
     * Ensure that the converter correctly reports its lifecycle state after start/stop.
     */
    @Test
    public void testLifecycle() {
        BoldBlueCompositeConverter<Object> converter = new BoldBlueCompositeConverter<>();
        assertFalse(converter.isStarted());

        converter.start();
        assertTrue(converter.isStarted());

        converter.stop();
        assertFalse(converter.isStarted());
    }

    /**
     * Verify that option handling does not interfere with colour generation.
     */
    @Test
    public void testOptionListDoesNotAffectOutput() {
        BoldBlueCompositeConverter<Object> converter = new BoldBlueCompositeConverter<>();
        // set a dummy option list
        converter.setOptionList(java.util.Collections.singletonList("unused"));
        FixedStringConverter<Object> child = new FixedStringConverter<>("optTest");
        converter.setChildConverter(child);
        converter.start();

        String result = converter.convert(null);
        String expected = ANSIConstants.BOLD + ANSIConstants.BLUE_FG
                + "optTest"
                + ANSIConstants.DEFAULT;
        assertEquals(expected, result);
    }
}
