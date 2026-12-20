package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Collection;
import java.util.concurrent.ScheduledFuture;
import java.lang.reflect.Field;

/**
 * Test for {@link ContextBase#addScheduledFuture(ScheduledFuture)}.
 */
public class ContextBase_addScheduledFuture_24_SBTest {

    @Test
    public void testAddScheduledFuture() throws Exception {
        // Arrange: create a fresh ContextBase and a mock ScheduledFuture
        ContextBase context = new ContextBase();
        @SuppressWarnings("unchecked")
        ScheduledFuture<Object> mockFuture = (ScheduledFuture<Object>) Mockito.mock(ScheduledFuture.class);

        // Use reflection to obtain the private 'scheduledFutures' field
        Field scheduledFuturesField = ContextBase.class.getDeclaredField("scheduledFutures");
        scheduledFuturesField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Collection<ScheduledFuture<?>> beforeCollection =
                (Collection<ScheduledFuture<?>>) scheduledFuturesField.get(context);
        assertTrue("The scheduledFutures collection should be empty before adding.", beforeCollection.isEmpty());

        // Act: add the mock future
        context.addScheduledFuture(mockFuture);

        // Assert: the collection now contains the added future
        @SuppressWarnings("unchecked")
        Collection<ScheduledFuture<?>> afterCollection =
                (Collection<ScheduledFuture<?>>) scheduledFuturesField.get(context);
        assertEquals("The scheduledFutures collection should contain exactly one element after adding.", 1,
                afterCollection.size());
        assertTrue("The scheduledFutures collection should contain the added future.", afterCollection.contains(mockFuture));
    }
}
