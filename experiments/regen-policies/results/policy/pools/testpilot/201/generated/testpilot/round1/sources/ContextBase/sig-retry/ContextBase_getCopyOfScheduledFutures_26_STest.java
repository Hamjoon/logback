package ch.qos.logback.core;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

/**
 * Tests for {@link ContextBase#getCopyOfScheduledFutures()}.
 *
 * The original test used {@code ContextBase.schedule(...)} which is not present
 * in the version of Logback bundled with the kata.  To keep the test behaviour
 * identical we schedule a task directly via the executor obtained from the
 * context and then manually register the resulting {@link ScheduledFuture}
 * in the internal list using reflection.  This mirrors what the missing
 * {@code schedule} method would have done.
 */
public class ContextBase_getCopyOfScheduledFutures_26_STest {

    @Test
    @SuppressWarnings("unchecked")
    public void testGetCopyOfScheduledFutures() throws Exception {
        // 1. Create a fresh ContextBase instance.
        ContextBase context = new ContextBase();

        // 2. When no tasks have been scheduled the returned list must be empty.
        List<ScheduledFuture<?>> initialCopy = context.getCopyOfScheduledFutures();
        assertTrue("Expected empty list before any scheduling", initialCopy.isEmpty());

        // 3. Schedule a dummy task using the executor directly.
        Runnable dummyTask = Mockito.mock(Runnable.class);
        ScheduledFuture<?> scheduledFuture = context
                .getScheduledExecutorService()
                .schedule(dummyTask, 0, TimeUnit.MILLISECONDS);
        assertNotNull("schedule() should return a non‑null ScheduledFuture", scheduledFuture);

        // 4. Manually add the future to ContextBase's internal list (what the
        //    missing schedule(...) method would have done).
        Field futuresField = ContextBase.class.getDeclaredField("scheduledFutures");
        futuresField.setAccessible(true);
        List<ScheduledFuture<?>> internalList = (List<ScheduledFuture<?>>) futuresField.get(context);
        internalList.add(scheduledFuture);

        // 5. The copy should now contain exactly that future.
        List<ScheduledFuture<?>> copyAfterSchedule = context.getCopyOfScheduledFutures();
        assertEquals("Expected exactly one scheduled future in the copy", 1, copyAfterSchedule.size());
        assertSame("The future in the copy should be the same instance returned by schedule()",
                scheduledFuture, copyAfterSchedule.get(0));

        // 6. Modifying the returned copy must not affect the internal state.
        copyAfterSchedule.clear();
        List<ScheduledFuture<?>> copyAfterModification = context.getCopyOfScheduledFutures();
        assertEquals("Internal list should remain unchanged after external modification",
                1, copyAfterModification.size());
        assertSame("Future should still be present after external modification",
                scheduledFuture, copyAfterModification.get(0));

        // 7. Ensure that each call returns a new list instance (i.e., a true copy).
        assertNotSame("Each call should return a new list instance",
                copyAfterSchedule, copyAfterModification);

        // Clean up the executor to avoid thread‑leak warnings.
        context.stop();
    }
}
