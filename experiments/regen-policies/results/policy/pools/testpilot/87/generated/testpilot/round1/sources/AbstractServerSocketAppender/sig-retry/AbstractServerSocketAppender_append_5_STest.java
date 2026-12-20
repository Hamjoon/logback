package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.AbstractSocketAppender;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.OutputStream;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AbstractServerSocketAppender_append_5_STest {

    /**
     * Concrete subclass that exposes the protected members of {@link AbstractServerSocketAppender}
     * so that they can be injected with test doubles.
     */
    private static class TestAppender extends AbstractServerSocketAppender<String> {

        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        @Override
        public int getPort() {
            return 0;
        }

        /* The current version of {@link AbstractServerSocketAppender} declares
         * {@code getPST()} as an abstract method, therefore we must implement it. */
        @Override
        public PreSerializationTransformer<String> getPST() {
            return this.pst;
        }

        /** Allows the test to inject a mock {@link PreSerializationTransformer}. */
        public void setPST(PreSerializationTransformer<String> pst) {
            this.pst = pst;
        }

        /** Allows the test to inject a mock {@link OutputStream}. */
        public void setOutputStream(OutputStream os) {
            this.outputStream = os;
        }
    }

    @Test
    public void testAppend() throws Exception {
        // ----- Arrange -------------------------------------------------------
        TestAppender appender = new TestAppender();

        // Mock transformer that converts a String into a known byte array
        @SuppressWarnings("unchecked")
        PreSerializationTransformer<String> transformer = Mockito.mock(PreSerializationTransformer.class);
        final byte[] transformed = "payload".getBytes("UTF-8");
        Mockito.when(transformer.transform("test-event")).thenReturn(transformed);

        // Mock OutputStream that will capture the write call
        OutputStream mockOs = Mockito.mock(OutputStream.class);

        // Inject mocks into the appender
        appender.setPST(transformer);
        appender.setOutputStream(mockOs);

        // ----- Act -----------------------------------------------------------
        appender.append("test-event");

        // ----- Assert --------------------------------------------------------
        // Verify that the transformer was invoked with the original event
        Mockito.verify(transformer, Mockito.times(1)).transform("test-event");

        // Verify that the transformed bytes were written to the output stream
        Mockito.verify(mockOs, Mockito.times(1)).write(transformed);

        // The appender may flush after writing; verify that flush (if any) was called
        Mockito.verify(mockOs, Mockito.atMost(1)).flush();
    }
}
