package ch.qos.logback.core.pattern;

import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class LiteralConverter_convert_1_STest {

    @Test
    public void testConvert() throws Exception {
        // Arrange: create a LiteralConverter and set a known literal value via reflection
        LiteralConverter<Object> converter = new LiteralConverter<>();
        String expectedLiteral = "Hello, Logback!";

        // The LiteralConverter does not expose a public setter in this version,
        // so we set the private 'literal' field directly.
        Field literalField = LiteralConverter.class.getDeclaredField("literal");
        literalField.setAccessible(true);
        literalField.set(converter, expectedLiteral);

        // Act: invoke convert with a non‑null event object
        String resultWithObject = converter.convert(new Object());

        // Act: invoke convert with a null event object (should behave the same)
        String resultWithNull = converter.convert(null);

        // Assert: both calls must return the literal that was set
        assertEquals("convert(Object) should return the configured literal",
                expectedLiteral, resultWithObject);
        assertEquals("convert(null) should also return the configured literal",
                expectedLiteral, resultWithNull);
    }
}
