package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.CompositeConverter;
import org.junit.Test;
import static org.junit.Assert.*;

public class ForegroundCompositeConverterBase_transform_1_STest {

    @Test
    public void testTransform() {
        // Create a concrete instance of the abstract base class.
        ForegroundCompositeConverterBase<Object> converter = new ForegroundCompositeConverterBase<Object>() {
            @Override
            protected String getForegroundColorCode(Object event) {
                // Use a known colour code (red = 31) for deterministic verification.
                return "31";
            }
        };

        // Normal (non‑null) input should be wrapped with the ANSI escape sequence and reset code.
        String input = "hello world";
        String expected = ANSIConstants.ESC_START + "31" + ANSIConstants.ESC_END
                + input + ANSIConstants.RESET;
        String actual = converter.transform(new Object(), input);
        assertEquals("The transformed string should be wrapped with the correct ANSI codes",
                expected, actual);

        // Null input must be returned unchanged (i.e., null).
        assertNull("Transform should return null when the input string is null",
                converter.transform(new Object(), null));
    }
}
