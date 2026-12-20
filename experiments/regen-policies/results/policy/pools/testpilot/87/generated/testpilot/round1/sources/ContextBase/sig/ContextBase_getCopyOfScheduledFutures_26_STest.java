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
public class ContextBase_getCopyOfScheduledFutures_26_STest {

    @Test
    public void testGetCopyOfScheduledFutures() {
        // Arrange: create a ContextBase and a mocked ScheduledFuture
        ContextBase context = new ContextBase();
        @SuppressWarnings("unchecked")
        ScheduledFuture<Object> mockFuture = (ScheduledFuture<Object>) Mockito.mock(ScheduledFuture.class);

        // Act: add the mock to the context and obtain a copy of the list
        context.addScheduledFuture(mockFuture);
        List<ScheduledFuture<?>> copy1 = context.getCopyOfScheduledFutures();

        // Assert: the copy contains exactly the mock we added
        assertThat(copy1, hasSize(1));
        assertThat(copy1, contains((ScheduledFuture<?>) mockFuture));

        // Verify that the returned list is a *copy* (modifying it does not affect the internal list)
        copy1.clear(); // clear the copy
        List<ScheduledFuture<?>> copy2 = context.getCopyOfScheduledFutures();
        assertThat("Internal list should remain unchanged after mutating the returned copy",
                copy2, hasSize(1));
        assertThat(copy2, contains((ScheduledFuture<?>) mockFuture));

        // Also verify that the returned list is not the same instance as the internal list
        assertNotSame("Returned list must be a new instance each call", copy1, copy2);
    }
}
