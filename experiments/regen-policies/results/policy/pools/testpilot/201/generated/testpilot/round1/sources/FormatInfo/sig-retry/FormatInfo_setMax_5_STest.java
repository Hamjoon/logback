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

        // Negative value is stored as‑is (the current Logback implementation does not
        // convert it to Integer.MAX_VALUE). Verify that the same negative value is
        // returned by getMax().
        fi.setMax(-5);
        assertEquals("Max should retain the negative value supplied", -5, fi.getMax());

        // Setting the max to Integer.MAX_VALUE should be reflected unchanged
        fi.setMax(Integer.MAX_VALUE);
        assertEquals("Max should be set to Integer.MAX_VALUE", Integer.MAX_VALUE, fi.getMax());
    }
}
