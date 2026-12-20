package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSocketAppender_getPort_10_SBDTest {

    /**
     * Simple concrete subclass of {@link AbstractSocketAppender} that
     * provides a no‑op implementation of the abstract {@code append} method.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op: we only need the object to be instantiable for the test.
        }
    }

    @Test
    public void testGetPort() {
        TestSocketAppender appender = new TestSocketAppender();

        // Choose an arbitrary, non‑default port value.
        int expectedPort = 12345;
        appender.setPort(expectedPort);

        // Verify that getPort returns the value that was set.
        assertEquals("The port returned by getPort() should match the value set via setPort()", 
                     expectedPort, appender.getPort());
    }
}
