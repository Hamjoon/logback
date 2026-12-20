package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AppenderBase#start()}.
 */
public class AppenderBase_start_4_STest {

    /**
     * A minimal concrete appender that records whether {@code startInternal()}
     * has been invoked.
     */
    private static class TestAppender extends AppenderBase<Object> {
        boolean startInternalCalled = false;

        @Override
        protected void startInternal() {
            startInternalCalled = true;
        }

        @Override
        protected void append(Object eventObject) {
            // no‑op for this test
        }

        @Override
        public void stop() {
            // no‑op for this test
        }
    }

    @Test
    public void testStart() {
        // ----- arrange -------------------------------------------------------
        TestAppender appender = new TestAppender();

        // mock a filter and make sure it is started when the appender starts
        @SuppressWarnings("unchecked")
        Filter<Object> filter = Mockito.mock(Filter.class);
        appender.addFilter(filter);

        // mock a Context and its StatusManager – required for AppenderBase
        Context context = Mockito.mock(Context.class);
        StatusManager statusManager = Mockito.mock(StatusManager.class);
        Mockito.when(context.getStatusManager()).thenReturn(statusManager);
        appender.setContext(context);

        // ----- act -----------------------------------------------------------
        appender.start();

        // ----- assert ---------------------------------------------------------
        // the appender must be marked as started
        assertTrue("Appender should be started", appender.isStarted());

        // startInternal() must have been called
        assertTrue("startInternal() should have been invoked", appender.startInternalCalled);

        // the attached filter must have been started exactly once
        Mockito.verify(filter, Mockito.times(1)).start();

        // no WarnStatus should have been added to the status manager
        Mockito.verify(statusManager, Mockito.never())
               .add(Mockito.<Status>argThat(status -> status instanceof WarnStatus));
    }
}
