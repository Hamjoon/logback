package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

import static org.junit.Assert.*;

public class OutputStreamAppender_subAppend_12_SBDTest {

    /** Simple event that records whether deferred processing was prepared. */
    static class DummyEvent implements DeferredProcessingAware {
        boolean prepared = false;

        @Override
        public void prepareForDeferredProcessing() {
            prepared = true;
        }
    }

    /** Appender that records whether writeOut was invoked. */
    static class RecordingAppender extends OutputStreamAppender<Object> {
        boolean writeOutCalled = false;

        @Override
        protected void writeOut(Object event) throws IOException {
            writeOutCalled = true;
        }
    }

    /** Appender whose writeOut always throws an IOException. */
    static class FailingAppender extends OutputStreamAppender<Object> {
        @Override
        protected void writeOut(Object event) throws IOException {
            throw new IOException("boom");
        }
    }

    @Test
    public void testSubAppend() {
        // --------------------------------------------------------------------
        // 1. Successful subAppend – verifies start‑check, deferred processing and
        //    that writeOut is invoked.
        // --------------------------------------------------------------------
        RecordingAppender appender = new RecordingAppender();

        // mock encoder – encode returns empty byte array (no real I/O needed)
        @SuppressWarnings("unchecked")
        Encoder<Object> mockEncoder = (Encoder<Object>) Mockito.mock(Encoder.class);
        Mockito.when(mockEncoder.encode(Mockito.any())).thenReturn(new byte[0]);

        appender.setEncoder(mockEncoder);
        appender.setOutputStream(new ByteArrayOutputStream());
        appender.start();                                   // start returns void
        assertTrue("Appender should be started", appender.isStarted());

        DummyEvent event = new DummyEvent();
        appender.subAppend(event);

        assertTrue("DeferredProcessingAware.prepareForDeferredProcessing should be called",
                event.prepared);
        assertTrue("writeOut should have been called for a started appender", appender.writeOutCalled);
        assertTrue("Appender must remain started after successful write", appender.isStarted());

        // --------------------------------------------------------------------
        // 2. IOException handling – writeOut throws, appender must stop and log
        //    an ErrorStatus.
        // --------------------------------------------------------------------
        FailingAppender failingAppender = new FailingAppender();
        failingAppender.setEncoder(mockEncoder);
        failingAppender.setOutputStream(new ByteArrayOutputStream());
        failingAppender.start();                            // start returns void
        assertTrue("FailingAppender should be started", failingAppender.isStarted());

        // reuse the same event (its prepared flag is already true, that's fine)
        failingAppender.subAppend(event);

        assertFalse("Appender must be stopped after IOException", failingAppender.isStarted());

        StatusManager sm = failingAppender.getStatusManager();
        List<Status> statusList = sm.getCopyOfStatusList();

        boolean foundError = false;
        for (Status s : statusList) {
            if (s instanceof ErrorStatus && s.getMessage().contains("IO failure in appender")) {
                foundError = true;
                break;
            }
        }
        assertTrue("An ErrorStatus with the expected message must be added", foundError);
    }
}
