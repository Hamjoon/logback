package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.IntegerTokenConverter;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class IntegerTokenConverter_convert_2_SBTest {

    @Test
    public void testConvert() {
        IntegerTokenConverter converter = new IntegerTokenConverter();

        // null argument should throw IllegalArgumentException with specific message
        try {
            converter.convert(null);
            fail("Expected IllegalArgumentException for null argument");
        } catch (IllegalArgumentException e) {
            assertEquals("Null argument forbidden", e.getMessage());
        }

        // valid Integer argument should be converted to its string representation
        Integer intValue = 42;
        String converted = converter.convert(intValue);
        assertEquals("42", converted);

        // non‑Integer argument should throw IllegalArgumentException containing the class name
        try {
            converter.convert("not an integer");
            fail("Expected IllegalArgumentException for non‑Integer argument");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("Cannot convert"));
            assertThat(e.getMessage(), Matchers.containsString("java.lang.String"));
        }
    }
}
