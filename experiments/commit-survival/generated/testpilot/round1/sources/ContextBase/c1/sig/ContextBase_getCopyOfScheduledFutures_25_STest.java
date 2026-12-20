package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.List;
import java.util.concurrent.ScheduledFuture;

/**
 * Tests for {@link ContextBase#getCopyOfScheduledFutures()}.
 */
public class ContextBase_getCopyOfScheduledFutures_25_STest {

    @Test
    public void testGetCopyOfScheduledFutures() {
        // Arrange: create a ContextBase and add a mocked ScheduledFuture.
        ContextBase context = new ContextBase();
        @SuppressWarnings("unchecked")
        ScheduledFuture<Object> future1 = (ScheduledFuture<Object>) Mockito.mock(ScheduledFuture.class);
        context.addScheduledFuture(future1);

        // Act: obtain a copy of the scheduled futures list.
        List<ScheduledFuture<?>> copy1 = context.getCopyOfScheduledFutures();

        // Assert: the copy contains exactly the added future.
        assertThat(copy1, Matchers.hasSize(1));
        assertSame("The future in the copy should be the same instance that was added",
                future1, copy1.get(0));

        // Act: obtain a second copy and verify it is a different object.
        List<ScheduledFuture<?>> copy2 = context.getCopyOfScheduledFutures();
        assertNotSame("Each call should return a new list instance", copy1, copy2);

        // Modify the first copy and ensure the internal list is unaffected.
        copy1.clear();
        List<ScheduledFuture<?>> copyAfterClear = context.getCopyOfScheduledFutures();
        assertThat("Clearing the returned list must not affect the context's internal list",
                copyAfterClear, Matchers.hasSize(1));

        // Add a second future and verify the new copy reflects the change.
        @SuppressWarnings("unchecked")
        ScheduledFuture<Object> future2 = (ScheduledFuture<Object>) Mockito.mock(ScheduledFuture.class);
        context.addScheduledFuture(future2);
        List<ScheduledFuture<?>> copy3 = context.getCopyOfScheduledFutures();
        assertThat("After adding a second future the copy should contain two elements",
                copy3, Matchers.hasSize(2));
        assertTrue("Both futures should be present in the copy",
                copy3.contains(future1) && copy3.contains(future2));
    }
}
