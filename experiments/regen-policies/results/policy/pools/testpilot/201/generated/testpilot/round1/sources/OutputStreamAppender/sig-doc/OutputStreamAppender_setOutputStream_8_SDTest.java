package ch.qos.logback.core;

import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.OutputStream;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class OutputStreamAppender_setOutputStream_8_SDTest {

    @Test
    public void testSetOutputStream() throws Exception {
        // Create an appender that exposes the protected outputStream field via a getter
        OutputStreamAppender<DeferredProcessingAware> appender = new OutputStreamAppender<DeferredProcessingAware>() {
            public OutputStream getOutputStream() {
                return this.outputStream;
            }
        };

        // Mock the OutputStream that will be injected
        OutputStream mockOs = Mockito.mock(OutputStream.class);

        // Prepare a LayoutWrappingEncoder and give it a dummy Layout
        LayoutWrappingEncoder<DeferredProcessingAware> encoder = new LayoutWrappingEncoder<>();
        @SuppressWarnings("unchecked")
        ch.qos.logback.core.Layout<DeferredProcessingAware> mockLayout = Mockito.mock(ch.qos.logback.core.Layout.class);
        encoder.setLayout(mockLayout);

        // Attach the encoder to the appender
        appender.setEncoder(encoder);

        // Invoke the method under test
        appender.setOutputStream(mockOs);

        // Verify that the appender's internal outputStream field was set
        assertSame("Appender should hold the supplied OutputStream", mockOs, appender.getOutputStream());

        // Verify that the encoder received the same OutputStream (via reflection, as there is no public getter)
        Field encoderOsField = LayoutWrappingEncoder.class.getDeclaredField("outputStream");
        encoderOsField.setAccessible(true);
        Object encoderOs = encoderOsField.get(encoder);
        assertSame("Encoder should receive the same OutputStream as the appender", mockOs, encoderOs);
    }
}
