package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.IntegerTokenConverter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class IntegerTokenConverter_convert_2_SBTest {

    @Test
    public void testConvert() {
        IntegerTokenConverter converter = new IntegerTokenConverter();

        // valid Integer input
        assertEquals("42", converter.convert(Integer.valueOf(42)));

        // null argument should throw IllegalArgumentException with exact message
        try {
            converter.convert(null);
            fail("Expected IllegalArgumentException for null argument");
        } catch (IllegalArgumentException e) {
            assertEquals("Null argument forbidden", e.getMessage());
        }

        // non‑Integer argument should throw IllegalArgumentException with a message containing the class name
        try {
            converter.convert("not an integer");
            fail("Expected IllegalArgumentException for non‑Integer argument");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("Cannot convert"));
            assertThat(e.getMessage(), Matchers.containsString("java.lang.String"));
        }
    }
}
