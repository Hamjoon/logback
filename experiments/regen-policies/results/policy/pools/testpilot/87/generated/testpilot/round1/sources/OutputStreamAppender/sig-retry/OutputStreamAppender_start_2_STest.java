package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import ch.qos.logback.core.status.StatusManager;   // corrected import
import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@code start()} method of {@link OutputStreamAppender}.
 */
public class OutputStreamAppender_start_2_STest {

    @Test
    public void testStart() {
        // Create a concrete instance of the abstract OutputStreamAppender
        OutputStreamAppender<DeferredProcessingAware> appender = new OutputStreamAppender<DeferredProcessingAware>() {
            @Override
            protected void append(DeferredProcessingAware eventObject) {
                // no‑op for the test
            }
        };

        // Mock the Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        appender.setContext(mockContext);

        // Mock an Encoder and inject it into the appender
        @SuppressWarnings("unchecked")
        Encoder<DeferredProcessingAware> mockEncoder = (Encoder<DeferredProcessingAware>) Mockito.mock(Encoder.class);
        appender.setEncoder(mockEncoder);

        // Invoke start()
        appender.start();

        // Verify that the encoder was started
        Mockito.verify(mockEncoder, Mockito.times(1)).start();

        // Verify that the appender reports itself as started
        assertTrue("Appender should be started after successful start()", appender.isStarted());

        // Verify that no error status was added to the StatusManager
        Mockito.verify(mockStatusManager, Mockito.never()).add(Mockito.any());
    }
}
