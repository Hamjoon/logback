package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.Appender;
import ch.qos.logback.core.spi.AppenderAttachable;
import ch.qos.logback.core.spi.StatusListener;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

/**
 * Tests the {@code addAppender(Appender<E>)} method of {@link AsyncAppenderBase}.
 * The method should accept the first appender and reject any subsequent ones,
 * emitting a WARN status.
 */
public class AsyncAppenderBase_addAppender_17_SBTest {

    /**
     * Simple in‑memory {@link StatusListener} that records all received {@link Status}
     * objects. This replaces the missing {@code ListStatusListener} from the original
     * test.
     */
    private static class SimpleListStatusListener implements StatusListener {
        private final List<Status> statusList = new ArrayList<>();

        @Override
        public void addStatusEvent(Status status) {
            statusList.add(status);
        }

        public List<Status> getCopyOfStatusList() {
            return new ArrayList<>(statusList);
        }
    }

    @Test
    public void testAddAppender() {
        // Create a minimal concrete AsyncAppenderBase instance (String events)
        AsyncAppenderBase<String> async = new AsyncAppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // no‑op – we are only interested in addAppender behaviour
            }
        };

        // Attach a SimpleListStatusListener to capture status messages
        SimpleListStatusListener statusListener = new SimpleListStatusListener();
        async.addStatusListener(statusListener);

        // First mock appender – should be accepted
        @SuppressWarnings("unchecked")
        Appender<String> firstAppender = (Appender<String>) Mockito.mock(Appender.class);
        Mockito.when(firstAppender.getName()).thenReturn("first");
        async.addAppender(firstAppender);

        // Verify that the first appender is attached
        assertSame("First appender should be attached",
                firstAppender,
                async.getAppender("first"));

        // Second mock appender – should be ignored and generate a WARN status
        @SuppressWarnings("unchecked")
        Appender<String> secondAppender = (Appender<String>) Mockito.mock(Appender.class);
        Mockito.when(secondAppender.getName()).thenReturn("second");
        async.addAppender(secondAppender);

        // The second appender must NOT be attached
        assertNull("Second appender must not be attached",
                async.getAppender("second"));

        // The first appender must still be present
        assertSame("First appender must still be attached after second attempt",
                firstAppender,
                async.getAppender("first"));

        // Verify that a WARN status was recorded about the extra appender
        boolean warnFound = false;
        for (Status s : statusListener.getCopyOfStatusList()) {
            if (s.getLevel() == Status.WARN &&
                s.getMessage().contains("One and only one appender may be attached")) {
                warnFound = true;
                break;
            }
        }
        assertTrue("A WARN status about a second appender should have been logged", warnFound);
    }
}
