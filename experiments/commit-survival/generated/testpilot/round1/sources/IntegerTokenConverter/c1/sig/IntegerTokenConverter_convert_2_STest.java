package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.IntegerTokenConverter;
import org.junit.Test;
import static org.junit.Assert.*;

public class IntegerTokenConverter_convert_2_STest {

    @Test
    public void testConvert() {
        IntegerTokenConverter converter = new IntegerTokenConverter();

        // Normal integer conversion
        assertEquals("123", converter.convert(123));

        // Null handling – should return an empty string rather than null or throwing an exception
        assertEquals("", converter.convert(null));
    }
}
