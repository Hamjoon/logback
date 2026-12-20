package ch.qos.logback.core;

import ch.qos.logback.core.OutputStreamAppender;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.OutputStream;
import java.lang.reflect.Field;

import static org.junit.Assert.assertSame;

/**
 * Tests for {@link OutputStreamAppender#setOutputStream(OutputStream)}.
 */
public class OutputStreamAppender_setOutputStream_8_STest {

    @Test
    public void testSetOutputStream() throws Exception {
        // Arrange: create an appender instance and a mock OutputStream
        OutputStreamAppender<DeferredProcessingAware> appender = new OutputStreamAppender<>();
        OutputStream mockStream = Mockito.mock(OutputStream.class);

        // Act: set the mock stream on the appender
        appender.setOutputStream(mockStream);

        // Assert: the private field 'outputStream' must now reference the mock stream
        Field outputStreamField = OutputStreamAppender.class.getDeclaredField("outputStream");
        outputStreamField.setAccessible(true);
        Object actualStream = outputStreamField.get(appender);
        assertSame("The outputStream field should be set to the provided stream",
                mockStream, actualStream);
    }
}
