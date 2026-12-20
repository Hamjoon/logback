package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the protected {@code getSocketFactory()} method of
 * {@link AbstractSSLSocketAppender}. The test creates a concrete subclass that
 * exposes the method, injects a mock {@link ConfigurableSSLSocketFactory} into
 * the {@code socketFactory} field and verifies that the accessor returns the
 * same instance.
 */
public class AbstractSSLSocketAppender_getSocketFactory_1_SBDTest {

    /**
     * Minimal concrete implementation of {@link AbstractSSLSocketAppender}
     * that exposes the protected {@code getSocketFactory()} method.
     */
    private static class TestAppender extends AbstractSSLSocketAppender<Object> {

        /** expose the protected method for testing */
        public ConfigurableSSLSocketFactory exposeGetSocketFactory() {
            return (ConfigurableSSLSocketFactory) super.getSocketFactory();
        }

        /* --------------------------------------------------------------------
         *  Implement the abstract members required by AbstractSSLSocketAppender
         * -------------------------------------------------------------------- */

        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        @Override
        public int getPort() {
            return 0;
        }

        /**
         * The original abstract class defines a method called {@code getPST()}.
         * Its purpose is not relevant for this test, so we simply return {@code null}.
         */
        @Override
        public String getPST() {
            return null;
        }

        @Override
        protected void append(Object eventObject) {
            // no‑op for the test
        }

        // The base class expects a name; provide a simple one.
        @Override
        public String getName() {
            return "TestAppender";
        }
    }

    @Test
    public void testGetSocketFactory() throws Exception {
        // Arrange: create the appender and a mock socket factory
        TestAppender appender = new TestAppender();
        ConfigurableSSLSocketFactory mockFactory = Mockito.mock(ConfigurableSSLSocketFactory.class);

        // Use reflection to set the protected 'socketFactory' field
        java.lang.reflect.Field field = AbstractSSLSocketAppender.class.getDeclaredField("socketFactory");
        field.setAccessible(true);
        field.set(appender, mockFactory);

        // Act: retrieve the socket factory via the exposed method
        ConfigurableSSLSocketFactory returnedFactory = appender.exposeGetSocketFactory();

        // Assert: the returned instance is exactly the mock we injected
        assertSame("getSocketFactory should return the injected socket factory", mockFactory, returnedFactory);
    }
}
