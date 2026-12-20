package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;

public class LiteralConverter_convert_1_STest {

    @Test
    public void testConvert() {
        // Arrange: the literal that the converter should return.
        String expectedLiteral = "sample literal text";

        // The current LiteralConverter implementation does not expose a public
        // setLiteral(..) method; the literal must be supplied via the constructor.
        // Use a raw type to avoid generic‑type inference problems.
        LiteralConverter converter = new LiteralConverter(expectedLiteral);

        // Act: invoke convert (the argument is ignored by LiteralConverter).
        String actual = converter.convert(new Object());

        // Assert: the returned string must be exactly the literal that was set.
        assertEquals("convert should return the configured literal", expectedLiteral, actual);
    }
}
