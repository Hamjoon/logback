package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import java.util.List;
import java.util.concurrent.ScheduledFuture;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

public class ContextBase_getCopyOfScheduledFutures_25_SBTest {

    @Test
    public void testGetCopyOfScheduledFutures() {
        // Arrange: create a ContextBase and add a mocked ScheduledFuture
        ContextBase context = new ContextBase();
        @SuppressWarnings("unchecked")
        ScheduledFuture<Object> mockFuture = (ScheduledFuture<Object>) Mockito.mock(ScheduledFuture.class);
        context.addScheduledFuture(mockFuture);

        // Act: obtain a copy of the scheduled futures list
        List<ScheduledFuture<?>> copy1 = context.getCopyOfScheduledFutures();

        // Assert: the copy contains the added future and is a separate list instance
        assertThat(copy1, hasSize(1));
        assertSame("The list should contain the exact future that was added", mockFuture, copy1.get(0));

        // Obtain a second copy and verify it is a different object from the first copy
        List<ScheduledFuture<?>> copy2 = context.getCopyOfScheduledFutures();
        assertNotSame("Each call should return a new list instance", copy1, copy2);
        assertThat(copy2, hasSize(1));
        assertSame(mockFuture, copy2.get(0));

        // Mutate the first copy and ensure the internal list inside ContextBase is unaffected
        copy1.clear();
        assertThat("Clearing the returned copy must not affect the internal list",
                context.getCopyOfScheduledFutures(), hasSize(1));
    }
}
