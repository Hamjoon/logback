package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.color.GrayCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * JUnit 4 test suite for {@link GrayCompositeConverter}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API discovery</li>
 *   <li>Normal behaviour of {@code convert(..)}</li>
 *   <li>Behaviour of the protected {@code getForegroundColorCode(..)} method</li>
 *   <li>Edge‑cases such as {@code null} events and {@code null} child output</li>
 * </ul>
 */
public class GrayCompositeConverterTest {

    /** Simple {@link Converter} implementation used as a child converter in the tests. */
    private static class StubConverter extends Converter<Object> {
        private final String valueToReturn;

        StubConverter(String valueToReturn) {
            this.valueToReturn = valueToReturn;
        }

        @Override
        public String convert(Object event) {
            return valueToReturn;
        }
    }

    /** Helper that creates a GrayCompositeConverter with the supplied child converter. */
    private GrayCompositeConverter<Object> createGrayConverter(Converter<Object> child) {
        GrayCompositeConverter<Object> gray = new GrayCompositeConverter<>();
        gray.setChildConverter(child);
        // start the lifecycle so that the converter behaves like a real, started component
        gray.start();
        return gray;
    }

    /**
     * 1. List of public methods of {@link GrayCompositeConverter}.
     *
     * The only public method declared (inherited) is:
     * <pre>
     *   public String convert(E event)
     * </pre>
     * All other relevant methods are protected or package‑private.
     */

    /** 2. Basic functionality test – the converter should wrap the child output with the gray ANSI codes. */
    @Test
    public void testConvertWrapsWithGrayCodes() {
        // Arrange
        StubConverter child = new StubConverter("payload");
        GrayCompositeConverter<Object> gray = createGrayConverter(child);
        Object dummyEvent = new Object();

        // Act
        String result = gray.convert(dummyEvent);

        // Assert
        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.BLACK_FG;
        String expectedSuffix = ANSIConstants.DEFAULT_COLOR; // usually the reset code
        assertNotNull("Result must not be null", result);
        assertTrue("Result must start with the gray prefix", result.startsWith(expectedPrefix));
        assertTrue("Result must end with the reset suffix", result.endsWith(expectedSuffix));
        assertTrue("Result must contain the original child output", result.contains("payload"));
    }

    /** 3. Edge case – passing a {@code null} event should still produce the colour codes (the method does not use the event). */
    @Test
    public void testConvertWithNullEvent() {
        // Arrange
        StubConverter child = new StubConverter("nullEventTest");
        GrayCompositeConverter<Object> gray = createGrayConverter(child);

        // Act
        String result = gray.convert(null);

        // Assert
        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.BLACK_FG;
        String expectedSuffix = ANSIConstants.DEFAULT_COLOR;
        assertNotNull(result);
        assertTrue(result.startsWith(expectedPrefix));
        assertTrue(result.endsWith(expectedSuffix));
        assertTrue(result.contains("nullEventTest"));
    }

    /** 4. Edge case – child converter returns {@code null}. The composite should still return the colour codes without throwing NPE. */
    @Test
    public void testConvertWhenChildReturnsNull() {
        // Arrange
        StubConverter childReturningNull = new StubConverter(null);
        GrayCompositeConverter<Object> gray = createGrayConverter(childReturningNull);
        Object event = new Object();

        // Act
        String result = gray.convert(event);

        // Assert
        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.BLACK_FG;
        String expectedSuffix = ANSIConstants.DEFAULT_COLOR;
        assertNotNull("Result must not be null even if child returns null", result);
        assertTrue("Result must start with the gray prefix", result.startsWith(expectedPrefix));
        assertTrue("Result must end with the reset suffix", result.endsWith(expectedSuffix));
        // When child returns null the inner part should be the string "null"
        // (String.valueOf(null) yields "null").
        assertTrue("Result should contain the string representation of null", result.contains("null"));
    }

    /** 5. Direct test of the protected {@code getForegroundColorCode(..)} method via reflection. */
    @Test
    public void testGetForegroundColorCodeReturnsBoldBlack() throws Exception {
        // Arrange
        GrayCompositeConverter<Object> gray = new GrayCompositeConverter<>();

        // Use reflection to make the protected method accessible
        java.lang.reflect.Method method = GrayCompositeConverter.class
                .getDeclaredMethod("getForegroundColorCode", Object.class);
        method.setAccessible(true);

        // Act
        String colorCode = (String) method.invoke(gray, new Object());

        // Assert
        String expected = ANSIConstants.BOLD + ANSIConstants.BLACK_FG;
        assertEquals("Foreground colour code must be BOLD + BLACK_FG", expected, colorCode);
    }

    /** 6. Edge case – {@code getForegroundColorCode} should ignore the event argument (including {@code null}). */
    @Test
    public void testGetForegroundColorCodeIgnoresEvent() throws Exception {
        // Arrange
        GrayCompositeConverter<Object> gray = new GrayCompositeConverter<>();
        java.lang.reflect.Method method = GrayCompositeConverter.class
                .getDeclaredMethod("getForegroundColorCode", Object.class);
        method.setAccessible(true);

        // Act & Assert – call with a non‑null event
        String codeWithEvent = (String) method.invoke(gray, new Object());
        // Call with a null event
        String codeWithNull = (String) method.invoke(gray, (Object) null);

        String expected = ANSIConstants.BOLD + ANSIConstants.BLACK_FG;
        assertEquals(expected, codeWithEvent);
        assertEquals(expected, codeWithNull);
    }
}
