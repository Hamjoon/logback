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
import java.net.ServerSocket;

import static org.junit.Assert.*;

public class SSLServerSocketAppenderBase_start_2_SBTest {

    @Test
    public void testStart() throws Exception {
        // ----- Mocks for the SSL infrastructure -----
        SSLConfiguration mockSslConfig = Mockito.mock(SSLConfiguration.class);
        SSLContext mockSslContext = Mockito.mock(SSLContext.class);
        SSLParametersConfiguration mockParams = Mockito.mock(SSLParametersConfiguration.class);
        SSLServerSocketFactory mockFactory = Mockito.mock(SSLServerSocketFactory.class);
        Context mockContext = Mockito.mock(Context.class);

        // ----- Stubbing behaviour -----
        Mockito.when(mockSslConfig.createContext(Mockito.any()))
               .thenReturn(mockSslContext);
        Mockito.when(mockSslConfig.getParameters())
               .thenReturn(mockParams);
        Mockito.when(mockSslContext.getServerSocketFactory())
               .thenReturn(mockFactory);

        // ----- Concrete appender that returns our mocks -----
        SSLServerSocketAppenderBase appender = new SSLServerSocketAppenderBase() {
            @Override
            protected ServerSocket getPST() {
                // The abstract method required by AbstractServerSocketAppender.
                // For this test we do not need a real ServerSocket, so we return null.
                return null;
            }

            @Override
            public SSLConfiguration getSsl() {
                return mockSslConfig;
            }

            @Override
            public Context getContext() {
                return mockContext;
            }
        };

        // ----- Execute the method under test -----
        appender.start();

        // ----- Verify that the SSL parameters received the context -----
        Mockito.verify(mockParams).setContext(mockContext);

        // ----- Verify that a ConfigurableSSLServerSocketFactory was created and stored -----
        Field socketFactoryField = SSLServerSocketAppenderBase.class.getDeclaredField("socketFactory");
        socketFactoryField.setAccessible(true);
        Object socketFactory = socketFactoryField.get(appender);
        assertNotNull("socketFactory should not be null after start()", socketFactory);
        assertTrue("socketFactory should be an instance of ConfigurableSSLServerSocketFactory",
                socketFactory instanceof ConfigurableSSLServerSocketFactory);

        // ----- Verify that the appender is marked as started (super.start() was called) -----
        assertTrue("Appender should be started after start()", appender.isStarted());
    }
}
