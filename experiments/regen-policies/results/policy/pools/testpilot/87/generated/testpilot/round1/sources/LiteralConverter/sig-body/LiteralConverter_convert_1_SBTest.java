package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.LiteralConverter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class LiteralConverter_convert_1_SBTest {

    @Test
    public void testConvert() {
        // Create a LiteralConverter instance
        LiteralConverter<Object> converter = new LiteralConverter<>();

        // The literal that should be returned by convert(...)
        String expectedLiteral = "HelloWorld";

        // Set the private 'literal' field via reflection (LiteralConverter does not expose a public setter)
        try {
            Field literalField = LiteralConverter.class.getDeclaredField("literal");
            literalField.setAccessible(true);
            literalField.set(converter, expectedLiteral);
        } catch (Exception e) {
            fail("Unable to set literal field via reflection: " + e);
        }

        // Verify that convert returns the literal regardless of the input object
        assertEquals("convert should return the configured literal for a non‑null argument",
                expectedLiteral, converter.convert(new Object()));

        // Verify that convert also returns the literal when the input is null
        assertEquals("convert should return the configured literal for a null argument",
                expectedLiteral, converter.convert(null));
    }
}
