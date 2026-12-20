package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.IntegerTokenConverter;
import org.junit.Test;
import static org.junit.Assert.*;

public class IntegerTokenConverter_convert_2_STest {

    @Test
    public void testConvertValidValues() {
        IntegerTokenConverter converter = new IntegerTokenConverter();

        // Normal Integer
        assertEquals("5", converter.convert(5));

        // Null should yield an empty string, not the literal "null"
        assertEquals("", converter.convert(null));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConvertLongThrows() {
        IntegerTokenConverter converter = new IntegerTokenConverter();
        // Long values are not supported and must cause an exception
        converter.convert(10L);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConvertNonNumericObjectThrows() {
        IntegerTokenConverter converter = new IntegerTokenConverter();

        // Any non‑Integer, non‑null object should trigger an exception
        Object custom = new Object() {
            @Override
            public String toString() {
                return "customObject";
            }
        };
        converter.convert(custom);
    }
}
