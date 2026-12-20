package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class StatusBase_equals_12_SBTest {

    @Test
    public void testEquals() throws Exception {
        // same instance – should be true
        StatusBase s1 = new StatusBase(2, "test") {};
        assertTrue(s1.equals(s1));

        // different class – should be false
        assertFalse(s1.equals(new Object()));

        // null – should be false
        assertFalse(s1.equals(null));

        // another instance with same level & message but different timestamp – should be false
        StatusBase s2 = new StatusBase(2, "test") {};
        assertFalse(s1.equals(s2));

        // make timestamps equal via reflection – now should be true
        Field tsField = StatusBase.class.getDeclaredField("timestamp");
        tsField.setAccessible(true);
        long ts = tsField.getLong(s1);
        tsField.setLong(s2, ts);
        assertTrue(s1.equals(s2));

        // different level – should be false
        StatusBase s3 = new StatusBase(3, "test") {};
        tsField.setLong(s3, ts);
        assertFalse(s1.equals(s3));

        // different message – should be false
        StatusBase s4 = new StatusBase(2, "different") {};
        tsField.setLong(s4, ts);
        assertFalse(s1.equals(s4));
    }
}
