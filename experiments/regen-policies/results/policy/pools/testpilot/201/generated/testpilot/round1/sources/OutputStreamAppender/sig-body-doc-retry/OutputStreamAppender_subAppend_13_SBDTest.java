package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class OutputStreamAppender_subAppend_13_SBDTest {

    @Test
    public void testSubAppend() throws Exception {
        /* -------------------------------------------------
         * Normal flow – appender started, event is processed,
         * encoder is invoked and bytes are written to the stream.
         * ------------------------------------------------- */
        OutputStreamAppender<DeferredProcessingAware> appender = new OutputStreamAppender<>();

        @SuppressWarnings("unchecked")
        Encoder<DeferredProcessingAware> encoder = Mockito.mock(Encoder.class);
        byte[] payload = "hello‑world".getBytes(StandardCharsets.UTF_8);
        Mockito.when(encoder.encode(Mockito.any())).thenReturn(payload);

        appender.setEncoder(encoder);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        appender.setOutputStream(baos);
        appender.start();

        DeferredProcessingAware event = Mockito.mock(DeferredProcessingAware.class);
        appender.subAppend(event);

        // verify that the event was prepared for deferred processing
        Mockito.verify(event).prepareForDeferredProcessing();
        // verify that the encoder was used
        Mockito.verify(encoder).encode(event);
        // verify that the bytes actually reached the output stream
        assertArrayEquals(payload, baos.toByteArray());

        /* -------------------------------------------------
         * Error flow – encoder works but the underlying
         * OutputStream throws an IOException.  The appender
         * must transition to a non‑started state and record an
         * ErrorStatus.
         * ------------------------------------------------- */
        OutputStreamAppender<DeferredProcessingAware> failingAppender = new OutputStreamAppender<>();

        @SuppressWarnings("unchecked")
        Encoder<DeferredProcessingAware> failingEncoder = Mockito.mock(Encoder.class);
        Mockito.when(failingEncoder.encode(Mockito.any())).thenReturn(payload);
        failingAppender.setEncoder(failingEncoder);

        OutputStream badOs = Mockito.mock(OutputStream.class);
        // make any write(byte[]) call throw IOException (covers both overloads)
        Mockito.doThrow(new IOException("boom"))
                .when(badOs).write(Mockito.any(byte[].class));
        // also stub the three‑argument overload just in case
        Mockito.doThrow(new IOException("boom"))
                .when(badOs).write(Mockito.any(byte[].class), Mockito.anyInt(), Mockito.anyInt());

        failingAppender.setOutputStream(badOs);
        failingAppender.start();

        DeferredProcessingAware badEvent = Mockito.mock(DeferredProcessingAware.class);
        failingAppender.subAppend(badEvent);

        // after an IOException the appender must be stopped
        assertFalse("Appender should be stopped after IO failure", failingAppender.isStarted());

        // an ErrorStatus must have been added to the status manager
        List<ch.qos.logback.core.status.Status> statuses = failingAppender.getStatusManager()
                .getCopyOfStatusList();
        assertThat("At least one ErrorStatus should be present",
                statuses, hasItem(instanceOf(ErrorStatus.class)));

        ErrorStatus errorStatus = (ErrorStatus) statuses.stream()
                .filter(s -> s instanceof ErrorStatus)
                .findFirst()
                .orElseThrow(() -> new AssertionError("Missing ErrorStatus"));
        assertThat(errorStatus.getMessage(), containsString("IO failure"));
    }
}
