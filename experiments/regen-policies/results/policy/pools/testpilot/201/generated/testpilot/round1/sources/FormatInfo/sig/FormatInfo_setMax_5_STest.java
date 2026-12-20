package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_setMax_5_STest {

    @Test
    public void testSetMax() {
        FormatInfo fi = new FormatInfo();

        // Positive value should be stored unchanged
        fi.setMax(10);
        assertEquals("Max should be set to the provided positive value", 10, fi.getMax());

        // Negative value should be converted to Integer.MAX_VALUE according to the implementation
        fi.setMax(-5);
        assertEquals("Max should be Integer.MAX_VALUE when a negative value is supplied",
                Integer.MAX_VALUE, fi.getMax());
    }
}
