package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractServerSocketAppender_getAddress_12_SBDTest {

    /**
     * Concrete implementation of {@link AbstractServerSocketAppender} used for testing.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        @Override
        public String getRemoteHost() {
            // Not relevant for this test
            return "localhost";
        }

        @Override
        public int getPort() {
            // Not relevant for this test
            return 0;
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op – we are not testing actual logging behaviour
        }
    }

    @Test
    public void testGetAddress() {
        // Arrange: create a concrete appender and set its protected address field
        TestAppender appender = new TestAppender();
        // The address field is protected in AbstractServerSocketAppender, therefore
        // it is directly accessible from this test class (same package).
        appender.address = "127.0.0.1:9999";

        // Act: retrieve the address via the public getter
        String result = appender.getAddress();

        // Assert: the getter must return exactly the value that was set
        assertEquals("127.0.0.1:9999", result);
    }
}
