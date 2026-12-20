package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;

public class IntegerTokenConverter_convert_2_STest {

    @Test
    public void testConvertNormalInteger() {
        IntegerTokenConverter converter = new IntegerTokenConverter();
        // normal integer conversion
        assertEquals("42", converter.convert(42));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConvertNullArgument() {
        IntegerTokenConverter converter = new IntegerTokenConverter();
        // null argument should trigger IllegalArgumentException
        converter.convert(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConvertNonIntegerArgument() {
        IntegerTokenConverter converter = new IntegerTokenConverter();
        // non‑Integer argument should also trigger IllegalArgumentException
        converter.convert("not an integer");
    }
}
