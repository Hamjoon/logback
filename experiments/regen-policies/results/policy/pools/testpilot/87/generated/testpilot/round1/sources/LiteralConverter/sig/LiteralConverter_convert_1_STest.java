package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.LiteralConverter;
import org.junit.Test;
import static org.junit.Assert.*;

public class LiteralConverter_convert_1_STest {

    @Test
    public void testConvert() {
        // Create a converter with no literal set – should return null
        LiteralConverter<Object> converter = new LiteralConverter<>();
        assertNull("convert should return null when no literal is set", converter.convert(new Object()));

        // Set a literal and verify that convert returns it regardless of the input event
        String expectedLiteral = "Hello World";
        converter.setLiteral(expectedLiteral);

        // Non‑null event
        assertEquals("convert should return the configured literal for a non‑null event",
                expectedLiteral, converter.convert(new Object()));

        // Null event – the literal should still be returned
        assertEquals("convert should return the configured literal even when the event is null",
                expectedLiteral, converter.convert(null));
    }
}
