package ch.qos.logback.core;

import ch.qos.logback.core.BasicStatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link BasicStatusManager#getCount()}.
 */
public class BasicStatusManager_getCount_5_STest {

    @Test
    public void testGetCount() {
        // Create a fresh manager – the count should start at zero.
        BasicStatusManager manager = new BasicStatusManager();
        assertEquals("Initial count must be 0", 0, manager.getCount());

        // Add a first status and verify the count increments.
        Status status1 = Mockito.mock(Status.class);
        manager.add(status1);
        assertEquals("Count after one add", 1, manager.getCount());

        // Add a second distinct status.
        Status status2 = Mockito.mock(Status.class);
        manager.add(status2);
        assertEquals("Count after two adds", 2, manager.getCount());

        // Add the same status instance again – each call counts.
        manager.add(status2);
        assertEquals("Count after three adds (including duplicate)", 3, manager.getCount());

        // Add several more statuses in a loop to ensure counting scales.
        for (int i = 0; i < 5; i++) {
            manager.add(Mockito.mock(Status.class));
        }
        assertEquals("Count after total of 8 adds", 8, manager.getCount());
    }
}
