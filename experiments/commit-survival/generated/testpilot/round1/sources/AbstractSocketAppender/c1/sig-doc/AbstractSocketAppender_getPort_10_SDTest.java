package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.IOException;

/**
 * Tests for {@link AbstractSocketAppender#getPort()}.
 */
public class AbstractSocketAppender_getPort_10_SDTest {

    /**
     * Simple concrete implementation of {@link AbstractSocketAppender}
     * that provides no‑op implementations of the abstract methods.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }

        @Override
        protected void append(Object eventObject) {
            // no‑op
        }

        @Override
        protected void postProcess(Object eventObject) {
            // no‑op
        }

        @Override
        protected void preProcess(Object eventObject) {
            // no‑op
        }

        @Override
        protected void connect() throws IOException {
            // no‑op
        }

        @Override
        protected void closeOutputStream() {
            // no‑op
        }

        @Override
        protected void writeOut(Object eventObject) {
            // no‑op
        }
    }

    @Test
    public void testGetPort() {
        TestSocketAppender appender = new TestSocketAppender();

        // Choose an arbitrary, non‑default port number.
        int expectedPort = 54321;
        appender.setPort(expectedPort);

        // Verify that the getter returns the value that was set.
        assertEquals("The port returned by getPort() should match the value set via setPort()", 
                     expectedPort, appender.getPort());
    }
}
