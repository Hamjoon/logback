package ch.qos.logback.core.net.server;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import org.mockito.Mockito;

import javax.net.ServerSocketFactory;
import javax.net.ssl.SSLContext;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.*;

public class SSLServerSocketAppenderBase_start_2_SBDTest {

    /**
     * A concrete subclass that lets us inject a mocked {@link SSLConfiguration},
     * capture error messages and expose the private {@code socketFactory} field.
     */
    private static class TestAppender extends SSLServerSocketAppenderBase {
        private final SSLConfiguration sslConfig;
        private final List<String> errors = new ArrayList<>();

        TestAppender(SSLConfiguration sslConfig) {
            this.sslConfig = sslConfig;
        }

        @Override
        public SSLConfiguration getSsl() {
            return sslConfig;
        }

        @Override
        public int getPST() {               // abstract method from AbstractServerSocketAppender
            return 0;                       // value is irrelevant for this test
        }

        @Override
        public void addError(String msg, Throwable ex) {   // must be public to satisfy ContextAware
            errors.add(msg);
        }

        List<String> getErrorMessages() {
            return errors;
        }

        /** Retrieves the private {@code socketFactory} field via reflection. */
        Object getSocketFactory() {
            try {
                Field f = SSLServerSocketAppenderBase.class.getDeclaredField("socketFactory");
                f.setAccessible(true);
                return f.get(this);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    @Test
    public void testStart() throws Exception {
        // ----- Mocks ---------------------------------------------------------
        SSLConfiguration mockSslConfig = mock(SSLConfiguration.class);
        SSLContext mockSslContext = mock(SSLContext.class);
        SSLParametersConfiguration mockParams = mock(SSLParametersConfiguration.class);
        ServerSocketFactory mockServerSocketFactory = mock(ServerSocketFactory.class);
        Context mockContext = mock(Context.class);

        // ----- Stubbing -------------------------------------------------------
        when(mockSslConfig.createContext(any())).thenReturn(mockSslContext);
        when(mockSslConfig.getParameters()).thenReturn(mockParams);
        when(mockSslContext.getServerSocketFactory()).thenReturn(mockServerSocketFactory);

        // ----- Appender under test -------------------------------------------
        TestAppender appender = new TestAppender(mockSslConfig);
        appender.setContext(mockContext);

        // ----- Exercise -------------------------------------------------------
        appender.start();

        // ----- Verify ---------------------------------------------------------
        // No error should have been recorded
        assertTrue("No errors should be added", appender.getErrorMessages().isEmpty());

        // The socketFactory field must be a ConfigurableSSLServerSocketFactory
        assertThat(appender.getSocketFactory(),
                instanceOf(ConfigurableSSLServerSocketFactory.class));

        // SSLParametersConfiguration#setContext must have been called with the appender's context
        verify(mockParams, times(1)).setContext(mockContext);

        // SSLConfiguration#createContext must have been called with the appender itself
        verify(mockSslConfig, times(1)).createContext(appender);
    }
}
