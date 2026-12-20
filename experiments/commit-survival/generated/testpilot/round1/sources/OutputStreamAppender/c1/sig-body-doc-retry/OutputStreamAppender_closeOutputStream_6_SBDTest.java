package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import org.junit.Test;
import org.mockito.InOrder;
import org.mockito.Mockito;

import java.io.OutputStream;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class OutputStreamAppender_closeOutputStream_6_SBDTest {

    /**
     * A minimal concrete subclass that exposes the protected {@code closeOutputStream()}
     * method for testing.
     */
    private static class TestAppender extends OutputStreamAppender<Object> {
        @Override public void start() {}
        @Override public void stop() {}

        /** expose the protected method */
        void publicCloseOutputStream() {
            super.closeOutputStream();
        }
    }

    @Test
    public void testCloseOutputStream() throws Exception {
        // ----- arrange -------------------------------------------------------
        // mock the underlying OutputStream
        OutputStream mockOut = Mockito.mock(OutputStream.class);
        // mock the Encoder – we only need to verify that its stop() method is called
        @SuppressWarnings("unchecked")
        Encoder<Object> mockEncoder = (Encoder<Object>) Mockito.mock(Encoder.class);
        // Encoder's stop() is a void method; we just let Mockito handle it
        Mockito.doNothing().when(mockEncoder).stop();

        // create the appender and inject the mocks
        TestAppender appender = new TestAppender();
        appender.setEncoder(mockEncoder);
        appender.setOutputStream(mockOut);

        // ----- act -----------------------------------------------------------
        appender.publicCloseOutputStream();

        // ----- assert --------------------------------------------------------
        // verify that encoder.stop() is invoked before outputStream.close()
        InOrder inOrder = Mockito.inOrder(mockEncoder, mockOut);
        inOrder.verify(mockEncoder).stop();
        inOrder.verify(mockOut).close();

        // verify that the internal outputStream reference has been cleared (set to null)
        Field osField = OutputStreamAppender.class.getDeclaredField("outputStream");
        osField.setAccessible(true);
        assertNull("outputStream should be null after closeOutputStream()", osField.get(appender));
    }
}
