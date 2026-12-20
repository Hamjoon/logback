package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimestampModel_hashCode_11_STest {

    @Test
    public void testHashCode() {
        // create two instances with identical state
        TimestampModel tm1 = new TimestampModel();
        tm1.setPattern("yyyy-MM-dd");
        tm1.setTimeZone("UTC");

        TimestampModel tm2 = new TimestampModel();
        tm2.setPattern("yyyy-MM-dd");
        tm2.setTimeZone("UTC");

        // hashCode must be consistent across multiple invocations
        int hc1First = tm1.hashCode();
        int hc1Second = tm1.hashCode();
        assertEquals("hashCode should be consistent", hc1First, hc1Second);

        // equal objects must have the same hashCode
        assertEquals("Objects with same state must have equal hashCodes",
                tm1.hashCode(), tm2.hashCode());

        // create a third instance with a different pattern
        TimestampModel tm3 = new TimestampModel();
        tm3.setPattern("yyyy/MM/dd");
        tm3.setTimeZone("UTC");

        // different state should (very likely) produce a different hashCode
        assertNotEquals("Different state should yield different hashCodes",
                tm1.hashCode(), tm3.hashCode());

        // change only the time zone and verify hashCode changes
        TimestampModel tm4 = new TimestampModel();
        tm4.setPattern("yyyy-MM-dd");
        tm4.setTimeZone("PST");

        assertNotEquals("Changing time zone should affect hashCode",
                tm1.hashCode(), tm4.hashCode());
    }
}
