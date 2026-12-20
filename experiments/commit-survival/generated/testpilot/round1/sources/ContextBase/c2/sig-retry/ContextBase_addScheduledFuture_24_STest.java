package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;
import java.util.concurrent.ScheduledFuture;

import static org.junit.Assert.*;

public class ContextBase_addScheduledFuture_24_STest {

    @Test
    public void testAddScheduledFuture() throws Exception {
        // Arrange: create a ContextBase instance and a mock ScheduledFuture
        ContextBase context = new ContextBase();
        @SuppressWarnings("unchecked")
        ScheduledFuture<Object> mockFuture = (ScheduledFuture<Object>) Mockito.mock(ScheduledFuture.class);

        // Act: add the mock future to the context
        context.addScheduledFuture(mockFuture);

        // Assert: the internal scheduledFutures collection contains the added future
        // The field is private; use reflection to obtain it.
        Field field = ContextBase.class.getDeclaredField("scheduledFutures");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<ScheduledFuture<?>> scheduledFutures = (List<ScheduledFuture<?>>) field.get(context);

        assertNotNull("The scheduledFutures collection should not be null", scheduledFutures);
        assertTrue("The scheduledFutures collection should contain the added future",
                scheduledFutures.contains(mockFuture));
    }
}
