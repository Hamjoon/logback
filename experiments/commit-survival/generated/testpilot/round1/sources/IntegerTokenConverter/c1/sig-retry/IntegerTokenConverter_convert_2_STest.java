package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.IntegerTokenConverter;
import org.junit.Test;
import static org.junit.Assert.*;

public class IntegerTokenConverter_convert_2_STest {

    @Test
    public void testConvertNormal() {
        IntegerTokenConverter converter = new IntegerTokenConverter();

        // Normal integer conversion
        assertEquals("123", converter.convert(123));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConvertNullThrows() {
        IntegerTokenConverter converter = new IntegerTokenConverter();

        // Null handling – should throw IllegalArgumentException
        converter.convert(null);
    }
}
