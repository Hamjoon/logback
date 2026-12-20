package ch.qos.logback.core.net.server;

import ch.qos.logback.core.encoder.PatternLayoutEncoder;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SSLServerSocketAppenderBase_setSsl_4_SBDTest {

    /**
     * Minimal concrete implementation of {@link SSLServerSocketAppenderBase}
     * required to instantiate the abstract class for testing.
     */
    private static class TestAppender extends SSLServerSocketAppenderBase<Object> {

        @Override
        protected ConfigurableSSLServerSocketFactory getServerSocketFactory() {
            // Not needed for this test
            return null;
        }

        @Override
        protected String getRemoteHost(Object event) {
            // Not needed for this test
            return null;
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op – we are only testing the SSL setter
        }

        @Override
        protected PatternLayoutEncoder getPST() {
            // Not needed for this test
            return null;
        }
    }

    @Test
    public void testSetSsl() throws Exception {
        // Arrange: create a concrete appender and a mock SSLConfiguration
        TestAppender appender = new TestAppender();
        SSLConfiguration mockSsl = Mockito.mock(SSLConfiguration.class);

        // Use reflection to access the private 'ssl' field
        Field sslField = SSLServerSocketAppenderBase.class.getDeclaredField("ssl");
        sslField.setAccessible(true);

        // Pre‑condition: the field should be null before calling setSsl
        assertNull("SSL field should be null before setSsl()", sslField.get(appender));

        // Act: set the SSL configuration
        appender.setSsl(mockSsl);

        // Assert: the private field now holds the exact instance we passed
        Object fieldValue = sslField.get(appender);
        assertSame("SSL field should reference the SSLConfiguration passed to setSsl()", mockSsl, fieldValue);
    }
}
