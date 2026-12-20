package ch.qos.logback.core.net;

import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class AbstractSSLSocketAppender_start_2_SDTest {

    @Test
    public void testStart() throws Exception {
        // Arrange – create mocks for the SSL configuration objects
        SSLConfiguration mockSslConfig = Mockito.mock(SSLConfiguration.class);
        SSLParametersConfiguration mockSslParams = Mockito.mock(SSLParametersConfiguration.class);

        // Create a concrete instance of the abstract appender
        TestAppender appender = new TestAppender();

        // Inject the mocked SSL configuration
        appender.setSsl(mockSslConfig);
        appender.setSslParameters(mockSslParams);

        // Act – start the appender
        appender.start();

        // Assert – the appender should be started
        assertTrue("Appender should be started after start()", appender.isStarted());

        // The socket factory must have been created
        ConfigurableSSLSocketFactory factory = appender.getSocketFactoryField();
        assertNotNull("SocketFactory should be created when SSL config is supplied", factory);

        // Verify that the factory holds the same SSL configuration objects we supplied
        assertSame("Factory must contain the supplied SSLConfiguration",
                mockSslConfig, getPrivateField(factory, "sslConfiguration"));
        assertSame("Factory must contain the supplied SSLParametersConfiguration",
                mockSslParams, getPrivateField(factory, "sslParametersConfiguration"));
    }

    /** Helper to read a private field via reflection. */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    /** Minimal concrete implementation of AbstractSSLSocketAppender for testing. */
    private static class TestAppender extends AbstractSSLSocketAppender<Object> {

        @Override
        protected String getRemoteHost() {
            // Not used by start(), but required by the abstract contract
            return "localhost";
        }

        @Override
        protected int getPort() {
            // Not used by start(), but required by the abstract contract
            return 0;
        }

        @Override
        protected OutputStream getOutputStream() {
            // Provide a dummy output stream; start() never writes to it
            return new ByteArrayOutputStream();
        }

        /** Expose the protected socketFactory field for assertions. */
        ConfigurableSSLSocketFactory getSocketFactoryField() {
            return this.socketFactory;
        }
    }
}
