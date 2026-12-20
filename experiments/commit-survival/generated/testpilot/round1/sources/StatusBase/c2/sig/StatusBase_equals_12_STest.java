package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_equals_12_STest {

    @Test
    public void testEquals() {
        // create first StatusBase instance
        StatusBase s1 = new StatusBase();
        s1.setLevel(Status.ERROR);
        s1.setMessage("same message");
        s1.setThrowable(new RuntimeException("same cause"));
        s1.setOrigin(42);
        s1.setTimeStamp(1_000L); // timestamp is not part of equality

        // create second instance with identical logical state
        StatusBase s2 = new StatusBase();
        s2.setLevel(Status.ERROR);
        s2.setMessage("same message");
        s2.setThrowable(new RuntimeException("same cause"));
        s2.setOrigin(42);
        s2.setTimeStamp(2_000L); // different timestamp should not affect equality

        // equality should hold
        assertTrue("Objects with identical state must be equal", s1.equals(s2));
        assertTrue("Equality must be symmetric", s2.equals(s1));

        // change a field that participates in equality (level)
        s2.setLevel(Status.WARN);
        assertFalse("Objects with different level must not be equal", s1.equals(s2));

        // restore level and change a non‑participating field (timestamp)
        s2.setLevel(Status.ERROR);
        s2.setTimeStamp(3_000L);
        assertTrue("Timestamp is not considered in equals()", s1.equals(s2));

        // null comparison
        assertFalse("Object must not be equal to null", s1.equals(null));

        // different class comparison
        assertFalse("Object must not be equal to an instance of another class", s1.equals("some string"));
    }
}
