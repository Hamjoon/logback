package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import org.mockito.ArgumentCaptor;

import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;
import java.net.ServerSocket;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ConfigurableSSLServerSocketFactory_createServerSocket_3_SBDTest {

    @Test
    public void testCreateServerSocket() throws Exception {
        // Arrange – mock the delegate SSLServerSocketFactory and the SSLParametersConfiguration
        SSLServerSocketFactory delegate = mock(SSLServerSocketFactory.class);
        SSLParametersConfiguration parameters = mock(SSLParametersConfiguration.class);
        SSLServerSocket mockedSocket = mock(SSLServerSocket.class);

        // The delegate must return an SSLServerSocket when asked to create one
        when(delegate.createServerSocket(anyInt())).thenReturn(mockedSocket);

        // Build the factory under test with the mocks
        ConfigurableSSLServerSocketFactory factory =
                new ConfigurableSSLServerSocketFactory(parameters, delegate);

        int testPort = 12345;

        // Act – invoke the method under test
        ServerSocket result = factory.createServerSocket(testPort);

        // Assert – the returned socket is the one supplied by the delegate
        assertSame("Factory should return the socket produced by the delegate", mockedSocket, result);

        // Verify that the delegate was called with the correct port
        verify(delegate, times(1)).createServerSocket(eq(testPort));

        // Verify that the SSLParametersConfiguration.configure method was invoked with a wrapper
        ArgumentCaptor<SSLConfigurableServerSocket> captor = ArgumentCaptor.forClass(SSLConfigurableServerSocket.class);
        verify(parameters, times(1)).configure(captor.capture());

        // The wrapper should contain the same underlying SSLServerSocket
        SSLConfigurableServerSocket wrapper = captor.getValue();
        assertNotNull("Wrapper passed to configure must not be null", wrapper);
        // The wrapper's getSSLServerSocket method is defined in Logback's source; we use reflection
        // to avoid compile‑time dependency on that exact method name.
        ServerSocket inner = (ServerSocket) wrapper.getClass()
                .getMethod("getSSLServerSocket")
                .invoke(wrapper);
        assertSame("Wrapper must encapsulate the socket returned by the delegate", mockedSocket, inner);
    }
}
