package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.net.AbstractSocketAppender;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link AbstractServerSocketAppender#setClientQueueSize(int)}.
 */
public class AbstractServerSocketAppender_setClientQueueSize_15_SBDTest {

    /**
     * Simple concrete implementation of {@link AbstractServerSocketAppender}
     * that provides no‑op implementations of the abstract methods.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        @Override
        protected void startServer() {
            // no‑op
        }

        @Override
        protected void stopServer() {
            // no‑op
        }

        @Override
        public int getServerPort() {
            return 0;
        }

        @Override
        public String getRemoteHost() {
            return null;
        }

        @Override
        public int getRemotePort() {
            return 0;
        }

        @Override
        public void start() {
            super.start();
        }

        @Override
        public void stop() {
            super.stop();
        }

        @Override
        protected void append(Object eventObject) {
            // no‑op
        }

        @Override
        public void setPreSerializationTransformer(PreSerializationTransformer<Object> transformer) {
            // no‑op
        }

        @Override
        public PreSerializationTransformer<Object> getPreSerializationTransformer() {
            return null;
        }
    }

    @Test
    public void testSetClientQueueSize() throws Exception {
        // Arrange
        TestAppender appender = new TestAppender();
        int expectedSize = 57;

        // Act
        appender.setClientQueueSize(expectedSize);

        // Assert – use reflection to read the protected field
        Field field = AbstractServerSocketAppender.class.getDeclaredField("clientQueueSize");
        field.setAccessible(true);
        int actualSize = (int) field.get(appender);

        assertEquals("clientQueueSize should be set to the value passed to setClientQueueSize",
                expectedSize, actualSize);
    }
}
