package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import ch.qos.logback.core.status.ErrorStatus;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class OutputStreamAppender_start_2_STest {

    @Test
    public void testStart() {
        // -------------------------------------------------
        // Scenario 1: encoder is set – appender should start
        // -------------------------------------------------
        OutputStreamAppender<DeferredProcessingAware> appenderWithEncoder =
                new OutputStreamAppender<DeferredProcessingAware>() {
                    @Override
                    public OutputStream getOutputStream() {
                        return new ByteArrayOutputStream();
                    }
                };

        @SuppressWarnings("unchecked")
        Encoder<DeferredProcessingAware> mockEncoder = Mockito.mock(Encoder.class);
        // encoder is not started yet
        Mockito.when(mockEncoder.isStarted()).thenReturn(false);

        appenderWithEncoder.setEncoder(mockEncoder);
        appenderWithEncoder.start();

        // encoder.start() must be invoked
        Mockito.verify(mockEncoder, Mockito.times(1)).start();
        // appender must be marked as started
        assertTrue(appenderWithEncoder.isStarted());

        // -------------------------------------------------
        // Scenario 2: encoder is missing – appender must NOT start
        // -------------------------------------------------
        OutputStreamAppender<DeferredProcessingAware> appenderWithoutEncoder =
                new OutputStreamAppender<DeferredProcessingAware>() {
                    @Override
                    public OutputStream getOutputStream() {
                        return new ByteArrayOutputStream();
                    }
                };

        // No encoder is set here
        appenderWithoutEncoder.start();

        // appender must remain stopped
        assertFalse(appenderWithoutEncoder.isStarted());

        // an ErrorStatus should have been added to the status manager
        assertThat(appenderWithoutEncoder.getStatusManager().getCopyOfStatusList(),
                hasItem(instanceOf(ErrorStatus.class)));
    }
}
