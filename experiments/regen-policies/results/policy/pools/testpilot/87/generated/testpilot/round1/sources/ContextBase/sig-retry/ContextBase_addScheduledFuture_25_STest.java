package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import java.util.concurrent.ScheduledFuture;
import static org.mockito.Mockito.*;

public class ContextBase_addScheduledFuture_25_STest {

    @Test
    public void testAddScheduledFuture() {
        // Arrange: create a ContextBase, start it and a mock ScheduledFuture
        ContextBase context = new ContextBase();
        context.start(); // ensure the lifecycle is active so stop() performs cleanup

        @SuppressWarnings("unchecked")
        ScheduledFuture<Object> mockFuture = (ScheduledFuture<Object>) mock(ScheduledFuture.class);

        // Act: add the mock future to the context and then stop the context
        context.addScheduledFuture(mockFuture);
        context.stop();

        // Assert: verify that the context attempted to cancel the scheduled future
        verify(mockFuture, times(1)).cancel(true);
    }
}
