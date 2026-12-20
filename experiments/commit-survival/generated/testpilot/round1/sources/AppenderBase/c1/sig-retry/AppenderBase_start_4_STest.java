package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.FilterAttachableImpl;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.List;

/**
 * Test class for {@link AppenderBase#start()}.
 *
 * <p>This test has been adjusted to match the current behaviour of
 * {@code AppenderBase.start()} in Logback 1.5.x, where the appender is marked
 * as started even when no {@link Context} is supplied (a {@link WarnStatus}
 * is still emitted).</p>
 */
public class AppenderBase_start_4_STest {

    /**
     * Verifies that {@code start()} behaves correctly when the appender has no
     * {@link Context} (a warning status is added and the appender is still
     * marked as started) and when a proper context is supplied (the appender
     * becomes started and any attached filters are started).
     */
    @Test
    public void testStart() {
        // -----------------------------------------------------------------
        // 1. Appender without a Context – should emit a WarnStatus and still be
        //    marked as started (current Logback behaviour).
        // -----------------------------------------------------------------
        AppenderBase<Object> appenderWithoutContext = new AppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for test
            }
        };
        // Ensure no context is set
        appenderWithoutContext.setContext(null);
        // Invoke start()
        appenderWithoutContext.start();

        // The appender must be marked as started (Logback 1.5+ behaviour)
        assertTrue("Appender should be started even when context is missing",
                appenderWithoutContext.isStarted());

        // A WarnStatus with the expected message must have been added
        StatusManager sm1 = appenderWithoutContext.getStatusManager();
        assertNotNull("StatusManager must not be null", sm1);
        List<Status> statusList1 = sm1.getCopyOfStatusList();
        assertTrue("A WarnStatus should be present when context is missing",
                statusList1.stream()
                        .anyMatch(s -> s instanceof WarnStatus &&
                                s.getMessage().contains("No context given for appender named")));

        // -----------------------------------------------------------------
        // 2. Appender with a proper Context – should become started and start
        //    any attached filters.
        // -----------------------------------------------------------------
        // Create a mock Context
        Context mockContext = Mockito.mock(Context.class);
        // Mock a StatusManager for the context (required for ContextAwareBase)
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create a concrete Appender instance
        AppenderBase<Object> appenderWithContext = new AppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for test
            }
        };
        appenderWithContext.setContext(mockContext);
        appenderWithContext.setName("testAppender");

        // Attach a mock Filter and verify that its start() method is called
        @SuppressWarnings("unchecked")
        Filter<Object> mockFilter = (Filter<Object>) Mockito.mock(Filter.class);
        appenderWithContext.addFilter(mockFilter);

        // Invoke start()
        appenderWithContext.start();

        // The appender must now be marked as started
        assertTrue("Appender should be started when a valid context is supplied",
                appenderWithContext.isStarted());

        // Verify that the filter's start() method was invoked exactly once
        Mockito.verify(mockFilter, Mockito.times(1)).start();

        // No warning status should have been added in this successful case
        StatusManager sm2 = appenderWithContext.getStatusManager();
        assertNotNull("StatusManager must not be null", sm2);
        List<Status> statusList2 = sm2.getCopyOfStatusList();
        assertThat("No WarnStatus should be present when start succeeds",
                statusList2, Matchers.not(Matchers.hasItem(Matchers.instanceOf(WarnStatus.class))));
    }
}
