package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.instanceOf;
import static org.mockito.Mockito.*;

public class AppenderBase_start_4_STest {

    // a minimal concrete appender so we can instantiate AppenderBase
    private static class TestAppender extends AppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // no‑op
        }
    }

    @Test
    public void testStart() {
        // -----------------------------------------------------------------
        // 1. Verify that a normal start marks the appender as started.
        // -----------------------------------------------------------------
        TestAppender appender = new TestAppender();

        // mock Context and its StatusManager
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // attach the mocked context
        appender.setContext(mockContext);

        // first start – should succeed
        appender.start();
        assertTrue("Appender should be started after first start()", appender.isStarted());

        // -----------------------------------------------------------------
        // 2. Verify that a second start produces a WarnStatus (duplicate start).
        // -----------------------------------------------------------------
        // reset the mock to capture only the second call
        reset(mockStatusManager);

        // second start – should generate a warning status
        appender.start();

        // capture the status that was added
        ArgumentCaptor<WarnStatus> captor = ArgumentCaptor.forClass(WarnStatus.class);
        verify(mockStatusManager).add(captor.capture());

        WarnStatus capturedStatus = captor.getValue();
        assertNotNull("A WarnStatus should have been added on duplicate start", capturedStatus);
        assertThat(capturedStatus, instanceOf(WarnStatus.class));
        assertTrue("The warning message should mention 'already started'",
                capturedStatus.getMessage().contains("already started"));
    }
}
