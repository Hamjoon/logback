package ch.qos.logback.core;

import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import java.io.OutputStream;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests the {@link OutputStreamAppender#start()} method.
 */
public class OutputStreamAppender_start_2_SBTest {

    /**
     * Simple {@link StatusListener} implementation that records all received
     * {@link Status} objects in a list so that the test can make assertions on
     * them.
     */
    private static class RecordingStatusListener implements StatusListener {
        private final List<Status> statusList = new ArrayList<>();

        @Override
        public void addStatusEvent(Status status) {
            statusList.add(status);
        }

        public List<Status> getCopyOfStatusList() {
            return new ArrayList<>(statusList);
        }

        public void clear() {
            statusList.clear();
        }
    }

    /**
     * Verifies that {@code start()} behaves correctly in the
     * success case (encoder and output stream are set) and in the
     * failure case (encoder missing). The test also checks that
     * the encoder's {@code start()} method is invoked only when there
     * are no configuration errors.
     */
    @Test
    public void testStart() {
        // -----------------------------------------------------------------
        // 1. Set‑up a concrete OutputStreamAppender (type Object) and a
        //    mock encoder.
        // -----------------------------------------------------------------
        class TestOutputStreamAppender extends OutputStreamAppender<Object> {
            @Override
            protected void subAppend(Object eventObject) {
                // no‑op – not needed for this test
            }
        }

        TestOutputStreamAppender appender = new TestOutputStreamAppender();
        appender.setName("TEST");

        // Context + listener to capture status messages
        ContextBase context = new ContextBase();
        RecordingStatusListener listener = new RecordingStatusListener();
        context.getStatusManager().add(listener);
        appender.setContext(context);

        // Mock encoder – we only care about the start() and setOutputStream() calls
        @SuppressWarnings("unchecked")
        LayoutWrappingEncoder<Object> encoder = Mockito.mock(LayoutWrappingEncoder.class);
        appender.setEncoder(encoder);

        // A real output stream (any will do)
        OutputStream os = new ByteArrayOutputStream();
        appender.setOutputStream(os);

        // -----------------------------------------------------------------
        // 2. SUCCESS scenario – both encoder and output stream are present.
        // -----------------------------------------------------------------
        appender.start();

        // Appender should be started
        assertTrue("Appender should be started when configuration is correct", appender.isStarted());

        // No error or warning statuses should have been added
        assertThat("No status messages expected on successful start",
                listener.getCopyOfStatusList(), is(empty()));

        // Encoder.setOutputStream(OutputStream) must have been called exactly once
        Mockito.verify(encoder, Mockito.times(1)).setOutputStream(os);
        // Encoder.start() must have been called exactly once
        Mockito.verify(encoder, Mockito.times(1)).start();

        // -----------------------------------------------------------------
        // 3. FAILURE scenario – encoder is missing.
        // -----------------------------------------------------------------
        // Reset state for the second part of the test
        appender.stop();
        Mockito.reset(encoder);
        listener.clear(); // remove previous statuses

        // Remove the encoder, keep the output stream
        appender.setEncoder(null);

        // Attempt to start again
        appender.start();

        // Appender must NOT be started
        assertFalse("Appender must not start when encoder is missing", appender.isStarted());

        // An ErrorStatus about the missing encoder should be present
        boolean hasEncoderError = listener.getCopyOfStatusList().stream()
                .anyMatch(s -> s instanceof ErrorStatus &&
                        s.getMessage().contains("No encoder set"));
        assertTrue("An error status about missing encoder should be recorded", hasEncoderError);

        // Encoder.start() must NOT have been called
        Mockito.verify(encoder, Mockito.never()).start();
        // Encoder.setOutputStream must NOT have been called
        Mockito.verify(encoder, Mockito.never()).setOutputStream(Mockito.any(OutputStream.class));
    }
}
