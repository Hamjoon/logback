package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_getBirthTime_17_SBTest {

    @Test
    public void testGetBirthTime() {
        // Capture the time just before the ContextBase instance is created
        long before = System.currentTimeMillis();

        // Create the ContextBase instance whose birth time we want to verify
        ContextBase context = new ContextBase();

        // Retrieve the birth time from the instance
        long birthTime = context.getBirthTime();

        // Capture the time immediately after creation
        long after = System.currentTimeMillis();

        // The birth time should be between the two captured timestamps
        assertTrue("Birth time should be between the timestamps taken before and after construction",
                birthTime >= before && birthTime <= after);
    }
}
