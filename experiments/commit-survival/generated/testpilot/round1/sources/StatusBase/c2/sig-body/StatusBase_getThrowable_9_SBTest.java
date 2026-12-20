package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_getThrowable_9_SBTest {

    @Test
    public void testGetThrowable() {
        // Create a fresh StatusBase instance
        StatusBase status = new StatusBase();

        // Initially, no throwable should be associated
        assertNull("Throwable should be null before being set", status.getThrowable());

        // Create a sample throwable and set it
        Throwable sample = new IllegalArgumentException("sample exception");
        status.setThrowable(sample);

        // Verify that getThrowable returns the exact instance that was set
        assertSame("getThrowable should return the throwable that was set", sample, status.getThrowable());

        // Reset the throwable to null and verify again
        status.setThrowable(null);
        assertNull("Throwable should be null after being cleared", status.getThrowable());
    }
}
