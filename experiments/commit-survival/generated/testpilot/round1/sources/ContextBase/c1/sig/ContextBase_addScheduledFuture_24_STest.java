package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.LogbackLock;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.util.ExecutorServiceUtil;
import ch.qos.logback.core.util.NetworkAddressUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Set;
import java.util.concurrent.ScheduledFuture;
import java.lang.reflect.Field;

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
        Set<ScheduledFuture<?>> scheduledFutures = (Set<ScheduledFuture<?>>) field.get(context);

        // Assert: the set contains exactly the mock future added
        assertNotNull("scheduledFutures set should not be null", scheduledFutures);
        assertEquals("scheduledFutures should contain exactly one element", 1, scheduledFutures.size());
        assertTrue("scheduledFutures should contain the added future", scheduledFutures.contains(mockFuture));

        // Adding the same future again should not increase the size (Set semantics)
        context.addScheduledFuture(mockFuture);
        assertEquals("scheduledFutures size should remain 1 after adding duplicate", 1, scheduledFutures.size());
    }
}
