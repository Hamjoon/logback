package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;

public class LiteralConverter_convert_1_STest {

    @Test
    public void testConvert() {
        // Arrange: create a LiteralConverter with the literal value supplied via constructor
        LiteralConverter<Object> converter = new LiteralConverter<>("expected literal");

        // Act & Assert: the convert method should return the literal irrespective of the input.
        assertEquals("expected literal", converter.convert(null));
        assertEquals("expected literal", converter.convert(new Object()));
        assertEquals("expected literal", converter.convert("any input"));
    }
}
