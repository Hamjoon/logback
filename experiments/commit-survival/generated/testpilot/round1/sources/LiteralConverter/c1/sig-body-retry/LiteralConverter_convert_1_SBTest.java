package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;

public class LiteralConverter_convert_1_SBTest {

    @Test
    public void testConvert() {
        // Arrange: create a LiteralConverter with a known literal value.
        // LiteralConverter provides a constructor that accepts the literal string.
        String expectedLiteral = "TestLiteralValue";
        LiteralConverter<Object> converter = new LiteralConverter<>(expectedLiteral);

        // Act & Assert: the convert method should always return the literal,
        // regardless of the input (including null).
        assertEquals("convert(null) should return the literal",
                expectedLiteral, converter.convert(null));

        assertEquals("convert(non‑null) should return the literal",
                expectedLiteral, converter.convert(new Object()));
    }
}
