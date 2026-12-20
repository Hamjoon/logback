package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

/**
 * Tests for {@link OutputStreamAppender#subAppend(Object)}.
 */
public class OutputStreamAppender_subAppend_12_SBTest {

    /** Simple event that records whether deferred processing was prepared. */
    static class DummyEvent implements DeferredProcessingAware {
        boolean prepared = false;

        @Override
        public void prepareForDeferredProcessing() {
            prepared = true;
        }
    }

    /** Appender that records if {@code writeOut} was invoked. */
    static class TestAppender extends OutputStreamAppender<Object> {
        boolean writeOutCalled = false;

        @Override
        protected void writeOut(Object event) throws IOException {
            writeOutCalled = true;
            // mimic normal behaviour: encode and write to the output stream
            Encoder<Object> enc = getEncoder();
            if (enc != null) {
                byte[] bytes = enc.encode(event);
                if (bytes != null) {
                    getOutputStream().write(bytes);
                }
            }
        }

        /** Expose the protected {@code subAppend}. */
        void callSubAppend(Object event) {
            subAppend(event);
        }
    }

    /** Appender whose {@code writeOut} always throws an {@link IOException}. */
    static class ThrowingAppender extends OutputStreamAppender<Object> {
        final IOException toThrow = new IOException("simulated I/O failure");
        ErrorStatus capturedStatus = null;

        @Override
        protected void writeOut(Object event) throws IOException {
            throw toThrow;
        }

        @Override
        public void addStatus(Status status) {
            if (status instanceof ErrorStatus) {
                capturedStatus = (ErrorStatus) status;
            }
            super.addStatus(status);
        }

        void callSubAppend(Object event) {
            subAppend(event);
        }
    }

    @Test
    public void testSubAppend() throws Exception {
        // -------------------------------------------------
        // 1. Appender not started – nothing should happen.
        // -------------------------------------------------
        TestAppender notStarted = new TestAppender();
        notStarted.setEncoder(Mockito.mock(Encoder.class));
        notStarted.setOutputStream(new ByteArrayOutputStream());

        DummyEvent evNotStarted = new DummyEvent();
        notStarted.callSubAppend(evNotStarted);

        assertFalse("writeOut must not be called when appender is not started",
                notStarted.writeOutCalled);
        assertFalse("prepareForDeferredProcessing must not be called when not started",
                evNotStarted.prepared);

        // -------------------------------------------------
        // 2. Started appender with a DeferredProcessingAware event.
        // -------------------------------------------------
        TestAppender started = new TestAppender();
        Encoder<Object> mockEncoder = Mockito.mock(Encoder.class);
        Mockito.when(mockEncoder.encode(Mockito.any())).thenReturn(new byte[0]);
        started.setEncoder(mockEncoder);
        started.setOutputStream(new ByteArrayOutputStream());
        started.start();

        DummyEvent evStarted = new DummyEvent();
        started.callSubAppend(evStarted);

        assertTrue("prepareForDeferredProcessing should be invoked", evStarted.prepared);
        assertTrue("writeOut should be invoked", started.writeOutCalled);
        assertTrue("Appender must stay started after successful write", started.isStarted());

        // -------------------------------------------------
        // 3. IOException during write – appender should stop and record an ErrorStatus.
        // -------------------------------------------------
        ThrowingAppender failing = new ThrowingAppender();
        Encoder<Object> mockEncoder2 = Mockito.mock(Encoder.class);
        Mockito.when(mockEncoder2.encode(Mockito.any())).thenReturn(new byte[0]);
        failing.setEncoder(mockEncoder2);
        failing.setOutputStream(new ByteArrayOutputStream());
        failing.start();

        DummyEvent evFail = new DummyEvent();
        failing.callSubAppend(evFail);

        assertFalse("Appender must be stopped after IOException", failing.isStarted());
        assertNotNull("ErrorStatus should be captured", failing.capturedStatus);
        assertThat("ErrorStatus message should mention I/O failure",
                failing.capturedStatus.getMessage(), containsString("IO failure"));
    }
}
