package ch.qos.logback.core;

import ch.qos.logback.core.OutputStreamAppender;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import ch.qos.logback.core.rolling.LengthCounter;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.BasicContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.lang.reflect.Method;

/**
 * Tests the {@code encoderInit()} method of {@link OutputStreamAppender}.
 */
public class OutputStreamAppender_encoderInit_9_SBTest {

    @Test
    public void testEncoderInit() throws Exception {
        // -----------------------------------------------------------------
        // 1) Successful initialisation – header bytes are written to the stream
        // -----------------------------------------------------------------
        OutputStreamAppender<Object> appender = Mockito.spy(new OutputStreamAppender<>());
        appender.setName("TEST");
        appender.setContext(new BasicContext()); // provides a StatusManager

        // mock a working encoder
        @SuppressWarnings("unchecked")
        Encoder<Object> goodEncoder = (Encoder<Object>) Mockito.mock(Encoder.class);
        byte[] header = "HEADER".getBytes("UTF-8");
        Mockito.when(goodEncoder.headerBytes()).thenReturn(header);
        appender.setEncoder(goodEncoder);

        // use a real ByteArrayOutputStream to capture what is written
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        appender.setOutputStream(baos);

        // make the appender think it is started (start() would normally call encoderInit)
        appender.start();
        assertTrue(appender.isStarted());

        // invoke the protected method via reflection
        Method encoderInit = OutputStreamAppender.class.getDeclaredMethod("encoderInit");
        encoderInit.setAccessible(true);
        encoderInit.invoke(appender);

        // the header must have been written to the underlying stream
        assertArrayEquals("Header bytes should be written", header, baos.toByteArray());

        // -----------------------------------------------------------------
        // 2) Failure initialisation – encoder throws IOException
        // -----------------------------------------------------------------
        // mock a failing encoder
        @SuppressWarnings("unchecked")
        Encoder<Object> badEncoder = (Encoder<Object>) Mockito.mock(Encoder.class);
        Mockito.when(badEncoder.headerBytes()).thenThrow(new IOException("boom"));
        appender.setEncoder(badEncoder);

        // clear the stream for a clean second run
        baos.reset();

        // invoke encoderInit again – this time it should catch the exception
        encoderInit.invoke(appender);

        // after the exception the appender must be marked as not started
        assertFalse("Appender should be stopped after encoder failure", appender.isStarted());

        // an ErrorStatus must have been added to the status manager
        assertThat("Status manager should contain an ErrorStatus",
                appender.getStatusManager().getCopyOfStatusList(),
                Matchers.hasItem(Matchers.instanceOf(ErrorStatus.class)));

        // the message of the ErrorStatus must contain the expected text
        ErrorStatus errorStatus = (ErrorStatus) appender.getStatusManager()
                .getCopyOfStatusList()
                .stream()
                .filter(s -> s instanceof ErrorStatus)
                .findFirst()
                .orElse(null);
        assertNotNull("ErrorStatus should be present", errorStatus);
        assertThat(errorStatus.getMessage(),
                Matchers.containsString("Failed to initialize encoder for appender named [TEST]"));
    }
}
