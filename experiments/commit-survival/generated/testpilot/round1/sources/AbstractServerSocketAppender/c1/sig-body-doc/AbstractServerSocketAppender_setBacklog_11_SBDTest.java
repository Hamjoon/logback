package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.net.AbstractSocketAppender;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class AbstractServerSocketAppender_setBacklog_11_SBDTest {

    /**
     * Minimal concrete implementation of {@link AbstractServerSocketAppender}
     * that exposes the protected {@code backlog} field via a getter.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {
        @Override
        protected void startServer() {
            // no‑op for testing
        }

        @Override
        protected void stopServer() {
            // no‑op for testing
        }

        @Override
        protected void append(Object eventObject) {
            // no‑op for testing
        }

        /** Expose the protected backlog field for verification. */
        public int getBacklog() {
            return this.backlog;
        }
    }

    @Test
    public void testSetBacklog() {
        TestAppender appender = new TestAppender();

        // Choose a non‑default value to ensure the setter really changes the field.
        int expectedBacklog = 256;
        appender.setBacklog(expectedBacklog);

        // Verify that the internal backlog field was updated.
        assertEquals("setBacklog should store the supplied value in the backlog field",
                expectedBacklog, appender.getBacklog());
    }
}
