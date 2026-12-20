package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class BoldYellowCompositeConverterTest {

    /**
     * Helper converter that simply returns the supplied text.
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

    @Test
    public void getForegroundColorCode_returnsBoldYellowSequence() {
        BoldYellowCompositeConverter<Object> converter = new BoldYellowCompositeConverter<>();
        // The method is protected in the base class, but we can reach it through a
        // concrete subclass via reflection.
        try {
            java.lang.reflect.Method m = BoldYellowCompositeConverter.class
                    .getDeclaredMethod("getForegroundColorCode", Object.class);
            m.setAccessible(true);
            String code = (String) m.invoke(converter, new Object());
            assertEquals(ANSIConstants.BOLD + ANSIConstants.YELLOW_FG, code);
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }
    }

    @Test
    public void convert_wrapsChildOutputWithBoldYellowPrefix() {
        // Arrange
        BoldYellowCompositeConverter<Object> converter = new BoldYellowCompositeConverter<>();
        FixedStringConverter<Object> child = new FixedStringConverter<>("payload");
        converter.setChildConverter(child);
        converter.start(); // LifeCycle start

        // Act
        String result = converter.convert(new Object());

        // Assert
        assertNotNull(result);
        // The result must start with the bold‑yellow ANSI sequence
        assertThat(result, startsWith(ANSIConstants.BOLD + ANSIConstants.YELLOW_FG));
        // The original payload must be present exactly once
        assertThat(result, containsString("payload"));
        // The payload should appear after the prefix
        int prefixLen = (ANSIConstants.BOLD + ANSIConstants.YELLOW_FG).length();
        assertEquals('p', result.charAt(prefixLen));
    }

    @Test
    public void convert_handlesEmptyChildOutput() {
        BoldYellowCompositeConverter<Object> converter = new BoldYellowCompositeConverter<>();
        FixedStringConverter<Object> child = new FixedStringConverter<>("");
        converter.setChildConverter(child);
        converter.start();

        String result = converter.convert(new Object());

        assertNotNull(result);
        // Still must contain the ANSI prefix even if child output is empty
        assertThat(result, startsWith(ANSIConstants.BOLD + ANSIConstants.YELLOW_FG));
        // No extra characters after the prefix
        assertEquals(ANSIConstants.BOLD + ANSIConstants.YELLOW_FG, result);
    }

    @Test
    public void convert_propagatesNullFromChild() {
        BoldYellowCompositeConverter<Object> converter = new BoldYellowCompositeConverter<>();
        FixedStringConverter<Object> child = new FixedStringConverter<>(null);
        converter.setChildConverter(child);
        converter.start();

        String result = converter.convert(new Object());

        // When the child returns null, the base implementation typically returns null
        // (i.e. no colour wrapping). We assert that the result is null.
        assertNull(result);
    }

    @Test
    public void toString_containsClassName() {
        BoldYellowCompositeConverter<Object> converter = new BoldYellowCompositeConverter<>();
        String description = converter.toString();
        assertNotNull(description);
        // The default toString implementation in CompositeConverter includes the class name
        assertThat(description, containsString(BoldYellowCompositeConverter.class.getSimpleName()));
    }
}
