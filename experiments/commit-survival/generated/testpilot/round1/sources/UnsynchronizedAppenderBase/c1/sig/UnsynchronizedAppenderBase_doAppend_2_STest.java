package ch.qos.logback.core;

import ch.qos.logback.core.UnsynchronizedAppenderBase;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link UnsynchronizedAppenderBase#doAppend(Object)}.
 * The test covers three scenarios in a single @Test method:
 * <ul>
 *   <li>Appending when the appender has not been started – the event must be ignored.</li>
 *   <li>Appending when a {@link Filter} denies the event – the event must be ignored.</li>
 *   <li>Appending when a {@link Filter} accepts the event – the event must be recorded.</li>
 * </ul>
 */
public class UnsynchronizedAppenderBase_doAppend_2_STest {

    /**
     * Concrete appender used for testing. It simply records the events it receives.
     */
    private static class TestAppender extends UnsynchronizedAppenderBase<String> {
        final List<String> received = new ArrayList<>();

        @Override
        protected void append(String eventObject) {
            received.add(eventObject);
        }
    }

    @Test
    public void testDoAppend() {
        // --------------------------------------------------------------------
        // 1. Appender not started – doAppend must ignore the event.
        // --------------------------------------------------------------------
        TestAppender appender = new TestAppender();
        appender.setContext(new ContextBase()); // context required for status handling
        appender.setName("TEST");
        appender.doAppend("notStarted");
        assertTrue("No events should be recorded when appender is not started", appender.received.isEmpty());

        // --------------------------------------------------------------------
        // 2. Start the appender and add a DENY filter – event must be filtered out.
        // --------------------------------------------------------------------
        appender.start();
        @SuppressWarnings("unchecked")
        Filter<String> denyFilter = (Filter<String>) Mockito.mock(Filter.class);
        Mockito.when(denyFilter.decide(Mockito.anyString())).thenReturn(FilterReply.DENY);
        appender.addFilter(denyFilter);

        appender.doAppend("denied");
        // verify that the filter was consulted
        Mockito.verify(denyFilter, Mockito.times(1)).decide("denied");
        // event must not have been appended
        assertTrue("Event should be filtered out by DENY filter", appender.received.isEmpty());

        // --------------------------------------------------------------------
        // 3. Remove all filters, add an ACCEPT filter – event must be appended.
        // --------------------------------------------------------------------
        appender.clearAllFilters();
        @SuppressWarnings("unchecked")
        Filter<String> acceptFilter = (Filter<String>) Mockito.mock(Filter.class);
        Mockito.when(acceptFilter.decide(Mockito.anyString())).thenReturn(FilterReply.ACCEPT);
        appender.addFilter(acceptFilter);

        appender.doAppend("accepted");
        // verify that the accept filter was consulted
        Mockito.verify(acceptFilter, Mockito.times(1)).decide("accepted");
        // event must have been recorded
        assertEquals("Exactly one event should have been recorded after ACCEPT filter", 1, appender.received.size());
        assertEquals("The recorded event must be the one passed to doAppend", "accepted", appender.received.get(0));
    }
}
