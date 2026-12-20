package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_getBirthTime_16_STest {

    @Test
    public void testGetBirthTime() {
        // Capture the time just before creating the ContextBase instance
        long before = System.currentTimeMillis();

        // Create the ContextBase instance whose birth time we want to verify
        ContextBase context = new ContextBase();

        // Capture the time immediately after construction
        long after = System.currentTimeMillis();

        // Retrieve the birth time from the instance
        long birthTime = context.getBirthTime();

        // The birth time should be between the two captured timestamps
        assertTrue("Birth time should be >= the time before construction", birthTime >= before);
        assertTrue("Birth time should be <= the time after construction", birthTime <= after);

        // Subsequent calls must return the same value (birth time is immutable)
        assertEquals("Subsequent calls to getBirthTime() must return the same value",
                     birthTime, context.getBirthTime());
    }
}
