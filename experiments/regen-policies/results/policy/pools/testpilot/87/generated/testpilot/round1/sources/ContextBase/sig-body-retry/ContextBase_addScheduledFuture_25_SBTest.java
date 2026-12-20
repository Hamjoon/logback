package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import java.util.Collection;
import java.util.concurrent.ScheduledFuture;
import java.lang.reflect.Field;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ContextBase_addScheduledFuture_25_SBTest {

    @Test
    public void testAddScheduledFuture() throws Exception {
        // Arrange: create a ContextBase and a mock ScheduledFuture
        ContextBase context = new ContextBase();
        @SuppressWarnings("unchecked")
        ScheduledFuture<Object> mockFuture = (ScheduledFuture<Object>) mock(ScheduledFuture.class);

        // Act: add the mock future to the context
        context.addScheduledFuture(mockFuture);

        // Assert: the internal scheduledFutures collection contains the mock
        Field field = ContextBase.class.getDeclaredField("scheduledFutures");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Collection<ScheduledFuture<?>> scheduledFutures = (Collection<ScheduledFuture<?>>) field.get(context);

        assertNotNull("scheduledFutures collection should not be null", scheduledFutures);
        assertEquals("scheduledFutures should contain exactly one element", 1, scheduledFutures.size());
        assertTrue("scheduledFutures should contain the added future", scheduledFutures.contains(mockFuture));
    }
}
