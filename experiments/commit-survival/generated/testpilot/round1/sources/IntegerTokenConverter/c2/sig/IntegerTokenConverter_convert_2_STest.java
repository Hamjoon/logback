package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.IntegerTokenConverter;
import org.junit.Test;
import static org.junit.Assert.*;

public class IntegerTokenConverter_convert_2_STest {

    @Test
    public void testConvert() {
        IntegerTokenConverter converter = new IntegerTokenConverter();

        // Normal Integer
        assertEquals("5", converter.convert(5));

        // Long should be converted via toString()
        assertEquals("10", converter.convert(10L));

        // Null should yield an empty string, not a "null" literal
        assertEquals("", converter.convert(null));

        // Non‑numeric object should be converted using its toString()
        Object custom = new Object() {
            @Override
            public String toString() {
                return "customObject";
            }
        };
        assertEquals("customObject", converter.convert(custom));
    }
}
