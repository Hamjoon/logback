package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertTrue;

/**
 * Unit test for {@link AbstractSocketAppender#append(Object)}.
 */
public class AbstractSocketAppender_append_3_SDTest {

    /**
     * Concrete implementation of {@link AbstractSocketAppender} that writes to an in‑memory
     * {@link ByteArrayOutputStream} instead of a real socket.  The transformer is supplied
     * by the test so that we can verify the exact bytes that are written.
     */
    private static class TestAppender extends AbstractSocketAppender<String> {

        private final ByteArrayOutputStream baos = new ByteArrayOutputStream();
        private final PreSerializationTransformer<String> transformer;

        TestAppender(PreSerializationTransformer<String> transformer) {
            this.transformer = transformer;
        }

        // ---------------------------------------------------------------------
        // AbstractSocketAppender requires these two methods; they are never used
        // in the test.
        // ---------------------------------------------------------------------
        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        @Override
        public int getPort() {
            return 0;
        }

        // ---------------------------------------------------------------------
        // AbstractSocketAppender also declares an abstract getPST() method that
        // must return the PreSerializationTransformer used by the appender.
        // ---------------------------------------------------------------------
        @Override
        protected PreSerializationTransformer<String> getPST() {
            return transformer;
        }

        /**
         * Initialise the appender without opening a socket.  We set the output
         * stream manually and then mark the appender as started.
         */
        @Override
        public void start() {
            // use an in‑memory stream so we can inspect what was written
            setOutputStream(baos);
            // call AppenderBase.start() directly – this only flips the started flag.
            super.start();
        }

        byte[] getWrittenBytes() {
            return baos.toByteArray();
        }
    }

    @Test
    public void testAppend() {
        // --- arrange ---------------------------------------------------------
        final byte[] expectedBytes = "payload".getBytes();

        // mock a transformer that returns the expected byte array for any input
        @SuppressWarnings("unchecked")
        PreSerializationTransformer<String> mockTransformer =
                (PreSerializationTransformer<String>) Mockito.mock(PreSerializationTransformer.class);
        Mockito.when(mockTransformer.transform(Mockito.anyString())).thenReturn(expectedBytes);

        TestAppender appender = new TestAppender(mockTransformer);
        appender.start();                     // mark the appender as started
        assertTrue("Appender should be started", appender.isStarted());

        // --- act -------------------------------------------------------------
        String testEvent = "any-event";
        appender.append(testEvent);

        // --- assert ----------------------------------------------------------
        // verify that the transformer was invoked with the exact event
        Mockito.verify(mockTransformer).transform(testEvent);

        // verify that the bytes produced by the transformer were written to the stream
        assertArrayEquals(
                "The bytes written to the output stream must match the transformer output",
                expectedBytes,
                appender.getWrittenBytes()
        );
    }
}
