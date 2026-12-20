package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import javax.net.ServerSocketFactory;
import javax.net.ssl.SSLServerSocket;
import java.io.IOException;
import java.net.ServerSocket;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ConfigurableSSLServerSocketFactory_createServerSocket_3_SBDTest {

    @Test
    public void testCreateServerSocket() throws IOException {
        // arrange
        int port = 12345;

        // mock the delegate ServerSocketFactory
        ServerSocketFactory delegate = mock(ServerSocketFactory.class);
        // mock the SSLParametersConfiguration (the type used inside the factory)
        SSLParametersConfiguration parameters = mock(SSLParametersConfiguration.class);
        // mock the SSLServerSocket that the delegate will return
        SSLServerSocket sslSocket = mock(SSLServerSocket.class);

        // delegate.createServerSocket(port) should return our mocked SSLServerSocket
        when(delegate.createServerSocket(port)).thenReturn(sslSocket);

        // create the factory under test – note the constructor expects (SSLParametersConfiguration, ServerSocketFactory)
        ConfigurableSSLServerSocketFactory factory =
                new ConfigurableSSLServerSocketFactory(parameters, delegate);

        // act
        ServerSocket result = factory.createServerSocket(port);

        // assert that the returned socket is exactly the one produced by the delegate
        assertSame("Factory should return the delegate's SSLServerSocket", sslSocket, result);

        // capture the argument passed to parameters.configure(...)
        ArgumentCaptor<SSLConfigurableServerSocket> captor =
                ArgumentCaptor.forClass(SSLConfigurableServerSocket.class);
        verify(parameters, times(1)).configure(captor.capture());

        // the captured wrapper must contain the same underlying SSLServerSocket
        SSLConfigurableServerSocket wrapper = captor.getValue();
        assertNotNull("Wrapper passed to configure must not be null", wrapper);
        // SSLConfigurableServerSocket exposes the underlying socket via getServerSocket()
        assertSame("Wrapper must wrap the delegate's SSLServerSocket",
                sslSocket, wrapper.getServerSocket());

        // verify no other interactions
        verifyNoMoreInteractions(delegate, parameters, sslSocket);
    }
}
