package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link SyslogAppenderBase#start()}.
 */
public class SyslogAppenderBase_start_1_STest {

    /**
     * Verifies that {@code start()} succeeds when all mandatory properties are set
     * and that it fails (producing an error status) when a required property
     * (the layout) is missing.
     */
    @Test
    public void testStart() {
        // -------------------------------------------------
        // 1) Successful start when everything is configured
        // -------------------------------------------------
        TestSyslogAppender goodAppender = new TestSyslogAppender();
        @SuppressWarnings("unchecked")
        Layout<Object> mockLayout = Mockito.mock(Layout.class);
        goodAppender.setLayout(mockLayout);
        goodAppender.setSyslogHost("localhost");
        goodAppender.setPort(514);
        goodAppender.start();

        // the appender should be started and no error status should be present
        assertTrue("Appender should be started when configuration is complete", goodAppender.isStarted());
        List<Status> goodStatuses = goodAppender.getStatusManager().getCopyOfStatusList();
        assertThat("No error statuses expected for a correctly configured appender",
                goodStatuses, not(hasItem(hasProperty("level", equalTo(ch.qos.logback.core.status.Status.ERROR)))));

        // -------------------------------------------------
        // 2) Failed start when layout is missing
        // -------------------------------------------------
        TestSyslogAppender badAppender = new TestSyslogAppender();
        badAppender.setSyslogHost("localhost");
        badAppender.setPort(514);
        // deliberately NOT setting a layout
        badAppender.start();

        // the appender must NOT be started
        assertFalse("Appender should NOT be started when layout is missing", badAppender.isStarted());

        // an error status containing the word "layout" must have been added
        List<Status> badStatuses = badAppender.getStatusManager().getCopyOfStatusList();
        assertThat("An error status about missing layout is expected",
                badStatuses,
                hasItem(hasProperty("message", containsString("No layout"))));
    }

    /**
     * Minimal concrete implementation of {@link SyslogAppenderBase} for testing.
     * The {@code connect()} method is overridden to avoid any real network activity.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // No-op – we are not testing actual logging.
        }

        @Override
        protected void connect() {
            // Simulate a successful connection without opening a real socket.
        }

        @Override
        protected int getSeverityForEvent(Object eventObject) {
            // Return a default severity (e.g., INFO = 6) – the exact value is irrelevant for this test.
            return 6;
        }
    }
}
