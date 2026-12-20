package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import java.util.List;
import java.util.concurrent.ScheduledFuture;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ContextBase#getCopyOfScheduledFutures()}.
 */
public class ContextBase_getCopyOfScheduledFutures_25_SBTest {

    @Test
    public void testGetCopyOfScheduledFutures() {
        // Arrange: create a fresh ContextBase instance.
        ContextBase context = new ContextBase();

        // Initially the list should be empty.
        List<ScheduledFuture<?>> initialCopy = context.getCopyOfScheduledFutures();
        assertTrue("Expected empty list on fresh context", initialCopy.isEmpty());

        // Create a mock ScheduledFuture and add it to the context.
        @SuppressWarnings("unchecked")
        ScheduledFuture<Object> mockFuture = (ScheduledFuture<Object>) Mockito.mock(ScheduledFuture.class);
        context.addScheduledFuture(mockFuture);

        // Act: obtain a copy after adding the future.
        List<ScheduledFuture<?>> copyAfterAdd = context.getCopyOfScheduledFutures();

        // Assert: the copy reflects the internal state.
        assertThat(copyAfterAdd, hasSize(1));
        assertThat(copyAfterAdd, contains((ScheduledFuture<?>) mockFuture));

        // Modify the returned list and ensure it does not affect the context's internal list.
        copyAfterAdd.clear();
        assertTrue("Clearing the returned list must not affect the context", copyAfterAdd.isEmpty());

        // Retrieve a fresh copy and verify the internal list still contains the mock.
        List<ScheduledFuture<?>> freshCopy = context.getCopyOfScheduledFutures();
        assertThat(freshCopy, hasSize(1));
        assertThat(freshCopy, contains((ScheduledFuture<?>) mockFuture));

        // Finally, ensure that each call returns a new list instance (i.e., not the same reference).
        assertNotSame("Each call should return a new list instance", copyAfterAdd, freshCopy);
    }
}
