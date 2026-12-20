package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Set;
import java.util.concurrent.ScheduledFuture;

import static org.junit.Assert.*;

public class ContextBase_addScheduledFuture_25_SBTest {

    @Test
    public void testAddScheduledFuture() throws Exception {
        // Arrange: create a ContextBase instance and a mock ScheduledFuture
        ContextBase context = new ContextBase();
        @SuppressWarnings("unchecked")
        ScheduledFuture<Object> mockFuture = (ScheduledFuture<Object>) Mockito.mock(ScheduledFuture.class);

        // Act: add the mock future to the context
        context.addScheduledFuture(mockFuture);

        // Assert: the internal scheduledFutures collection now contains the mock
        Field field = ContextBase.class.getDeclaredField("scheduledFutures");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<ScheduledFuture<?>> scheduledFutures = (Set<ScheduledFuture<?>>) field.get(context);

        assertNotNull("scheduledFutures set should not be null", scheduledFutures);
        assertEquals("scheduledFutures set should contain exactly one element", 1, scheduledFutures.size());
        assertTrue("scheduledFutures set should contain the added future", scheduledFutures.contains(mockFuture));
    }
}
