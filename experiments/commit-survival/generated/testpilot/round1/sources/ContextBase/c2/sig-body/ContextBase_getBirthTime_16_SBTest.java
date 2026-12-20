package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_getBirthTime_16_SBTest {

    @Test
    public void testGetBirthTime() {
        // Capture the time just before the ContextBase instance is created
        long before = System.currentTimeMillis();

        // Create the ContextBase instance
        ContextBase context = new ContextBase();

        // Retrieve the birth time from the instance
        long birthTime = context.getBirthTime();

        // Capture the time immediately after creation
        long after = System.currentTimeMillis();

        // The birth time should be set during construction and therefore lie between
        // the timestamps taken before and after the construction.
        assertTrue("Birth time should be between the timestamps taken before and after construction",
                birthTime >= before && birthTime <= after);

        // Subsequent calls must return the same value
        assertEquals("Subsequent calls to getBirthTime() should return the same value",
                birthTime, context.getBirthTime());
    }
}
