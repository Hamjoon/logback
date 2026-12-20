package ch.qos.logback.core.net.server;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import ch.qos.logback.core.net.ssl.SSLComponent;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.Test;
import org.mockito.Mockito;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLServerSocketFactory;
import java.lang.reflect.Field;
import java.net.ServerSocket;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SSLServerSocketAppenderBase_start_2_SBDTest {

    /**
     * Concrete subclass that allows us to inject mocks and observe error handling.
     */
    private static class TestAppender extends SSLServerSocketAppenderBase {
        // injected mock
        SSLComponent sslComponent;

        // capture error handling
        boolean errorAdded = false;
        String errorMessage = null;
        Throwable errorThrowable = null;

        @Override
        public SSLComponent getSsl() {
            return sslComponent;
        }

        @Override
        public void addError(String msg, Throwable ex) {
            errorAdded = true;
            errorMessage = msg;
            errorThrowable = ex;
        }

        // ServerSocketAppenderBase expects a remote host; not used in this test.
        @Override
        protected String getRemoteHost() {
            return null;
        }

        // AbstractServerSocketAppender declares this abstract method.
        @Override
        protected PatternLayoutBase getPST() {
            return null;
        }
    }

    @Test
    public void testStart() throws Exception {
        // ----- Mocks ---------------------------------------------------------
        SSLComponent mockSslComponent = Mockito.mock(SSLComponent.class);
        SSLContext mockSslContext = Mockito.mock(SSLContext.class);
        SSLParametersConfiguration mockParameters = Mockito.mock(SSLParametersConfiguration.class);
        SSLServerSocketFactory mockUnderlyingFactory = Mockito.mock(SSLServerSocketFactory.class);
        ServerSocket mockServerSocket = Mockito.mock(ServerSocket.class);
        Context mockContext = Mockito.mock(Context.class);

        // ----- Stubbing -------------------------------------------------------
        Mockito.when(mockSslComponent.createContext(Mockito.any(Context.class)))
                .thenReturn(mockSslContext);
        Mockito.when(mockSslComponent.getParameters())
                .thenReturn(mockParameters);
        Mockito.when(mockSslContext.getServerSocketFactory())
                .thenReturn(mockUnderlyingFactory);
        Mockito.when(mockUnderlyingFactory.createServerSocket(Mockito.anyInt()))
                .thenReturn(mockServerSocket);

        // ----- Appender under test --------------------------------------------
        TestAppender appender = new TestAppender();
        appender.sslComponent = mockSslComponent;
        appender.setContext(mockContext);
        appender.setPort(12345); // a valid port so super.start() will try to create a socket

        // ----- Exercise -------------------------------------------------------
        appender.start();

        // ----- Verify socketFactory creation ----------------------------------
        Field sfField = SSLServerSocketAppenderBase.class.getDeclaredField("socketFactory");
        sfField.setAccessible(true);
        Object socketFactoryObj = sfField.get(appender);
        assertNotNull("socketFactory should have been created", socketFactoryObj);
        assertTrue("socketFactory should be a ConfigurableSSLServerSocketFactory",
                socketFactoryObj instanceof ConfigurableSSLServerSocketFactory);

        // ----- Verify parameters interaction -----------------------------------
        Mockito.verify(mockParameters, Mockito.times(1)).setContext(mockContext);

        // ----- Verify underlying factory was used ---------------------------
        Mockito.verify(mockUnderlyingFactory, Mockito.times(1))
                .createServerSocket(12345);

        // ----- Verify no error was added ---------------------------------------
        assertFalse("addError should not have been called", appender.errorAdded);
    }
}
