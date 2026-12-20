package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.io.OutputStream;
import java.io.ByteArrayOutputStream;

/**
 * Tests the {@link OutputStreamAppender#start()} method.
 */
public class OutputStreamAppender_start_2_SDTest {

    @Test
    public void testStart() {
        // ------------------------------------------------------------
        // Arrange – create a mock Encoder and a real OutputStream
        // ------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Encoder<Object> encoder = (Encoder<Object>) Mockito.mock(Encoder.class);
        // Encoder.init(OutputStream) is called by start(); make it a no‑op
        Mockito.doNothing().when(encoder).init(Mockito.any(OutputStream.class));
        // Encoder.start() is also invoked; make it a no‑op
        Mockito.doNothing().when(encoder).start();

        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        // ------------------------------------------------------------
        // Act – configure the appender and invoke start()
        // ------------------------------------------------------------
        OutputStreamAppender<Object> appender = new OutputStreamAppender<>();
        appender.setName("TEST");
        appender.setEncoder(encoder);
        appender.setOutputStream(baos);
        appender.start();

        // ------------------------------------------------------------
        // Assert – the appender should be started, encoder.init called,
        // and no error status should be recorded.
        // ------------------------------------------------------------
        assertTrue("Appender should be started when encoder and outputStream are set", appender.isStarted());

        // Verify that the encoder was initialised with the exact stream we supplied
        Mockito.verify(encoder).init(Mockito.eq(baos));

        // The status manager should contain no error entries
        assertTrue("No error status should be present after successful start",
                appender.getStatusManager().getCopyOfStatusList().isEmpty());
    }
}
