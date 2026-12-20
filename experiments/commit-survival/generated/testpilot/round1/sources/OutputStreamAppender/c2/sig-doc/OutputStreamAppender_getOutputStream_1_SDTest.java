package ch.qos.logback.core;

import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import ch.qos.logback.core.LayoutBase;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;

import static org.junit.Assert.*;

public class OutputStreamAppender_getOutputStream_1_SDTest {

    @Test
    public void testGetOutputStream() {
        // Create the appender instance
        OutputStreamAppender<DeferredProcessingAware> appender = new OutputStreamAppender<>();

        // By default no output stream is configured
        assertNull("OutputStream should be null before configuration", appender.getOutputStream());

        // Attach a concrete OutputStream
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        appender.setOutputStream(baos);

        // The getter must return the exact instance that was set (even before start)
        assertSame("Getter should return the stream that was set", baos, appender.getOutputStream());

        // Provide a minimal encoder so that the appender can be started
        LayoutWrappingEncoder<DeferredProcessingAware> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(new LayoutBase<DeferredProcessingAware>() {
            @Override
            public String doLayout(DeferredProcessingAware event) {
                return "";
            }
        });
        encoder.setContext(appender.getContext());
        appender.setEncoder(encoder);

        // Start the appender – this should not change the output stream reference
        appender.start();
        assertTrue("Appender should be started", appender.isStarted());
        assertSame("Getter should still return the same stream after start", baos, appender.getOutputStream());

        // Clean up
        appender.stop();
        assertFalse("Appender should be stopped", appender.isStarted());
    }
}
