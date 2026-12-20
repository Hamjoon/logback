package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class SSLServerSocketAppenderBase_setSsl_4_SBTest {

    @Test
    public void testSetSsl() throws Exception {
        // Arrange: create a mock SSLConfiguration and a concrete appender instance
        SSLConfiguration mockSsl = Mockito.mock(SSLConfiguration.class);
        TestAppender appender = new TestAppender();

        // Pre‑condition: the ssl field should be null before setSsl is called
        assertNull(getSslField(appender));

        // Act: invoke the method under test
        appender.setSsl(mockSsl);

        // Assert: the private ssl field now holds the exact instance we passed
        SSLConfiguration actual = getSslField(appender);
        assertSame("The ssl field should reference the supplied SSLConfiguration", mockSsl, actual);
    }

    // Helper to read the private 'ssl' field via reflection
    private SSLConfiguration getSslField(SSLServerSocketAppenderBase<?> appender) throws Exception {
        java.lang.reflect.Field f = SSLServerSocketAppenderBase.class.getDeclaredField("ssl");
        f.setAccessible(true);
        return (SSLConfiguration) f.get(appender);
    }

    // Minimal concrete subclass required to instantiate the abstract base class
    private static class TestAppender extends SSLServerSocketAppenderBase<Object> {

        @Override
        protected void startServer() throws Exception {
            // No‑op for testing
        }

        @Override
        protected void stopServer() throws Exception {
            // No‑op for testing
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op for testing
        }

        // AbstractServerSocketAppender defines this abstract method; a simple stub is sufficient for the test.
        @Override
        protected ProtocolServerThread getPST() {
            return null;
        }
    }
}
