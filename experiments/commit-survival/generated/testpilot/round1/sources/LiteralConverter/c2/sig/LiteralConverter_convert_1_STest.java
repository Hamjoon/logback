package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.LiteralConverter;
import org.junit.Test;
import static org.junit.Assert.*;

public class LiteralConverter_convert_1_STest {

    @Test
    public void testConvert() {
        // Arrange: create a LiteralConverter and set a known literal value
        LiteralConverter<Object> converter = new LiteralConverter<>();
        String expectedLiteral = "Hello, Logback!";
        // The LiteralConverter provides a public setter for the literal string
        converter.setLiteral(expectedLiteral);

        // Act: invoke convert with a non‑null event object
        String resultWithObject = converter.convert(new Object());

        // Act: invoke convert with a null event object (should behave the same)
        String resultWithNull = converter.convert(null);

        // Assert: both calls must return the literal that was set
        assertEquals("convert(Object) should return the configured literal", expectedLiteral, resultWithObject);
        assertEquals("convert(null) should also return the configured literal", expectedLiteral, resultWithNull);
    }
}
