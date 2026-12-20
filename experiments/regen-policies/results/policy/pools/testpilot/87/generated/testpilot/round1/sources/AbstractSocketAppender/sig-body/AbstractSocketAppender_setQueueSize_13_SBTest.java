package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import java.lang.reflect.Field;
import java.net.InetAddress;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSocketAppender_setQueueSize_13_SBTest {

    /**
     * Verifies that {@link AbstractSocketAppender#setQueueSize(int)} correctly
     * updates the internal {@code queueSize} field.
     */
    @Test
    public void testSetQueueSize() throws Exception {
        // Arrange: create a concrete instance of the abstract class
        TestAppender appender = new TestAppender();

        // Act: set a specific queue size
        int expectedQueueSize = 256;
        appender.setQueueSize(expectedQueueSize);

        // Assert: the private field "queueSize" now holds the expected value
        Field queueSizeField = AbstractSocketAppender.class.getDeclaredField("queueSize");
        queueSizeField.setAccessible(true);
        int actualQueueSize = (int) queueSizeField.get(appender);
        assertEquals("queueSize should be updated by setQueueSize()", expectedQueueSize, actualQueueSize);
    }

    /**
     * Minimal concrete subclass of {@link AbstractSocketAppender} required for testing.
     * All abstract methods are stubbed with harmless defaults because the test
     * focuses solely on the {@code setQueueSize} behaviour.
     */
    private static class TestAppender extends AbstractSocketAppender<Object> {

        @Override
        public String getRemoteHost() {
            return null;
        }

        @Override
        public int getPort() {
            return 0;
        }

        @Override
        public InetAddress getRemoteAddress() {
            return null;
        }

        @Override
        public int getRemotePort() {
            return 0;
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op: not needed for this test
        }

        @Override
        public void start() {
            // No‑op: not needed for this test
        }

        @Override
        public void stop() {
            // No‑op: not needed for this test
        }

        @Override
        public void setEncoder(ch.qos.logback.core.encoder.Encoder<Object> encoder) {
            // No‑op: not needed for this test
        }

        @Override
        public void setLayout(ch.qos.logback.core.LayoutBase<Object> layout) {
            // No‑op: not needed for this test
        }

        @Override
        public void setPreSerializationTransformer(PreSerializationTransformer<Object> pst) {
            // No‑op: not needed for this test
        }

        @Override
        public void setConnectionSource(ch.qos.logback.core.net.ConnectionSource connectionSource) {
            // No‑op: not needed for this test
        }

        @Override
        public void setRetryDelay(Duration retryDelay) {
            // No‑op: not needed for this test
        }

        @Override
        public void setIncludeCallerData(boolean includeCallerData) {
            // No‑op: not needed for this test
        }

        @Override
        public void setShutdownHookEnabled(boolean shutdownHookEnabled) {
            // No‑op: not needed for this test
        }

        @Override
        public void setCloseOnError(boolean closeOnError) {
            // No‑op: not needed for this test
        }

        @Override
        public void setQueueSize(int queueSize) {
            super.setQueueSize(queueSize);
        }

        @Override
        public void setMaxFlushTime(Duration maxFlushTime) {
            // No‑op: not needed for this test
        }

        @Override
        public void setImmediateFlush(boolean immediateFlush) {
            // No‑op: not needed for this test
        }

        @Override
        public void setSocketFactory(ch.qos.logback.core.net.SocketFactory socketFactory) {
            // No‑op: not needed for this test
        }

        @Override
        public void setRemoteHost(String remoteHost) {
            // No‑op: not needed for this test
        }

        @Override
        public void setPort(int port) {
            // No‑op: not needed for this test
        }

        @Override
        public void setRemoteAddress(InetAddress remoteAddress) {
            // No‑op: not needed for this test
        }

        @Override
        public void setRemotePort(int remotePort) {
            // No‑op: not needed for this test
        }
    }
}
