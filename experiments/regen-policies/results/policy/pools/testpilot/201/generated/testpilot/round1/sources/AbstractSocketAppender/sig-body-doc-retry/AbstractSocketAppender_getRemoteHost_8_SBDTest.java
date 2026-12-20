package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.OutputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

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

        @Override
        protected OutputStream getPST() throws IOException {
            // Return a dummy output stream; it is never used in this test.
            return new ByteArrayOutputStream();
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
