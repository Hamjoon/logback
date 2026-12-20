package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import ch.qos.logback.core.status.ErrorStatus;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.*;

public class OutputStreamAppender_subAppend_13_SBTest {

    /**
     * A tiny concrete appender that exposes the protected {@code subAppend} method.
     */
    private static class TestAppender extends OutputStreamAppender<Object> {
        void callSubAppend(Object e) {
            subAppend(e);
        }
    }

    /**
     * Simple event that implements {@link DeferredProcessingAware} so we can verify that
     * {@code prepareForDeferredProcessing()} is invoked.
     */
    private static class TestEvent implements DeferredProcessingAware {
        boolean prepared = false;

        @Override
        public void prepareForDeferredProcessing() {
            prepared = true;
        }
    }

    @Test
    public void testSubAppend() throws Exception {
        // --------------------------------------------------------------
        // 1. Normal flow – appender started, event is DeferredProcessingAware,
        //    encoder returns a byte array, output stream receives it.
        // --------------------------------------------------------------
        TestAppender appender = new TestAppender();

        // mock encoder – returns a deterministic byte array
        @SuppressWarnings("unchecked")
        Encoder<Object> encoder = Mockito.mock(Encoder.class);
        Mockito.when(encoder.encode(Mockito.any()))
                .thenReturn("payload".getBytes());

        // real output stream to capture the bytes
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        appender.setEncoder(encoder);
        appender.setOutputStream(baos);
        appender.start();                     // puts the appender in the started state
        assertTrue("Appender should be started", appender.isStarted());

        TestEvent event = new TestEvent();
        appender.callSubAppend(event);

        // verify that the event was prepared for deferred processing
        assertTrue("Event should have been prepared", event.prepared);
        // verify that the encoder was used and the bytes were written
        assertArrayEquals("payload".getBytes(), baos.toByteArray());

        // --------------------------------------------------------------
        // 2. IOException handling – output stream throws, appender must
        //    transition to non‑started state and record an ErrorStatus.
        // --------------------------------------------------------------
        TestAppender failingAppender = new TestAppender();

        // reuse the same encoder (its behaviour is irrelevant for the failure case)
        failingAppender.setEncoder(encoder);

        // mock output stream that throws IOException on any write
        OutputStream badOs = Mockito.mock(OutputStream.class);
        Mockito.doThrow(new IOException("boom"))
                .when(badOs).write(Mockito.any(byte[].class), Mockito.anyInt(), Mockito.anyInt());

        failingAppender.setOutputStream(badOs);
        failingAppender.start();
        assertTrue("Failing appender should start successfully", failingAppender.isStarted());

        TestEvent badEvent = new TestEvent();
        failingAppender.callSubAppend(badEvent);

        // after the exception the appender must be stopped
        assertFalse("Appender must be stopped after IOException", failingAppender.isStarted());

        // an ErrorStatus with the expected message must have been added
        boolean hasErrorStatus = failingAppender.getStatusManager()
                .getCopyOfStatusList()
                .stream()
                .anyMatch(s -> s instanceof ErrorStatus && s.getMessage().contains("IO failure"));
        assertThat("An ErrorStatus describing the IO failure must be present", hasErrorStatus, is(true));
    }
}
