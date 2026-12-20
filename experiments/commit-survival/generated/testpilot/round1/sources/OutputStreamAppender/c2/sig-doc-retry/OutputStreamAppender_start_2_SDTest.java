package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.io.OutputStream;
import java.io.ByteArrayOutputStream;

/**
 * Tests the {@link OutputStreamAppender#start()} method.
 *
 * The {@link Encoder} interface in the version of Logback used for this
 * project does not declare an {@code init(OutputStream)} method.  The test
 * therefore only verifies that the encoder is started and that the appender
 * reports a successful start without any error status entries.
 */
public class OutputStreamAppender_start_2_SDTest {

    @Test
    public void testStart() {
        // ------------------------------------------------------------
        // Arrange – create a mock Encoder and a real OutputStream
        // ------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Encoder<Object> encoder = (Encoder<Object>) Mockito.mock(Encoder.class);
        // Encoder.start() is invoked by OutputStreamAppender.start(); make it a no‑op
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
        // Assert – the appender should be started, encoder.start called,
        // and no error status should be recorded.
        // ------------------------------------------------------------
        assertTrue("Appender should be started when encoder and outputStream are set",
                appender.isStarted());

        // Verify that the encoder was started
        Mockito.verify(encoder).start();

        // The status manager should contain no error entries
        assertTrue("No error status should be present after successful start",
                appender.getStatusManager().getCopyOfStatusList().isEmpty());
    }
}
