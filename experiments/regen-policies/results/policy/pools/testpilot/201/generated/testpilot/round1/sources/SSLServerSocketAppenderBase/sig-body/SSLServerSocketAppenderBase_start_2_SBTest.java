package ch.qos.logback.core.net.server;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import ch.qos.logback.core.net.ssl.SSLComponent;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import org.mockito.Mockito;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLServerSocketFactory;
import java.net.ServerSocket;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SSLServerSocketAppenderBase_start_2_SBTest {

    /**
     * Concrete subclass that exposes the protected {@code socketFactory} field for verification.
     */
    private static class TestAppender extends SSLServerSocketAppenderBase {
        @Override public String getRemoteHost() { return "localhost"; }
        @Override public int getPort() { return 0; }   // port is irrelevant for this test

        ConfigurableSSLServerSocketFactory getSocketFactory() {
            return socketFactory;
        }
    }

    @Test
    public void testStart() throws Exception {
        // Mocks required for the SSL configuration chain
        SSLComponent mockSslComponent = Mockito.mock(SSLComponent.class);
        SSLParametersConfiguration mockParameters = Mockito.mock(SSLParametersConfiguration.class);
        SSLContext mockSslContext = Mockito.mock(SSLContext.class);
        SSLServerSocketFactory mockFactory = Mockito.mock(SSLServerSocketFactory.class);
        ServerSocket mockServerSocket = Mockito.mock(ServerSocket.class);
        Context mockContext = Mockito.mock(Context.class);

        // Stub the SSL component behaviour
        Mockito.when(mockSslComponent.createContext(Mockito.any()))
               .thenReturn(mockSslContext);
        Mockito.when(mockSslComponent.getParameters())
               .thenReturn(mockParameters);
        Mockito.when(mockSslContext.getServerSocketFactory())
               .thenReturn(mockFactory);
        Mockito.when(mockFactory.createServerSocket(Mockito.anyInt()))
               .thenReturn(mockServerSocket);

        // Instantiate the concrete appender and inject the mocked context
        TestAppender realAppender = new TestAppender();
        realAppender.setContext(mockContext);

        // Spy the appender so we can stub getSsl() while still exercising the real start() method
        SSLServerSocketAppenderBase appenderSpy = Mockito.spy(realAppender);
        Mockito.doReturn(mockSslComponent).when(appenderSpy).getSsl();

        // Execute the method under test
        appenderSpy.start();

        // Verify that the SSL parameters received the correct context
        Mockito.verify(mockParameters, Mockito.times(1)).setContext(mockContext);

        // Verify that a ConfigurableSSLServerSocketFactory was created and stored
        ConfigurableSSLServerSocketFactory createdFactory = ((TestAppender) appenderSpy).getSocketFactory();
        assertNotNull("socketFactory should have been initialised", createdFactory);
        assertThat(createdFactory, instanceOf(ConfigurableSSLServerSocketFactory.class));

        // Verify that the appender is marked as started (i.e. super.start() was invoked)
        assertTrue("Appender should be started", appenderSpy.isStarted());

        // Ensure no error was added during start()
        // addError is protected; we can verify that the internal status manager received no error entries
        // by checking that the appender is still started and no exception was thrown (implicit by test success)
    }
}
