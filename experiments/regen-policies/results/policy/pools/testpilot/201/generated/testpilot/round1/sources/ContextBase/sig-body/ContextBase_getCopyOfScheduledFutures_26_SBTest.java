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
public class ContextBase_getCopyOfScheduledFutures_26_SBTest {

    @Test
    public void testGetCopyOfScheduledFutures() {
        // Arrange: create a fresh ContextBase and verify the initial copy is empty.
        ContextBase context = new ContextBase();
        List<ScheduledFuture<?>> initialCopy = context.getCopyOfScheduledFutures();
        assertThat("Initial copy should be empty", initialCopy, Matchers.empty());

        // Act: add a mocked ScheduledFuture to the context.
        @SuppressWarnings("unchecked")
        ScheduledFuture<Object> mockFuture = (ScheduledFuture<Object>) Mockito.mock(ScheduledFuture.class);
        context.addScheduledFuture(mockFuture);

        // Retrieve a copy and verify it contains the added future.
        List<ScheduledFuture<?>> copyAfterAdd = context.getCopyOfScheduledFutures();
        assertThat("Copy after adding should contain exactly one element", copyAfterAdd, Matchers.hasSize(1));
        assertThat("The element in the copy should be the mock we added", copyAfterAdd, Matchers.contains(mockFuture));

        // Verify that each call returns a new list instance (defensive copy).
        List<ScheduledFuture<?>> secondCopy = context.getCopyOfScheduledFutures();
        assertNotSame("Each call should return a new list instance", copyAfterAdd, secondCopy);

        // Modify the returned list and ensure the internal list inside ContextBase is unaffected.
        secondCopy.clear();
        List<ScheduledFuture<?>> thirdCopy = context.getCopyOfScheduledFutures();
        assertThat("Internal list should still contain the mock after external modification", thirdCopy, Matchers.hasSize(1));
        assertThat("The internal list should still contain the original mock", thirdCopy, Matchers.contains(mockFuture));
    }
}
