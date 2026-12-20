package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.List;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

/**
 * Tests for {@link ContextBase#getCopyOfScheduledFutures()}.
 */
public class ContextBase_getCopyOfScheduledFutures_26_STest {

    @Test
    public void testGetCopyOfScheduledFutures() throws Exception {
        // Create a fresh ContextBase instance.
        ContextBase context = new ContextBase();

        // 1. When no tasks have been scheduled the returned list must be empty.
        List<ScheduledFuture<?>> initialCopy = context.getCopyOfScheduledFutures();
        assertTrue("Expected empty list before any scheduling", initialCopy.isEmpty());

        // 2. Schedule a dummy task.
        Runnable dummyTask = Mockito.mock(Runnable.class);
        ScheduledFuture<?> scheduledFuture = context.schedule(dummyTask, 0, TimeUnit.MILLISECONDS);
        assertNotNull("schedule() should return a non‑null ScheduledFuture", scheduledFuture);

        // 3. The copy should now contain exactly that future.
        List<ScheduledFuture<?>> copyAfterSchedule = context.getCopyOfScheduledFutures();
        assertEquals("Expected exactly one scheduled future in the copy", 1, copyAfterSchedule.size());
        assertSame("The future in the copy should be the same instance returned by schedule()", 
                   scheduledFuture, copyAfterSchedule.get(0));

        // 4. Modifying the returned copy must not affect the internal state.
        copyAfterSchedule.clear();
        List<ScheduledFuture<?>> copyAfterModification = context.getCopyOfScheduledFutures();
        assertEquals("Internal list should remain unchanged after external modification", 
                     1, copyAfterModification.size());
        assertSame("Future should still be present after external modification", 
                   scheduledFuture, copyAfterModification.get(0));

        // 5. Ensure that each call returns a new list instance (i.e., a true copy).
        assertNotSame("Each call should return a new list instance", 
                      copyAfterSchedule, copyAfterModification);

        // Clean up the executor to avoid thread‑leak warnings.
        context.stop();
    }
}
