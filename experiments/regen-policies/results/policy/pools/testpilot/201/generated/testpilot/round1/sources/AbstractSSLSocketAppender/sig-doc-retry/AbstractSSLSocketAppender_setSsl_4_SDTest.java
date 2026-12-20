package ch.qos.logback.core.net;

import ch.qos.logback.core.net.AbstractSSLSocketAppender;
import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class AbstractSSLSocketAppender_setSsl_4_SDTest {

    @Test
    public void testSetSsl() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a concrete instance of the abstract class
        // -----------------------------------------------------------------
        DummyAppender appender = new DummyAppender();

        // initially both fields should be null
        assertNull(getField(appender, "ssl"));
        assertNull(getField(appender, "socketFactory"));

        // -----------------------------------------------------------------
        // Act – set a non‑null SSL configuration
        // -----------------------------------------------------------------
        SSLConfiguration mockConfig = Mockito.mock(SSLConfiguration.class);
        appender.setSsl(mockConfig);

        // -----------------------------------------------------------------
        // Assert – the internal fields reflect the supplied configuration
        // -----------------------------------------------------------------
        assertSame(mockConfig, getField(appender, "ssl"));

        Object factoryObj = getField(appender, "socketFactory");
        assertNotNull(factoryObj);
        assertTrue(factoryObj instanceof ConfigurableSSLSocketFactory);

        ConfigurableSSLSocketFactory factory = (ConfigurableSSLSocketFactory) factoryObj;
        // the factory should hold the same SSLConfiguration instance
        SSLConfiguration innerConfig = (SSLConfiguration) getField(factory, "sslConfiguration");
        assertSame(mockConfig, innerConfig);

        // -----------------------------------------------------------------
        // Act – clear the SSL configuration by passing null
        // -----------------------------------------------------------------
        appender.setSsl(null);

        // -----------------------------------------------------------------
        // Assert – both fields are cleared
        // -----------------------------------------------------------------
        assertNull(getField(appender, "ssl"));
        assertNull(getField(appender, "socketFactory"));
    }

    // -----------------------------------------------------------------
    // Helper: simple concrete subclass of AbstractSSLSocketAppender
    // -----------------------------------------------------------------
    private static class DummyAppender extends AbstractSSLSocketAppender<Object> {
        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        @Override
        public int getPort() {
            return 0;
        }

        @Override
        protected void append(Object eventObject) {
            // no‑op for testing
        }

        // -----------------------------------------------------------------
        // The abstract method introduced in AbstractSocketAppender (getPST)
        // -----------------------------------------------------------------
        @Override
        protected String getPST() {
            // The concrete implementation is not needed for this test,
            // so we simply return null.
            return null;
        }
    }

    // -----------------------------------------------------------------
    // Helper: reflective field accessor that walks the class hierarchy
    // -----------------------------------------------------------------
    private static Object getField(Object target, String name) throws Exception {
        Class<?> cls = target.getClass();
        while (cls != null) {
            try {
                Field f = cls.getDeclaredField(name);
                f.setAccessible(true);
                return f.get(target);
            } catch (NoSuchFieldException e) {
                cls = cls.getSuperclass();
            }
        }
        throw new NoSuchFieldException(name);
    }
}
