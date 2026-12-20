package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import org.mockito.Mockito;
import java.io.ByteArrayOutputStream;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class OutputStreamAppender_subAppend_12_SBDTest {

    /**
     * Concrete subclass that exposes the protected {@code subAppend} method for testing.
     */
    private static class TestAppender extends OutputStreamAppender<Object> {
        void callSubAppend(Object event) {
            super.subAppend(event);
        }
    }

    @Test
    public void testSubAppend() throws Exception {
        // --------------------------------------------------------------------
        // 1. Verify that when the appender is NOT started, subAppend does nothing.
        // --------------------------------------------------------------------
        TestAppender appender = new TestAppender();

        // Provide a Context so that the appender has a non‑null StatusManager
        appender.setContext(new ContextBase());

        // mock encoder – it should never be invoked while the appender is stopped
        @SuppressWarnings("unchecked")
        Encoder<Object> mockEncoder = Mockito.mock(Encoder.class);
        appender.setEncoder(mockEncoder);

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        appender.setOutputStream(baos);

        Object notStartedEvent = new Object();
        appender.callSubAppend(notStartedEvent);

        // No interaction with the encoder and nothing written to the stream
        Mockito.verifyNoInteractions(mockEncoder);
        assertEquals(0, baos.size());

        // --------------------------------------------------------------------
        // 2. Start the appender and verify normal event processing.
        // --------------------------------------------------------------------
        appender.start();
        assertTrue(appender.isStarted());

        Object normalEvent = new Object();
        byte[] normalBytes = "normal".getBytes("UTF-8");
        Mockito.when(mockEncoder.encode(normalEvent)).thenReturn(normalBytes);

        appender.callSubAppend(normalEvent);

        // Encoder must have been called and the bytes must be written
        Mockito.verify(mockEncoder, Mockito.times(1)).encode(normalEvent);
        assertArrayEquals(normalBytes, baos.toByteArray());

        // --------------------------------------------------------------------
        // 3. Verify that a DeferredProcessingAware event triggers prepareForDeferredProcessing().
        // --------------------------------------------------------------------
        class DPAEvent implements DeferredProcessingAware {
            boolean prepared = false;
            @Override public void prepareForDeferredProcessing() { prepared = true; }
        }
        DPAEvent dpaEvent = new DPAEvent();
        byte[] dpaBytes = "dpa".getBytes("UTF-8");
        Mockito.when(mockEncoder.encode(dpaEvent)).thenReturn(dpaBytes);

        appender.callSubAppend(dpaEvent);

        // The event must have been prepared
        assertTrue("DeferredProcessingAware.prepareForDeferredProcessing() should be called", dpaEvent.prepared);
        // Encoder must have been called for the DPA event
        Mockito.verify(mockEncoder, Mockito.times(1)).encode(dpaEvent);
        // The output stream now contains the concatenation of the two writes
        byte[] expected = new byte[normalBytes.length + dpaBytes.length];
        System.arraycopy(normalBytes, 0, expected, 0, normalBytes.length);
        System.arraycopy(dpaBytes, 0, expected, normalBytes.length, dpaBytes.length);
        assertArrayEquals("Output stream should contain both writes", expected, baos.toByteArray());

        // --------------------------------------------------------------------
        // 4. Verify that an IOException from the underlying stream puts the appender
        //    into a non‑started state and records an ErrorStatus.
        // --------------------------------------------------------------------
        // Replace the output stream with a mock that throws IOException on write
        java.io.OutputStream failingStream = Mockito.mock(java.io.OutputStream.class);
        Mockito.doThrow(new java.io.IOException("boom")).when(failingStream)
                .write(Mockito.any(byte[].class), Mockito.anyInt(), Mockito.anyInt());

        appender.setOutputStream(failingStream);
        // Ensure the appender is still considered started before the failure
        assertTrue(appender.isStarted());

        Object failingEvent = new Object();
        byte[] failingBytes = "fail".getBytes("UTF-8");
        Mockito.when(mockEncoder.encode(failingEvent)).thenReturn(failingBytes);

        appender.callSubAppend(failingEvent);

        // After the IOException the appender must be stopped
        assertFalse("Appender should be stopped after an IOException", appender.isStarted());

        // The status manager should contain an ErrorStatus describing the failure
        assertNotNull("StatusManager must be present", appender.getStatusManager());
        assertThat("An ErrorStatus should have been added",
                appender.getStatusManager().getCopyOfStatusList(),
                hasItem(hasProperty("level", equalTo(ch.qos.logback.core.status.Status.ERROR))));
    }
}
