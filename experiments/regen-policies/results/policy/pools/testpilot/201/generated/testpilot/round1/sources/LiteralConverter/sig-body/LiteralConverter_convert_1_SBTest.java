package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.LiteralConverter;
import org.junit.Test;
import static org.junit.Assert.*;

public class LiteralConverter_convert_1_SBTest {

    @Test
    public void testConvert() {
        // Arrange: create a converter and set a known literal value
        LiteralConverter<Object> converter = new LiteralConverter<>();
        String expectedLiteral = "sample literal text";
        converter.setLiteral(expectedLiteral);

        // Act: invoke the convert method (the argument is irrelevant for a literal)
        String actual = converter.convert(null);

        // Assert: the returned string must be exactly the literal we set
        assertEquals(expectedLiteral, actual);
    }
}
