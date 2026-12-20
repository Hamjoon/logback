package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_hashCode_11_STest {

    @Test
    public void testHashCode() {
        // Create two FormatInfo instances with identical state
        FormatInfo fi1 = new FormatInfo();
        fi1.setMin(5);
        fi1.setMax(10);
        fi1.setLeftPad(true);

        FormatInfo fi2 = new FormatInfo();
        fi2.setMin(5);
        fi2.setMax(10);
        fi2.setLeftPad(true);

        // Their hash codes must be equal
        assertEquals("Hash codes should be equal for equal objects", fi1.hashCode(), fi2.hashCode());

        // Create a third instance that differs in at least one field
        FormatInfo fi3 = new FormatInfo();
        fi3.setMin(6);          // different min value
        fi3.setMax(10);
        fi3.setLeftPad(true);

        // The hash code should differ from the first two (high probability)
        assertNotEquals("Hash codes should differ when state differs", fi1.hashCode(), fi3.hashCode());
    }
}
