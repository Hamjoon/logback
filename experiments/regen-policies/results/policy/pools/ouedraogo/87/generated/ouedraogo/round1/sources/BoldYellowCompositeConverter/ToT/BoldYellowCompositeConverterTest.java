package ch.qos.logback.core.pattern.color;
import ch.qos.logback.core.pattern.CompositeConverter;


import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class BoldYellowCompositeConverterTest {

    /**
     * The {@link BoldYellowCompositeConverter} should always return the same
     * ANSI escape sequence regardless of the event object supplied to
     * {@code getForegroundColorCode}. This test verifies that the method
     * returns the concatenation of {@code ANSIConstants.BOLD} and
     * {@code ANSIConstants.YELLOW_FG} for both a {@code null} event and a
     * non‑null event.
     */
    @Test
    public void testGetForegroundColorCodeReturnsBoldYellow() {
        // Arrange
        BoldYellowCompositeConverter<Object> converter = new BoldYellowCompositeConverter<>();

        // Act
        String codeWithNullEvent = converter.getForegroundColorCode(null);
        String codeWithNonNullEvent = converter.getForegroundColorCode(new Object());

        // Assert
        String expected = ANSIConstants.BOLD + ANSIConstants.YELLOW_FG;
        assertThat("Foreground color code with null event should be bold yellow",
                codeWithNullEvent, is(equalTo(expected)));
        assertThat("Foreground color code with non‑null event should be bold yellow",
                codeWithNonNullEvent, is(equalTo(expected)));
    }

    /**
     * Verify that the concrete class really extends the expected hierarchy.
     * This is a sanity check that the class under test is a subclass of
     * {@link ForegroundCompositeConverterBase} and, transitively, of
     * {@link CompositeConverter}.
     */
    @Test
    public void testClassHierarchy() {
        BoldYellowCompositeConverter<String> converter = new BoldYellowCompositeConverter<>();

        assertTrue("Should be instance of ForegroundCompositeConverterBase",
                converter instanceof ForegroundCompositeConverterBase);
        assertTrue("Should be instance of CompositeConverter",
                converter instanceof CompositeConverter);
    }

    /**
     * Ensure that calling {@code transform} (inherited from
     * {@link ForegroundCompositeConverterBase}) does not throw a
     * {@link NullPointerException} when the child converter is {@code null}.
     * The default implementation in the abstract base class should simply
     * return the input unchanged when there is no child.
     */
    @Test
    public void testTransformWithoutChildConverter() {
        // Arrange
        BoldYellowCompositeConverter<String> converter = new BoldYellowCompositeConverter<>();
        String input = "sample text";

        // Act
        // The protected method is accessible via reflection for testing purposes.
        String result = invokeTransform(converter, "event", input);

        // Assert
        // Without a child converter the base class should return the input unchanged.
        assertEquals("When no child converter is set, transform should return the original input",
                input, result);
    }

    /**
     * Helper method to invoke the protected {@code transform} method via reflection.
     */
    private static String invokeTransform(ForegroundCompositeConverterBase<String> converter,
                                          String event,
                                          String input) {
        try {
            java.lang.reflect.Method m = ForegroundCompositeConverterBase.class
                    .getDeclaredMethod("transform", Object.class, String.class);
            m.setAccessible(true);
            return (String) m.invoke(converter, event, input);
        } catch (Exception e) {
            throw new RuntimeException("Failed to invoke transform via reflection", e);
        }
    }
}
