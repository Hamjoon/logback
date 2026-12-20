package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Set;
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
        Set<ScheduledFuture<?>> beforeSet = (Set<ScheduledFuture<?>>) scheduledFuturesField.get(context);
        assertTrue("The scheduledFutures set should be empty before adding.", beforeSet.isEmpty());

        // Act: add the mock future
        context.addScheduledFuture(mockFuture);

        // Assert: the set now contains the added future
        @SuppressWarnings("unchecked")
        Set<ScheduledFuture<?>> afterSet = (Set<ScheduledFuture<?>>) scheduledFuturesField.get(context);
        assertEquals("The scheduledFutures set should contain exactly one element after adding.", 1, afterSet.size());
        assertTrue("The scheduledFutures set should contain the added future.", afterSet.contains(mockFuture));
    }
}
