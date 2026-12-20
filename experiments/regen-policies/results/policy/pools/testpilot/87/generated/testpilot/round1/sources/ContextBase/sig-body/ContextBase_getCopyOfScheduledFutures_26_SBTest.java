package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import org.mockito.Mockito;
import java.util.List;
import java.util.concurrent.ScheduledFuture;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ContextBase_getCopyOfScheduledFutures_26_SBTest {

    @Test
    public void testGetCopyOfScheduledFutures() {
        // Arrange: create a ContextBase and add a mocked ScheduledFuture
        ContextBase context = new ContextBase();
        @SuppressWarnings("unchecked")
        ScheduledFuture<Object> future1 = (ScheduledFuture<Object>) Mockito.mock(ScheduledFuture.class);
        context.addScheduledFuture(future1);

        // Act: obtain a copy of the internal list
        List<ScheduledFuture<?>> copy1 = context.getCopyOfScheduledFutures();

        // Assert: the copy reflects the current state
        assertEquals("Copy should contain exactly one element", 1, copy1.size());
        assertSame("The element in the copy should be the same mock that was added", future1, copy1.get(0));

        // Modify the returned copy and verify the internal list is unaffected
        copy1.clear();
        List<ScheduledFuture<?>> copy2 = context.getCopyOfScheduledFutures();
        assertEquals("Internal list must remain unchanged after mutating the copy", 1, copy2.size());
        assertSame("Element must still be the original mock", future1, copy2.get(0));

        // Add a second future and verify a new copy reflects both entries
        @SuppressWarnings("unchecked")
        ScheduledFuture<Object> future2 = (ScheduledFuture<Object>) Mockito.mock(ScheduledFuture.class);
        context.addScheduledFuture(future2);
        List<ScheduledFuture<?>> copy3 = context.getCopyOfScheduledFutures();
        assertEquals("Copy should now contain two elements", 2, copy3.size());
        assertThat("Copy should contain the futures in insertion order", copy3, contains(future1, future2));
    }
}
