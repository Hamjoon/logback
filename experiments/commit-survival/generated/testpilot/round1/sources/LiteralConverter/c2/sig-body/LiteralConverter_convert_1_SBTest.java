package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.LiteralConverter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class LiteralConverter_convert_1_SBTest {

    @Test
    public void testConvert() throws Exception {
        // Create a LiteralConverter instance (generic type is irrelevant for this test)
        LiteralConverter<Object> converter = new LiteralConverter<>();

        // The 'literal' field is private; set it via reflection to a known value
        Field literalField = LiteralConverter.class.getDeclaredField("literal");
        literalField.setAccessible(true);
        String expected = "sample literal";
        literalField.set(converter, expected);

        // Call convert (the argument is ignored by the implementation)
        String actual = converter.convert(null);

        // Verify that the returned string matches the literal we injected
        assertEquals(expected, actual);
    }
}
