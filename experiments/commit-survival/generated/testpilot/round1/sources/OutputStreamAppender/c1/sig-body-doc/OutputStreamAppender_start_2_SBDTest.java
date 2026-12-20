package ch.qos.logback.core;

import ch.qos.logback.core.OutputStreamAppender;
import ch.qos.logback.core.encoder.Encoder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.io.ByteArrayOutputStream;

/**
 * Tests for {@link OutputStreamAppender#start()}.
 */
public class OutputStreamAppender_start_2_SBDTest {

    @Test
    public void testStart() {
        // -------------------------------------------------
        // 1. Encoder not set – appender must NOT start
        // -------------------------------------------------
        OutputStreamAppender<Object> appenderNoEncoder = new OutputStreamAppender<>();
        appenderNoEncoder.setName("noEncoder");
        appenderNoEncoder.setOutputStream(new ByteArrayOutputStream());
        appenderNoEncoder.start();
        assertFalse("Appender should not be started when encoder is missing",
                appenderNoEncoder.isStarted());

        // -------------------------------------------------
        // 2. OutputStream not set – appender must NOT start
        // -------------------------------------------------
        OutputStreamAppender<Object> appenderNoStream = new OutputStreamAppender<>();
        appenderNoStream.setName("noStream");
        @SuppressWarnings("unchecked")
        Encoder<Object> mockEncoder = (Encoder<Object>) Mockito.mock(Encoder.class);
        appenderNoStream.setEncoder(mockEncoder);
        appenderNoStream.start();
        assertFalse("Appender should not be started when output stream is missing",
                appenderNoStream.isStarted());

        // -------------------------------------------------
        // 3. Both encoder and output stream set – appender must start
        // -------------------------------------------------
        OutputStreamAppender<Object> appenderReady = new OutputStreamAppender<>();
        appenderReady.setName("ready");
        @SuppressWarnings("unchecked")
        Encoder<Object> mockEncoder2 = (Encoder<Object>) Mockito.mock(Encoder.class);
        appenderReady.setEncoder(mockEncoder2);
        appenderReady.setOutputStream(new ByteArrayOutputStream());
        appenderReady.start();
        assertTrue("Appender should be started when both encoder and output stream are set",
                appenderReady.isStarted());
    }
}
