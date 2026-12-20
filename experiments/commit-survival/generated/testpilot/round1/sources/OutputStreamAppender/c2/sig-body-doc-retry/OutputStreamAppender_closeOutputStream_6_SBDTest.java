package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;
import org.mockito.InOrder;
import org.mockito.Mockito;

import java.io.OutputStream;
import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link OutputStreamAppender#closeOutputStream()}.
 */
public class OutputStreamAppender_closeOutputStream_6_SBDTest {

    /**
     * A concrete subclass that exposes the protected {@code closeOutputStream()} method.
     */
    private static class TestAppender extends OutputStreamAppender<DeferredProcessingAware> {
        void invokeCloseOutputStream() {
            closeOutputStream();
        }
    }

    /**
     * Utility to set a private field via reflection.
     */
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getSuperclass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    /**
     * Utility to read a private field via reflection.
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getSuperclass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    @Test
    public void testCloseOutputStream() throws Exception {
        // Arrange
        Encoder<DeferredProcessingAware> mockEncoder = Mockito.mock(Encoder.class);
        OutputStream mockOutputStream = Mockito.mock(OutputStream.class);

        TestAppender appender = new TestAppender();
        appender.setEncoder(mockEncoder);

        // set the private 'outputStream' field
        setPrivateField(appender, "outputStream", mockOutputStream);

        // Act
        appender.invokeCloseOutputStream();

        // Assert
        // Verify that outputStream.close() is called before encoder.close()
        InOrder inOrder = Mockito.inOrder(mockOutputStream, mockEncoder);
        inOrder.verify(mockOutputStream).close();
        inOrder.verify(mockEncoder).close();

        // The outputStream field should be cleared (set to null)
        Object afterClose = getPrivateField(appender, "outputStream");
        assertNull("outputStream should be set to null after close", afterClose);
    }
}
