package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.LiteralConverter;
import org.junit.Test;
import static org.junit.Assert.*;

public class LiteralConverter_convert_1_STest {

    @Test
    public void testConvert() {
        // Arrange: create a LiteralConverter and set a literal value
        LiteralConverter<Object> converter = new LiteralConverter<>();
        // The LiteralConverter class provides a public setter for the literal string.
        // If the setter name changes in future versions, reflection could be used,
        // but for the current Logback API the method is `setLiteral`.
        converter.setLiteral("expected literal");

        // Act & Assert: the convert method should return the literal irrespective of the input.
        assertEquals("expected literal", converter.convert(null));
        assertEquals("expected literal", converter.convert(new Object()));
        assertEquals("expected literal", converter.convert("any input"));
    }
}
