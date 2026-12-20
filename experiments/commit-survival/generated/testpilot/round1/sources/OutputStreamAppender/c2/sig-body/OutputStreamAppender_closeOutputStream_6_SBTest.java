package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.nullValue;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.io.OutputStream;
import java.io.IOException;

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

        // setters for the protected fields
        public void setEncoder(Encoder<E> enc) {
            this.encoder = enc;
        }

        public void setOutputStream(OutputStream os) {
            this.outputStream = os;
        }

        // getter to verify the field is cleared
        public OutputStream getOutputStream() {
            return this.outputStream;
        }
    }

    @Test
    public void testCloseOutputStream() throws IOException {
        // create the testable appender
        TestableOutputStreamAppender<Object> appender = new TestableOutputStreamAppender<>();

        // mock encoder and stub its close() method
        @SuppressWarnings("unchecked")
        Encoder<Object> mockEncoder = (Encoder<Object>) Mockito.mock(Encoder.class);
        Mockito.doNothing().when(mockEncoder).close();

        // mock output stream and stub its close() method
        OutputStream mockOs = Mockito.mock(OutputStream.class);
        Mockito.doNothing().when(mockOs).close();

        // inject mocks into the appender
        appender.setEncoder(mockEncoder);
        appender.setOutputStream(mockOs);

        // invoke the method under test
        appender.invokeCloseOutputStream();

        // verify that encoder.close() was called
        Mockito.verify(mockEncoder, Mockito.times(1)).close();

        // verify that outputStream.close() was called
        Mockito.verify(mockOs, Mockito.times(1)).close();

        // after closing, the outputStream field must be cleared (null)
        assertThat(appender.getOutputStream(), nullValue());
    }
}
