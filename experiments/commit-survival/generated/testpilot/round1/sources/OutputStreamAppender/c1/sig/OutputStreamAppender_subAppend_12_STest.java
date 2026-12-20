package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.encoder.EncoderBase;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class OutputStreamAppender_subAppend_12_STest {

    @Test
    public void testSubAppend() throws Exception {
        // ---------- Successful encoding path ----------
        // Prepare a real encoder that writes a known byte sequence.
        EncoderBase<DeferredProcessingAware> encoder = new EncoderBase<DeferredProcessingAware>() {
            @Override
            public void doEncode(DeferredProcessingAware event) throws IOException {
                // write a deterministic payload
                outputStream.write("hello".getBytes());
            }

            @Override
            public void close() throws IOException {
                // no‑op
            }

            @Override
            public void start() {
                // no‑op
            }
        };

        // Prepare the appender
        OutputStreamAppender<DeferredProcessingAware> appender = new OutputStreamAppender<>();
        appender.setName("TEST_APPENDER");
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        appender.setOutputStream(baos);
        appender.setEncoder(encoder);
        appender.start();

        // Dummy event
        DeferredProcessingAware event = Mockito.mock(DeferredProcessingAware.class);

        // Invoke the protected subAppend via reflection
        Method subAppend = OutputStreamAppender.class.getDeclaredMethod("subAppend", Object.class);
        subAppend.setAccessible(true);
        subAppend.invoke(appender, event);

        // Verify that the encoder wrote the expected bytes
        assertArrayEquals("hello".getBytes(), baos.toByteArray());

        // ---------- Error path when encoder is missing ----------
        OutputStreamAppender<DeferredProcessingAware> badAppender = new OutputStreamAppender<>();
        badAppender.setName("BAD_APPENDER");
        badAppender.setOutputStream(new ByteArrayOutputStream()); // output stream is present
        // Do NOT set an encoder

        // Force the appender into the started state (normally start() would refuse to start)
        Field startedField = OutputStreamAppender.class.getSuperclass().getDeclaredField("started");
        startedField.setAccessible(true);
        startedField.set(badAppender, true);

        // Invoke subAppend again – this time encoder is null
        subAppend.invoke(badAppender, event);

        // Retrieve the status list and look for an ErrorStatus about the missing encoder
        List<Status> statusList = badAppender.getStatusManager().getCopyOfStatusList();
        assertThat("At least one status should be present", statusList, is(not(empty())));

        // There should be an ErrorStatus whose message mentions the missing encoder
        boolean foundEncoderError = statusList.stream()
                .anyMatch(s -> s instanceof ErrorStatus && s.getMessage().contains("Encoder not set"));
        assertTrue("Expected an ErrorStatus about missing encoder", foundEncoderError);
    }
}
