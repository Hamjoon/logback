package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import java.util.List;
import java.util.concurrent.ScheduledFuture;
import java.lang.reflect.Field;
import static org.junit.Assert.assertTrue;
import org.mockito.Mockito;

/**
 * Test for {@link ContextBase#addScheduledFuture(ScheduledFuture)}.
 * The test verifies that the scheduled future is stored internally and that it is cancelled
 * when the context is stopped.
 */
public class ContextBase_addScheduledFuture_25_STest {

    @Test
    public void testAddScheduledFuture() throws Exception {
        // Arrange: create a ContextBase and a mock ScheduledFuture
        ContextBase context = new ContextBase();
        @SuppressWarnings("unchecked")
        ScheduledFuture<Object> mockFuture = (ScheduledFuture<Object>) Mockito.mock(ScheduledFuture.class);

        // Act: add the mock future to the context
        context.addScheduledFuture(mockFuture);

        // Assert 1: the future is stored in the private 'scheduledFutures' list
        Field field = ContextBase.class.getDeclaredField("scheduledFutures");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<ScheduledFuture<?>> stored = (List<ScheduledFuture<?>>) field.get(context);
        assertTrue("The scheduled future should be stored in the context", stored.contains(mockFuture));

        // Act 2: stop the context, which should cancel all stored futures
        context.stop();

        // Assert 2: verify that cancel(false) was invoked on the mock future
        // (Logback's ContextBase cancels scheduled futures with 'mayInterruptIfRunning' set to false)
        Mockito.verify(mockFuture).cancel(false);
    }
}
