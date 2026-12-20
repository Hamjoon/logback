package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.IntegerTokenConverter;
import org.junit.Test;
import static org.junit.Assert.*;

public class IntegerTokenConverter_convert_2_STest {

    @Test(expected = IllegalArgumentException.class)
    public void testConvertNull() {
        IntegerTokenConverter converter = new IntegerTokenConverter();
        // According to the current implementation, passing null should throw an exception
        converter.convert(null);
    }

    @Test
    public void testConvertNonNullValues() {
        IntegerTokenConverter converter = new IntegerTokenConverter();

        // standard integer conversion
        assertEquals("42", converter.convert(Integer.valueOf(42)));

        // conversion of a Long (still should use toString())
        assertEquals("1234567890123", converter.convert(Long.valueOf(1234567890123L)));

        // conversion of a non‑numeric object (String) should fall back to toString()
        assertEquals("test", converter.convert("test"));
    }
}
