package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimestampModel_equals_12_SBTest {

    @Test
    public void testEquals() {
        // Create two identical TimestampModel instances
        TimestampModel m1 = new TimestampModel();
        m1.setDatePattern("yyyy-MM-dd");
        m1.setScopeStr("myScope");
        m1.setTimeReference("relative");

        TimestampModel m2 = new TimestampModel();
        m2.setDatePattern("yyyy-MM-dd");
        m2.setScopeStr("myScope");
        m2.setTimeReference("relative");

        // Create a different instance (different datePattern)
        TimestampModel mDiffDate = new TimestampModel();
        mDiffDate.setDatePattern("dd/MM/yyyy");
        mDiffDate.setScopeStr("myScope");
        mDiffDate.setTimeReference("relative");

        // Reflexive: object must equal itself
        assertTrue(m1.equals(m1));

        // Symmetric equality for identical objects
        assertTrue(m1.equals(m2));
        assertTrue(m2.equals(m1));

        // Inequality when a field differs
        assertFalse(m1.equals(mDiffDate));

        // Must return false when compared with null
        assertFalse(m1.equals(null));

        // Must return false when compared with an object of a different type
        assertFalse(m1.equals("some string"));
    }
}
