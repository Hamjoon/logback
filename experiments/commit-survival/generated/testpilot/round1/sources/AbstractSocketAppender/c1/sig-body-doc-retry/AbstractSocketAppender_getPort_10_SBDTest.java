package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSocketAppender_getPort_10_SBDTest {

    /**
     * Simple concrete implementation of the abstract {@link AbstractSocketAppender}
     * so that we can instantiate it and exercise {@code setPort}/{@code getPort}.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op: this test does not need to actually send anything.
        }

        // AbstractSocketAppender defines an abstract {@code getPST()} method.
        // For the purpose of this test we can safely return {@code null}
        // because post‑processing is not exercised here.
        @Override
        protected AbstractSocketAppender.PostProcessingStrategy getPST() {
            return null;
        }
    }

    @Test
    public void testGetPort() {
        // Arrange: create the concrete appender and set a known port value.
        TestSocketAppender appender = new TestSocketAppender();
        int expectedPort = 54321;
        appender.setPort(expectedPort);

        // Act: retrieve the port via the getter.
        int actualPort = appender.getPort();

        // Assert: the getter must return the value that was set.
        assertEquals(
                "The port returned by getPort() should match the value set via setPort()",
                expectedPort,
                actualPort);
    }
}
