package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;
import java.util.concurrent.ScheduledFuture;

/**
 * Tests for {@link ContextBase#getCopyOfScheduledFutures()}.
 */
public class ContextBase_getCopyOfScheduledFutures_25_STest {

    @Test
    public void testGetCopyOfScheduledFutures() throws Exception {
        // Create a fresh ContextBase instance.
        ContextBase context = new ContextBase();

        // -----------------------------------------------------------------
        // 1. Verify that a newly created context returns an empty copy.
        // -----------------------------------------------------------------
        List<ScheduledFuture<?>> emptyCopy = context.getCopyOfScheduledFutures();
        assertNotNull("Copy should never be null", emptyCopy);
        assertTrue("Copy of a fresh context should be empty", emptyCopy.isEmpty());

        // -----------------------------------------------------------------
        // 2. Insert a mock ScheduledFuture into the internal list via reflection.
        // -----------------------------------------------------------------
        Field scheduledFuturesField = ContextBase.class.getDeclaredField("scheduledFutures");
        scheduledFuturesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<ScheduledFuture<?>> internalList = (List<ScheduledFuture<?>>) scheduledFuturesField.get(context);

        ScheduledFuture<?> mockFuture = Mockito.mock(ScheduledFuture.class);
        internalList.add(mockFuture);

        // -----------------------------------------------------------------
        // 3. Retrieve a copy and verify its contents.
        // -----------------------------------------------------------------
        List<ScheduledFuture<?>> copy = context.getCopyOfScheduledFutures();

        // The copy must be a different object (defensive copy).
        assertNotSame("Returned list should be a defensive copy", internalList, copy);
        // It should contain exactly the mock we added.
        assertEquals("Copy should contain one element", 1, copy.size());
        assertSame("Element in copy should be the same mock instance", mockFuture, copy.get(0));

        // -----------------------------------------------------------------
        // 4. Mutate the returned copy and ensure the internal list is unchanged.
        // -----------------------------------------------------------------
        copy.clear();
        assertTrue("Clearing the copy must not affect the internal list", internalList.size() == 1);
        assertSame("Internal list should still contain the original mock", mockFuture, internalList.get(0));
    }
}
