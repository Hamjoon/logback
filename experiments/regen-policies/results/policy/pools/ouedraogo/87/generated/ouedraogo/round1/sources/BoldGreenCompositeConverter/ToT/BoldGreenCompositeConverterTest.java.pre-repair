package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class BoldGreenCompositeConverterTest {

    /**
     * Simple concrete {@link Converter} that always returns the same string.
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
     * Verify that the protected {@code getForegroundColorCode} method returns the
     * expected ANSI sequence (bold + green foreground) for a normal event and for {@code null}.
     */
    @Test
    public void testGetForegroundColorCode() throws Exception {
        BoldGreenCompositeConverter<String> converter = new BoldGreenCompositeConverter<>();

        // Use reflection to access the protected method
        Method method = BoldGreenCompositeConverter.class.getDeclaredMethod("getForegroundColorCode", Object.class);
        method.setAccessible(true);

        String codeForNonNull = (String) method.invoke(converter, "anyEvent");
        String codeForNull = (String) method.invoke(converter, null);

        String expected = ANSIConstants.BOLD + ANSIConstants.GREEN_FG;
        assertEquals("Foreground code must be BOLD + GREEN_FG for a non‑null event", expected, codeForNonNull);
        assertEquals("Foreground code must be BOLD + GREEN_FG for a null event", expected, codeForNull);
    }

    /**
     * Ensure that the converter correctly wraps the child converter's output
     * with the bold‑green ANSI prefix.  The exact suffix (reset code) is not part
     * of {@link BoldGreenCompositeConverter}'s contract, therefore the test only
     * checks the prefix and the presence of the child output.
     */
    @Test
    public void testConvertWrapsChildOutputWithAnsiPrefix() {
        // Arrange
        BoldGreenCompositeConverter<String> converter = new BoldGreenCompositeConverter<>();
        FixedStringConverter<String> child = new FixedStringConverter<>("payload");
        converter.setChildConverter(child);
        converter.start(); // life‑cycle must be started before conversion

        // Act
        String result = converter.convert("event");

        // Assert
        assertNotNull("Result must not be null after start()", result);
        assertTrue("Result must start with the ANSI bold‑green prefix",
                result.startsWith(ANSIConstants.BOLD + ANSIConstants.GREEN_FG));
        assertTrue("Result must contain the child converter's output",
                result.contains("payload"));
    }

    /**
     * Verify the LifeCycle behaviour inherited from {@link ch.qos.logback.core.spi.LifeCycle}.
     * After {@code start()} the converter reports {@code isStarted()==true},
     * and after {@code stop()} it reports {@code false}.
     */
    @Test
    public void testLifeCycleStartStop() {
        BoldGreenCompositeConverter<String> converter = new BoldGreenCompositeConverter<>();

        assertFalse("Initially the converter must not be started", converter.isStarted());

        converter.start();
        assertTrue("After start() the converter must be started", converter.isStarted());

        converter.stop();
        assertFalse("After stop() the converter must not be started", converter.isStarted());
    }

    /**
     * The {@code toString()} implementation of {@link CompositeConverter}
     * should never return {@code null}.  This test simply guarantees that
     * invoking {@code toString()} on a freshly created instance does not
     * throw an exception and yields a non‑null string.
     */
    @Test
    public void testToStringIsNonNull() {
        BoldGreenCompositeConverter<String> converter = new BoldGreenCompositeConverter<>();
        String description = converter.toString();
        assertNotNull("toString() must never return null", description);
    }
}
