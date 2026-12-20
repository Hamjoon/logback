package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimestampModel_equals_12_STest {

    @Test
    public void testEquals() {
        // two freshly created instances should be equal (all fields are null)
        TimestampModel tm1 = new TimestampModel();
        TimestampModel tm2 = new TimestampModel();

        // reflexive
        assertTrue("Object must be equal to itself", tm1.equals(tm1));

        // symmetric & basic equality
        assertTrue("Two default instances should be equal", tm1.equals(tm2));
        assertTrue("Symmetry: second instance should be equal to first", tm2.equals(tm1));

        // comparison with null and different type
        assertFalse("Never equal to null", tm1.equals(null));
        assertFalse("Never equal to an unrelated type", tm1.equals("some string"));

        // change a property on one instance – they must no longer be equal
        tm1.setPattern("yyyy-MM-dd");
        assertFalse("Instances differ after setting pattern on only one", tm1.equals(tm2));

        // make the second instance match the first – equality should be restored
        tm2.setPattern("yyyy-MM-dd");
        assertTrue("Instances should be equal after matching pattern", tm1.equals(tm2));

        // change another property – inequality again
        tm1.setTimeZone("UTC");
        assertFalse("Instances differ after setting timeZone on only one", tm1.equals(tm2));

        // match the second instance again
        tm2.setTimeZone("UTC");
        assertTrue("Instances should be equal after matching timeZone", tm1.equals(tm2));

        // finally, change locale – inequality
        tm1.setLocale("en_US");
        assertFalse("Instances differ after setting locale on only one", tm1.equals(tm2));

        // and match it
        tm2.setLocale("en_US");
        assertTrue("Instances should be equal after matching locale", tm1.equals(tm2));
    }
}
