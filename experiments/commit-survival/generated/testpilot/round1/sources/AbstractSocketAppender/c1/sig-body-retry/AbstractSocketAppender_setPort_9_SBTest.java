package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSocketAppender_setPort_9_SBTest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender}
     * required for testing the protected {@code port} field via its public
     * {@code setPort} and {@code getPort} methods.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op: we only need a concrete class to instantiate.
        }

        // AbstractSocketAppender defines an abstract method getPST().
        // For the purpose of this test a dummy implementation is sufficient.
        @Override
        protected String getPST() {
            return null; // dummy value – not used in the test
        }
    }

    @Test
    public void testSetPort() {
        TestSocketAppender appender = new TestSocketAppender();

        // default port should be 0 (as defined in AbstractSocketAppender)
        assertEquals("Default port should be 0 before any configuration", 0, appender.getPort());

        // set a valid port and verify the getter reflects the change
        int expectedPort = 12345;
        appender.setPort(expectedPort);
        assertEquals("Port should be updated by setPort()", expectedPort, appender.getPort());

        // set another value (including edge values) to ensure mutability
        int anotherPort = 0;
        appender.setPort(anotherPort);
        assertEquals("Port should be reset correctly", anotherPort, appender.getPort());
    }
}
