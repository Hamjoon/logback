package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;

import static org.junit.Assert.*;

public class OutputStreamAppender_append_4_SBTest {

    /**
     * A minimal concrete subclass that records whether {@code subAppend} was invoked.
     */
    private static class TestAppender extends OutputStreamAppender<DeferredProcessingAware> {
        boolean subAppendCalled = false;

        @Override
        protected void subAppend(DeferredProcessingAware eventObject) {
            subAppendCalled = true;
        }
    }

    @Test
    public void testAppend() {
        // Arrange
        TestAppender appender = new TestAppender();
        DeferredProcessingAware event = Mockito.mock(DeferredProcessingAware.class);

        // The appender is *not* started yet – append must be a no‑op.
        appender.append(event);
        assertFalse("subAppend must not be called when the appender is not started", appender.subAppendCalled);

        // Prepare a working encoder and output stream so that start() succeeds.
        @SuppressWarnings("unchecked")
        Encoder<DeferredProcessingAware> encoder = (Encoder<DeferredProcessingAware>) Mockito.mock(Encoder.class);
        appender.setEncoder(encoder);
        appender.setOutputStream(new ByteArrayOutputStream());

        // Act – start the appender and invoke append again.
        appender.start();
        assertTrue("Appender should be started", appender.isStarted());

        appender.append(event);

        // Assert – subAppend must have been invoked this time.
        assertTrue("subAppend must be called when the appender is started", appender.subAppendCalled);
    }
}
