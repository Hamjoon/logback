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

        // -----------------------------------------------------------------
        // Abstract methods that must be implemented
        // -----------------------------------------------------------------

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

        /**
         * In the version of Logback used for the kata the class declares an
         * additional abstract method {@code getPST()}.  The concrete test
         * implementation simply returns {@code null}.
         */
        @Override
        protected String getPST() {
            return null;
        }

        // -----------------------------------------------------------------
        // Optional overrides – not required for the test but kept for
        // completeness.  They are *not* annotated with {@code @Override}
        // because the corresponding methods in the super‑type are either
        // concrete or final.
        // -----------------------------------------------------------------

        public void start() {
            // no‑op
        }

        public void stop() {
            // no‑op
        }

        protected void append(Object eventObject) {
            // no‑op
        }

        protected void postProcess(Object eventObject) {
            // no‑op
        }

        protected void preProcess(Object eventObject) {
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
        assertEquals(
                "The port returned by getPort() should match the value set via setPort()",
                expectedPort,
                appender.getPort()
        );
    }
}
