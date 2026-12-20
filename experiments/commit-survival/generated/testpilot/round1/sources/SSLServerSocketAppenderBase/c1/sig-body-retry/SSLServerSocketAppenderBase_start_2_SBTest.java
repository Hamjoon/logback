package ch.qos.logback.core.net.server;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import org.mockito.Mockito;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLServerSocketFactory;
import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SSLServerSocketAppenderBase_start_2_SBTest {

    /**
     * Concrete subclass that allows us to inject mocks and capture error handling.
     */
    private static class TestAppender extends SSLServerSocketAppenderBase {

        // injected mock
        SSLConfiguration sslConfigurationMock;

        // capture error information
        String errorMessage;
        Throwable errorCause;

        @Override
        public SSLConfiguration getSsl() {
            return sslConfigurationMock;
        }

        // AbstractServerSocketAppender defines an abstract method getPST().
        // The exact semantics are not relevant for this test, so we return a dummy value.
        @Override
        protected int getPST() {
            return 0;
        }

        // ContextAware defines addError as a public method; we must keep the same visibility.
        @Override
        public void addError(String msg, Throwable ex) {
            this.errorMessage = msg;
            this.errorCause = ex;
        }
    }

    @Test
    public void testStart() throws Exception {
        // ----- Mocks ---------------------------------------------------------
        SSLConfiguration sslConfigMock = Mockito.mock(SSLConfiguration.class);
        SSLParametersConfiguration paramsMock = Mockito.mock(SSLParametersConfiguration.class);
        SSLContext sslContextMock = Mockito.mock(SSLContext.class);
        SSLServerSocketFactory serverSocketFactoryMock = Mockito.mock(SSLServerSocketFactory.class);
        Context logbackContextMock = Mockito.mock(Context.class);

        // ----- Stubbing -------------------------------------------------------
        Mockito.when(sslConfigMock.createContext(Mockito.any())).thenReturn(sslContextMock);
        Mockito.when(sslConfigMock.getParameters()).thenReturn(paramsMock);
        Mockito.when(sslContextMock.getServerSocketFactory()).thenReturn(serverSocketFactoryMock);

        // ----- Appender under test --------------------------------------------
        TestAppender appender = new TestAppender();
        appender.sslConfigurationMock = sslConfigMock;
        appender.setContext(logbackContextMock);

        // ----- Execute --------------------------------------------------------
        appender.start();

        // ----- Verify interactions --------------------------------------------
        // parameters must receive the appender's context
        Mockito.verify(paramsMock).setContext(logbackContextMock);
        // no error should have been recorded
        assertNull("addError should not have been called", appender.errorMessage);
        assertNull("addError should not have been called", appender.errorCause);

        // ----- Verify socketFactory creation -----------------------------------
        // socketFactory is a private field; obtain it via reflection
        Field socketFactoryField = SSLServerSocketAppenderBase.class.getDeclaredField("socketFactory");
        socketFactoryField.setAccessible(true);
        Object socketFactoryObj = socketFactoryField.get(appender);

        assertTrue("socketFactory should be set", socketFactoryObj instanceof ConfigurableSSLServerSocketFactory);
        ConfigurableSSLServerSocketFactory factory = (ConfigurableSSLServerSocketFactory) socketFactoryObj;

        // Use reflection to inspect the private fields of ConfigurableSSLServerSocketFactory
        Field paramsField = ConfigurableSSLServerSocketFactory.class.getDeclaredField("parameters");
        paramsField.setAccessible(true);
        Object actualParams = paramsField.get(factory);
        assertSame("ConfigurableSSLServerSocketFactory must hold the mocked parameters", paramsMock, actualParams);

        Field ssFactoryField = ConfigurableSSLServerSocketFactory.class.getDeclaredField("serverSocketFactory");
        ssFactoryField.setAccessible(true);
        Object actualSsFactory = ssFactoryField.get(factory);
        assertSame("ConfigurableSSLServerSocketFactory must hold the mocked ServerSocketFactory", serverSocketFactoryMock, actualSsFactory);

        // ----- Verify that the appender is started (super.start() was invoked) --
        assertTrue("Appender should be started after start()", appender.isStarted());
    }
}
