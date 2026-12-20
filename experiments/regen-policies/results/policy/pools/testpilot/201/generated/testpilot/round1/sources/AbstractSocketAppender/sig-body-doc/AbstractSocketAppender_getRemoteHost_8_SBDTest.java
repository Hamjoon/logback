package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSocketAppender_getRemoteHost_8_SBDTest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender}
     * required for instantiating the abstract class in the test.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op: this test does not need to process events.
        }
    }

    @Test
    public void testGetRemoteHost() {
        // Arrange
        TestSocketAppender appender = new TestSocketAppender();
        String expectedHost = "example.com";

        // Act
        appender.setRemoteHost(expectedHost);
        String actualHost = appender.getRemoteHost();

        // Assert
        assertEquals("The getter should return the value set via the setter",
                     expectedHost, actualHost);
    }
}
