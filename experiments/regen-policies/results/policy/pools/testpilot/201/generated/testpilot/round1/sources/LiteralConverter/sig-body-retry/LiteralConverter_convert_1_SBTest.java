package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;

public class LiteralConverter_convert_1_SBTest {

    @Test
    public void testConvert() {
        // Arrange: create a converter with a known literal value.
        // The LiteralConverter in this version expects the literal to be supplied
        // via its constructor (no default constructor and no setLiteral method).
        String expectedLiteral = "sample literal text";
        LiteralConverter<Object> converter = new LiteralConverter<>(expectedLiteral);

        // Act: invoke the convert method (the argument is irrelevant for a literal).
        String actual = converter.convert(null);

        // Assert: the returned string must be exactly the literal we set.
        assertEquals(expectedLiteral, actual);
    }
}
