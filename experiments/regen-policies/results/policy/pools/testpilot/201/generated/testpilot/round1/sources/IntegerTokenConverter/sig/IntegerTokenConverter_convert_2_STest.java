package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.IntegerTokenConverter;
import org.junit.Test;
import static org.junit.Assert.*;

public class IntegerTokenConverter_convert_2_STest {

    @Test
    public void testConvert() {
        IntegerTokenConverter converter = new IntegerTokenConverter();

        // normal integer conversion
        assertEquals("42", converter.convert(42));

        // null should be converted to an empty string
        assertEquals("", converter.convert(null));

        // non‑Integer argument should result in a ClassCastException
        try {
            converter.convert("not an integer");
            fail("Expected ClassCastException when converting a non‑Integer object");
        } catch (ClassCastException expected) {
            // expected path
        }
    }
}
