package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.LiteralConverter;
import org.junit.Test;
import static org.junit.Assert.*;

public class LiteralConverter_convert_1_STest {

    @Test
    public void testConvert() {
        // Arrange: create a LiteralConverter and set a literal value.
        LiteralConverter<Object> converter = new LiteralConverter<>();
        String expectedLiteral = "sample literal text";
        converter.setLiteral(expectedLiteral);

        // Act: invoke convert with a non‑null argument (the argument is ignored).
        String actual = converter.convert(new Object());

        // Assert: the returned string must be exactly the literal that was set.
        assertEquals("convert should return the configured literal", expectedLiteral, actual);
    }
}
