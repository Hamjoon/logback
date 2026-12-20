package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.IntegerTokenConverter;
import org.junit.Test;
import static org.junit.Assert.*;

public class IntegerTokenConverter_convert_1_STest {

    @Test
    public void testConvert() {
        IntegerTokenConverter converter = new IntegerTokenConverter();
        // Default behavior should simply return the decimal representation of the integer.
        assertEquals("0", converter.convert(0));
        assertEquals("7", converter.convert(7));
        assertEquals("-15", converter.convert(-15));
        assertEquals("123456", converter.convert(123456));
    }
}
