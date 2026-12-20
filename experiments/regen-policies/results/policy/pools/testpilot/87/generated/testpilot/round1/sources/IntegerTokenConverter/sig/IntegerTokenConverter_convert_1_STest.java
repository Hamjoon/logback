package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.IntegerTokenConverter;
import org.junit.Test;
import static org.junit.Assert.*;

public class IntegerTokenConverter_convert_1_STest {

    @Test
    public void testConvert() {
        IntegerTokenConverter converter = new IntegerTokenConverter();

        // basic positive number
        assertEquals("123", converter.convert(123));

        // zero
        assertEquals("0", converter.convert(0));

        // negative number
        assertEquals("-42", converter.convert(-42));
    }
}
