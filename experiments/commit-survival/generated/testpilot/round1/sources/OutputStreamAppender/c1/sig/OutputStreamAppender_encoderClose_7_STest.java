package ch.qos.logback.core;

import ch.qos.logback.core.OutputStreamAppender;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.status.ErrorStatus;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertTrue;

/**
 * Tests for {@link OutputStreamAppender#encoderClose()}.
 */
public class OutputStreamAppender_encoderClose_7_STest {

    @Test
    public void testEncoderClose() {
        // Create the appender and start it so that a StatusManager is available.
        OutputStreamAppender<Object> appender = new OutputStreamAppender<>();
        appender.start();

        // --------------------------------------------------------------------
        // 1) Normal case – encoder.close() should be invoked exactly once.
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Encoder<Object> goodEncoder = (Encoder<Object>) Mockito.mock(Encoder.class);
        appender.setEncoder(goodEncoder);

        // invoke the method under test
        appender.encoderClose();

        // verify that close() was called
        Mockito.verify(goodEncoder, Mockito.times(1)).close();

        // --------------------------------------------------------------------
        // 2) Exceptional case – encoder.close() throws; an ErrorStatus must be added.
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Encoder<Object> badEncoder = (Encoder<Object>) Mockito.mock(Encoder.class);
        RuntimeException simulatedException = new RuntimeException("simulated failure");
        Mockito.doThrow(simulatedException).when(badEncoder).close();

        // replace the encoder with the one that throws
        appender.setEncoder(badEncoder);

        // invoke again; this time it should catch the exception and record an error status
        appender.encoderClose();

        // Verify that an ErrorStatus with the expected message was added to the status manager.
        boolean errorStatusFound = appender.getStatusManager()
                .getCopyOfStatusList()
                .stream()
                .anyMatch(status ->
                        status instanceof ErrorStatus &&
                        status.getMessage() != null &&
                        status.getMessage().contains("Failed to close encoder.")
                );

        assertTrue("Expected an ErrorStatus to be recorded when encoder.close() throws", errorStatusFound);
    }
}
