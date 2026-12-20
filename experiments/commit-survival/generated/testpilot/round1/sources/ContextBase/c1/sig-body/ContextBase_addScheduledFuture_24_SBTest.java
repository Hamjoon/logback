package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import java.util.List;
import java.util.concurrent.ScheduledFuture;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

import static org.mockito.Mockito.*;

public class ContextBase_addScheduledFuture_24_SBTest {

    @Test
    public void testAddScheduledFuture() throws Exception {
        // Arrange: create a ContextBase instance and a mock ScheduledFuture
        ContextBase context = new ContextBase();
        @SuppressWarnings("unchecked")
        ScheduledFuture<Object> mockFuture = (ScheduledFuture<Object>) mock(ScheduledFuture.class);

        // Act: add the mock future to the context
        context.addScheduledFuture(mockFuture);

        // Assert: use reflection to verify that the internal list now contains the mock
        Field field = ContextBase.class.getDeclaredField("scheduledFutures");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<ScheduledFuture<?>> scheduledFutures = (List<ScheduledFuture<?>>) field.get(context);

        assertNotNull("The scheduledFutures list should not be null", scheduledFutures);
        assertEquals("The scheduledFutures list should contain exactly one element", 1, scheduledFutures.size());
        assertSame("The element in the list should be the mock future we added", mockFuture, scheduledFutures.get(0));
    }
}
