package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.IntegerTokenConverter;
import org.junit.Test;
import static org.junit.Assert.*;

public class IntegerTokenConverter_convert_2_SBTest {

    @Test
    public void testConvert() {
        IntegerTokenConverter converter = new IntegerTokenConverter();

        // 1. Normal conversion of an Integer
        Integer input = 123;
        String result = converter.convert(input);
        assertEquals("123", result);

        // 2. Null argument should raise IllegalArgumentException with the expected message
        try {
            converter.convert(null);
            fail("Expected IllegalArgumentException for null argument");
        } catch (IllegalArgumentException e) {
            assertEquals("Null argument forbidden", e.getMessage());
        }

        // 3. Non‑Integer argument should raise IllegalArgumentException with a message that contains the type name
        try {
            converter.convert("not an integer");
            fail("Expected IllegalArgumentException for non‑Integer argument");
        } catch (IllegalArgumentException e) {
            String expectedStart = "Cannot convert not an integer of type";
            assertTrue("Exception message should start with: " + expectedStart,
                       e.getMessage().startsWith(expectedStart));
            // also ensure the class name appears in the message
            assertTrue(e.getMessage().contains("java.lang.String"));
        }
    }
}
