package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;
import java.util.concurrent.ScheduledFuture;
import java.lang.reflect.Field;
import org.mockito.Mockito;

/**
 * Tests for {@link ContextBase#addScheduledFuture(ScheduledFuture)}.
 */
public class ContextBase_addScheduledFuture_24_STest {

    @Test
    public void testAddScheduledFuture() throws Exception {
        // Arrange: create a ContextBase and a mock ScheduledFuture
        ContextBase context = new ContextBase();
        @SuppressWarnings("unchecked")
        ScheduledFuture<Object> mockFuture = (ScheduledFuture<Object>) Mockito.mock(ScheduledFuture.class);

        // Act: add the mock future to the context
        context.addScheduledFuture(mockFuture);

        // Use reflection to obtain the private 'scheduledFutures' field
        Field field = ContextBase.class.getDeclaredField("scheduledFutures");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<ScheduledFuture<?>> scheduledFutures = (List<ScheduledFuture<?>>) field.get(context);

        // Assert: the list contains exactly the mock future added
        assertNotNull("scheduledFutures list should not be null", scheduledFutures);
        assertEquals("scheduledFutures should contain exactly one element after first add", 1, scheduledFutures.size());
        assertTrue("scheduledFutures should contain the added future", scheduledFutures.contains(mockFuture));

        // Adding the same future again should increase the size (List semantics)
        context.addScheduledFuture(mockFuture);
        assertEquals("scheduledFutures size should be 2 after adding duplicate", 2, scheduledFutures.size());
        // Both entries should be the same mock instance
        assertEquals("Both entries should be the same mock future", mockFuture, scheduledFutures.get(0));
        assertEquals("Both entries should be the same mock future", mockFuture, scheduledFutures.get(1));
    }
}
