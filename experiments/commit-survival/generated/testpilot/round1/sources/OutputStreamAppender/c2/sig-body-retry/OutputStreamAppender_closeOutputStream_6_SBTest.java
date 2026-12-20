package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.nullValue;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.io.OutputStream;
import java.io.IOException;
import java.lang.reflect.Field;

/**
 * Tests the protected {@code closeOutputStream()} method of {@link OutputStreamAppender}.
 */
public class OutputStreamAppender_closeOutputStream_6_SBTest {

    /**
     * Concrete subclass that exposes the protected members needed for the test.
     */
    private static class TestableOutputStreamAppender<E> extends OutputStreamAppender<E> {
        // expose a public method that delegates to the protected method under test
        public void invokeCloseOutputStream() {
            super.closeOutputStream();
        }

        // setter for the protected {@code encoder} field
        public void setEncoder(Encoder<E> enc) {
            this.encoder = enc;
        }

        // use reflection to set the private {@code outputStream} field
        public void setOutputStream(OutputStream os) {
            try {
                Field f = OutputStreamAppender.class.getDeclaredField("outputStream");
                f.setAccessible(true);
                f.set(this, os);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        // use reflection to read the private {@code outputStream} field
        public OutputStream getOutputStream() {
            try {
                Field f = OutputStreamAppender.class.getDeclaredField("outputStream");
                f.setAccessible(true);
                return (OutputStream) f.get(this);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    @Test
    public void testCloseOutputStream() throws IOException {
        // create the testable appender
        TestableOutputStreamAppender<Object> appender = new TestableOutputStreamAppender<>();

        // mock encoder (no need to stub any method – we only need a non‑null reference)
        @SuppressWarnings("unchecked")
        Encoder<Object> mockEncoder = (Encoder<Object>) Mockito.mock(Encoder.class);
        appender.setEncoder(mockEncoder);

        // mock output stream and stub its close() method
        OutputStream mockOs = Mockito.mock(OutputStream.class);
        Mockito.doNothing().when(mockOs).close();

        // inject the mock output stream
        appender.setOutputStream(mockOs);

        // invoke the method under test
        appender.invokeCloseOutputStream();

        // verify that outputStream.close() was called
        Mockito.verify(mockOs, Mockito.times(1)).close();

        // after closing, the outputStream field must be cleared (null)
        assertThat(appender.getOutputStream(), nullValue());
    }
}
