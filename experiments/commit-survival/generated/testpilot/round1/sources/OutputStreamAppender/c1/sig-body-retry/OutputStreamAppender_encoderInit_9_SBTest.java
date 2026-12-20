package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class OutputStreamAppender_encoderInit_9_SBTest {

    /**
     * A thin wrapper around {@link OutputStreamAppender} that exposes the
     * protected {@code encoderInit()} method, allows the test to manipulate the
     * {@code started} flag, and captures statuses added by the appender.
     */
    private static class TestableOutputStreamAppender<E> extends OutputStreamAppender<E> {
        private final List<Status> capturedStatuses = new ArrayList<>();

        /** expose the protected method for the test */
        void callEncoderInit() {
            super.encoderInit();
        }

        /** allow the test to set the started flag directly */
        void setStarted(boolean started) {
            // {@code started} is a protected field in {@link AppenderBase}
            this.started = started;
        }

        @Override
        public void addStatus(Status status) {
            capturedStatuses.add(status);
            super.addStatus(status);
        }

        List<Status> getCapturedStatuses() {
            return capturedStatuses;
        }
    }

    @Test
    public void testEncoderInit() throws Exception {
        // ---------- Normal flow: header is written ----------
        TestableOutputStreamAppender<Object> appender = new TestableOutputStreamAppender<>();
        appender.setName("normal-test");
        appender.setStarted(true); // simulate a started appender

        // mock encoder that returns a known header
        @SuppressWarnings("unchecked")
        Encoder<Object> encoder = (Encoder<Object>) Mockito.mock(Encoder.class);
        byte[] header = "log-header".getBytes("UTF-8");
        Mockito.when(encoder.headerBytes()).thenReturn(header);
        appender.setEncoder(encoder);

        // provide a real output stream
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        appender.setOutputStream(baos);

        // invoke the method under test
        appender.callEncoderInit();

        // verify that the header was written to the stream
        assertArrayEquals("Header bytes should be written to the output stream",
                header, baos.toByteArray());

        // the appender must stay started and no error status should be recorded
        assertTrue("Appender should remain started after successful init", appender.isStarted());
        assertTrue("No status should be added on success", appender.getCapturedStatuses().isEmpty());

        // ---------- Exceptional flow: encoder throws IOException ----------
        TestableOutputStreamAppender<Object> failingAppender = new TestableOutputStreamAppender<>();
        failingAppender.setName("exception-test");
        failingAppender.setStarted(true); // simulate a started appender

        @SuppressWarnings("unchecked")
        Encoder<Object> badEncoder = (Encoder<Object>) Mockito.mock(Encoder.class);
        Mockito.doThrow(new IOException("boom")).when(badEncoder).headerBytes();
        failingAppender.setEncoder(badEncoder);

        ByteArrayOutputStream failingBaos = new ByteArrayOutputStream();
        failingAppender.setOutputStream(failingBaos);

        // invoke the method under test – it should handle the exception internally
        failingAppender.callEncoderInit();

        // the appender must be stopped
        assertFalse("Appender should be stopped after encoder initialization failure",
                failingAppender.isStarted());

        // an ErrorStatus must have been added
        List<Status> statuses = failingAppender.getCapturedStatuses();
        assertEquals("Exactly one status should be recorded", 1, statuses.size());
        assertTrue("Recorded status should be an ErrorStatus",
                statuses.get(0) instanceof ErrorStatus);
        assertTrue("Error message should mention encoder initialization",
                statuses.get(0).getMessage().contains("Failed to initialize encoder"));
    }
}
