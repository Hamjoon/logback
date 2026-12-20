package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_getBirthTime_17_STest {

    @Test
    public void testGetBirthTime() {
        // Arrange: create a new ContextBase instance
        ContextBase context = new ContextBase();

        // Act: retrieve the birth time
        long birthTime = context.getBirthTime();

        // Assert: birth time should be a positive value
        assertTrue("Birth time should be greater than 0", birthTime > 0L);

        // Assert: birth time should be close to the current system time (within 2 seconds)
        long now = System.currentTimeMillis();
        long delta = Math.abs(now - birthTime);
        assertTrue("Birth time should be within 2000 ms of current time, but delta was " + delta,
                delta < 2000L);
    }
}
