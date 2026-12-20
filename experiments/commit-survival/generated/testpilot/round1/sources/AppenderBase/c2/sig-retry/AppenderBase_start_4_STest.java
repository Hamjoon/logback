package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Test for {@link AppenderBase#start()}.
 */
public class AppenderBase_start_4_STest {

    @Test
    public void testStart() {
        // Arrange: create a concrete appender and give it a mock Context
        TestAppender appender = new TestAppender();
        ch.qos.logback.core.Context mockContext = Mockito.mock(ch.qos.logback.core.Context.class);
        appender.setContext(mockContext);

        // Add a mock filter – we want to verify that its start() method is invoked
        @SuppressWarnings("unchecked")
        Filter<Object> mockFilter = (Filter<Object>) Mockito.mock(Filter.class);
        appender.addFilter(mockFilter);

        // Act: start the appender
        appender.start();

        // Assert: the appender reports itself as started
        assertTrue("Appender should be started", appender.isStarted());

        // Assert: the filter's start() method was called exactly once
        Mockito.verify(mockFilter, Mockito.times(1)).start();

        // Assert: no WarnStatus was added (i.e., context was present)
        assertThat("No WarnStatus should be present",
                appender.getStatusManager().getCopyOfStatusList(),
                Matchers.not(Matchers.hasItem(Matchers.instanceOf(WarnStatus.class))));
    }

    /**
     * Minimal concrete implementation of {@link AppenderBase} for testing purposes.
     */
    private static class TestAppender extends AppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op – we are only interested in the start() behaviour
        }
    }
}
