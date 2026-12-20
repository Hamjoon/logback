package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.IntegerTokenConverter;
import org.junit.Test;
import static org.junit.Assert.*;

public class IntegerTokenConverter_convert_1_STest {

    @Test
    public void testConvert() {
        IntegerTokenConverter converter = new IntegerTokenConverter();

        // basic values
        assertEquals("0", converter.convert(0));
        assertEquals("1", converter.convert(1));
        assertEquals("-1", converter.convert(-1));

        // larger positive value
        assertEquals("123456", converter.convert(123456));

        // negative value
        assertEquals("-98765", converter.convert(-98765));

        // edge values
        assertEquals(String.valueOf(Integer.MAX_VALUE), converter.convert(Integer.MAX_VALUE));
        assertEquals(String.valueOf(Integer.MIN_VALUE), converter.convert(Integer.MIN_VALUE));
    }
}
