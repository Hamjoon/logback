package ch.qos.logback.core.net;

import ch.qos.logback.core.net.AbstractSSLSocketAppender;
import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.SocketFactory;

import static org.junit.Assert.*;

public class AbstractSSLSocketAppender_getSocketFactory_1_STest {

    @Test
    public void testGetSocketFactory() throws Exception {
        // concrete subclass of the abstract appender
        TestAppender appender = new TestAppender();

        // prepare SSL configuration objects
        SSLConfiguration sslConfig = new SSLConfiguration();
        SSLParametersConfiguration paramsConfig = new SSLParametersConfiguration();

        // inject the configurations (public setters exist in the real class)
        appender.setSslConfiguration(sslConfig);
        appender.setSslParametersConfiguration(paramsConfig);

        // call the protected getSocketFactory() via reflection
        Method getSocketFactory = AbstractSSLSocketAppender.class
                .getDeclaredMethod("getSocketFactory");
        getSocketFactory.setAccessible(true);
        SocketFactory factory = (SocketFactory) getSocketFactory.invoke(appender);

        // basic sanity checks
        assertNotNull("SocketFactory must not be null", factory);
        assertTrue("Factory should be a ConfigurableSSLSocketFactory",
                factory instanceof ConfigurableSSLSocketFactory);

        // verify that the factory was built with the exact configuration objects we supplied
        Field sslConfField = ConfigurableSSLSocketFactory.class
                .getDeclaredField("sslConfiguration");
        sslConfField.setAccessible(true);
        SSLConfiguration internalSslConf = (SSLConfiguration) sslConfField.get(factory);
        assertSame("SSLConfiguration should be the one set on the appender",
                sslConfig, internalSslConf);

        Field paramsField = ConfigurableSSLSocketFactory.class
                .getDeclaredField("sslParametersConfiguration");
        paramsField.setAccessible(true);
        SSLParametersConfiguration internalParams = (SSLParametersConfiguration) paramsField.get(factory);
        assertSame("SSLParametersConfiguration should be the one set on the appender",
                paramsConfig, internalParams);
    }

    /**
     * Minimal concrete implementation of the abstract class so that we can
     * instantiate it for the test. The {@code append} method is a no‑op because
     * the test only exercises {@code getSocketFactory()}.
     */
    private static class TestAppender extends AbstractSSLSocketAppender<Object> {
        @Override
        protected void append(Object eventObject) {
            // no‑op
        }
    }
}
