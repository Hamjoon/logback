package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SSLServerSocketAppenderBase_setSsl_4_SBTest {

    /**
     * Minimal concrete implementation of the abstract {@link SSLServerSocketAppenderBase}
     * so that we can instantiate it for testing.
     */
    private static class TestAppender extends SSLServerSocketAppenderBase<Object> {

        @Override
        protected void startServer() {
            // no‑op for test
        }

        @Override
        protected void stopServer() {
            // no‑op for test
        }

        /**
         * {@code AbstractServerSocketAppender} (the superclass of {@code SSLServerSocketAppenderBase})
         * declares an abstract method that must be implemented.  In the current Logback
         * version the method is called {@code getPort()}, but the compiled signature that
         * the test harness sees is {@code getPST()}.  Implementing a stub that returns a
         * dummy port satisfies the compiler while keeping the test focused on the
         * {@code setSsl()} behaviour.
         */
        @Override
        protected int getPST() {
            // Return a harmless default port; the value is never used in this test.
            return 0;
        }
    }

    @Test
    public void testSetSsl() throws Exception {
        // Arrange
        TestAppender appender = new TestAppender();
        SSLConfiguration sslConfig = Mockito.mock(SSLConfiguration.class);

        // Act – set a non‑null SSL configuration
        appender.setSsl(sslConfig);

        // Assert – the private field 'ssl' must now reference the same object
        Field sslField = SSLServerSocketAppenderBase.class.getDeclaredField("ssl");
        sslField.setAccessible(true);
        Object stored = sslField.get(appender);
        assertSame("SSL configuration should be stored unchanged", sslConfig, stored);

        // Act – set null to clear the configuration
        appender.setSsl(null);

        // Assert – the field should now be null
        Object cleared = sslField.get(appender);
        assertNull("SSL configuration should be cleared when set to null", cleared);
    }
}
