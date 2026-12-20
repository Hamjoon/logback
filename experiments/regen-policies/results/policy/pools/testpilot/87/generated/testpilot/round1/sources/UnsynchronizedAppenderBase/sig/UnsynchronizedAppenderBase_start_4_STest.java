package ch.qos.logback.core;

import ch.qos.logback.core.UnsynchronizedAppenderBase;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link UnsynchronizedAppenderBase#start()}.
 */
public class UnsynchronizedAppenderBase_start_4_STest {

    /**
     * Verifies that {@code start()}:
     * <ul>
     *   <li>sets the appender's started flag,</li>
     *   <li>starts attached filters, and</li>
     *   <li>issues a {@link WarnStatus} when invoked a second time.</li>
     * </ul>
     */
    @Test
    public void testStart() {
        // ----- create a concrete appender (UnsynchronizedAppenderBase is abstract) -----
        class TestAppender extends UnsynchronizedAppenderBase<Object> {
            @Override
            protected void append(Object eventObject) {
                // no‑op for the test
            }
        }

        // ----- create a filter that records whether start() was called -----
        class TestFilter extends Filter<Object> {
            private boolean started = false;

            @Override
            public void start() {
                super.start();
                started = true;
            }

            boolean isStarted() {
                return started;
            }

            @Override
            public FilterReply decide(Object event) {
                return FilterReply.NEUTRAL;
            }
        }

        // ----- mock the Logback context and its StatusManager -----
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // ----- assemble the appender -----
        TestAppender appender = new TestAppender();
        appender.setContext(mockContext);
        TestFilter filter = new TestFilter();
        appender.addFilter(filter);

        // ----- pre‑conditions -----
        assertFalse("Appender should not be started before start()", appender.isStarted());
        assertFalse("Filter should not be started before appender.start()", filter.isStarted());

        // ----- first start -----
        appender.start();

        assertTrue("Appender should be started after start()", appender.isStarted());
        assertTrue("Filter should be started when appender.start() is invoked", filter.isStarted());

        // ----- second start – should generate a WarnStatus -----
        appender.start();

        // Verify that a WarnStatus containing the phrase "already started" was added.
        Mockito.verify(mockStatusManager).add(Mockito.argThat(
                status -> status instanceof WarnStatus &&
                          ((WarnStatus) status).getMessage().contains("already started")
        ));
    }
}
