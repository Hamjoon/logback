package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusBase;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_equals_12_STest {

    @Test
    public void testEquals() {
        // two identical StatusBase instances
        IllegalArgumentException ex1 = new IllegalArgumentException("boom");
        StatusBase s1 = new StatusBase(Status.ERROR, "same message", ex1);
        s1.setOrigin(this);

        IllegalArgumentException ex2 = new IllegalArgumentException("boom");
        StatusBase s2 = new StatusBase(Status.ERROR, "same message", ex2);
        s2.setOrigin(this);

        // equals should be true (message, level, origin and throwable type are the same)
        assertTrue(s1.equals(s2));
        assertTrue(s2.equals(s1));

        // different level
        StatusBase sDiffLevel = new StatusBase(Status.WARN, "same message", ex1);
        sDiffLevel.setOrigin(this);
        assertFalse(s1.equals(sDiffLevel));

        // different message
        StatusBase sDiffMsg = new StatusBase(Status.ERROR, "different message", ex1);
        sDiffMsg.setOrigin(this);
        assertFalse(s1.equals(sDiffMsg));

        // different origin
        StatusBase sDiffOrigin = new StatusBase(Status.ERROR, "same message", ex1);
        sDiffOrigin.setOrigin(new Object());
        assertFalse(s1.equals(sDiffOrigin));

        // different throwable (different type)
        StatusBase sDiffThrowable = new StatusBase(Status.ERROR, "same message", new RuntimeException("boom"));
        sDiffThrowable.setOrigin(this);
        assertFalse(s1.equals(sDiffThrowable));

        // compare with null
        assertFalse(s1.equals(null));

        // compare with an unrelated type
        assertFalse(s1.equals("not a StatusBase"));
    }
}
