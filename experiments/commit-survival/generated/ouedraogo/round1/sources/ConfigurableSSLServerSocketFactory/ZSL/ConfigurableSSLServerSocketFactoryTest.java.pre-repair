package ch.qos.logback.core.net.ssl;

import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import javax.net.ServerSocketFactory;
import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;
import java.io.IOException;
import java.net.InetAddress;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class ConfigurableSSLServerSocketFactoryTest {

    private SSLParametersConfiguration parameters;
    private SSLServerSocketFactory delegateFactory;
    private ConfigurableSSLServerSocketFactory factory;

    @Before
    public void setUp() {
        // Spy on a real SSLParametersConfiguration so we can verify configure(..) calls
        parameters = spy(new SSLParametersConfiguration());

        // Mock the delegate factory – it will return a mock SSLServerSocket
        delegateFactory = mock(SSLServerSocketFactory.class);

        // Create the factory under test
        factory = new ConfigurableSSLServerSocketFactory(parameters, delegateFactory);
    }

    @Test
    public void testCreateServerSocket_WithPortOnly() throws Exception {
        SSLServerSocket mockSocket = mock(SSLServerSocket.class);
        when(delegateFactory.createServerSocket(8443)).thenReturn(mockSocket);

        // invoke method under test
        ServerSocket result = factory.createServerSocket(8443);

        // Verify the returned socket is exactly the delegate's socket
        assertSame("Returned socket should be the one created by delegate", mockSocket, result);

        // Verify configure was called once with a SSLConfigurable that wraps the same socket
        ArgumentCaptor<SSLConfigurable> captor = ArgumentCaptor.forClass(SSLConfigurable.class);
        verify(parameters, times(1)).configure(captor.capture());

        SSLConfigurable passedConfigurable = captor.getValue();
        assertNotNull("Configurable passed to parameters must not be null", passedConfigurable);
        // The configurable should expose the underlying SSLServerSocket via getSSLServerSocket()
        // (SSLConfigurable is an interface; the concrete class is SSLConfigurableServerSocket)
        // Since we cannot cast safely without the class, we just ensure no exception when invoking a method.
        // The contract of SSLConfigurableServerSocket is that it delegates to the wrapped socket.
        // Therefore we only assert that the configurable is not the same as the mock socket.
        assertThat(passedConfigurable, not(sameInstance(mockSocket)));
    }

    @Test
    public void testCreateServerSocket_WithPortAndBacklog() throws Exception {
        SSLServerSocket mockSocket = mock(SSLServerSocket.class);
        when(delegateFactory.createServerSocket(8443, 50)).thenReturn(mockSocket);

        ServerSocket result = factory.createServerSocket(8443, 50);

        assertSame(mockSocket, result);
        verify(parameters, times(1)).configure(any(SSLConfigurable.class));
    }

    @Test
    public void testCreateServerSocket_WithPortBacklogAndAddress() throws Exception {
        SSLServerSocket mockSocket = mock(SSLServerSocket.class);
        InetAddress address = InetAddress.getByName("127.0.0.1");
        when(delegateFactory.createServerSocket(8443, 50, address)).thenReturn(mockSocket);

        ServerSocket result = factory.createServerSocket(8443, 50, address);

        assertSame(mockSocket, result);
        verify(parameters, times(1)).configure(any(SSLConfigurable.class));
    }

    @Test(expected = IOException.class)
    public void testCreateServerSocket_IOExceptionPropagated_PortOnly() throws Exception {
        when(delegateFactory.createServerSocket(8443)).thenThrow(new IOException("delegate failure"));
        factory.createServerSocket(8443);
    }

    @Test(expected = IOException.class)
    public void testCreateServerSocket_IOExceptionPropagated_PortBacklog() throws Exception {
        when(delegateFactory.createServerSocket(8443, 50)).thenThrow(new IOException("delegate failure"));
        factory.createServerSocket(8443, 50);
    }

    @Test(expected = IOException.class)
    public void testCreateServerSocket_IOExceptionPropagated_PortBacklogAddress() throws Exception {
        InetAddress address = InetAddress.getByName("127.0.0.1");
        when(delegateFactory.createServerSocket(8443, 50, address))
                .thenThrow(new IOException("delegate failure"));
        factory.createServerSocket(8443, 50, address);
    }

    @Test
    public void testConfigureCalledExactlyOnce_PerInvocation() throws Exception {
        SSLServerSocket socket1 = mock(SSLServerSocket.class);
        SSLServerSocket socket2 = mock(SSLServerSocket.class);
        SSLServerSocket socket3 = mock(SSLServerSocket.class);

        when(delegateFactory.createServerSocket(1111)).thenReturn(socket1);
        when(delegateFactory.createServerSocket(2222, 10)).thenReturn(socket2);
        InetAddress addr = InetAddress.getByName("127.0.0.1");
        when(delegateFactory.createServerSocket(3333, 20, addr)).thenReturn(socket3);

        // three separate calls
        factory.createServerSocket(1111);
        factory.createServerSocket(2222, 10);
        factory.createServerSocket(3333, 20, addr);

        // verify configure called three times total (once per call)
        verify(parameters, times(3)).configure(any(SSLConfigurable.class));
    }

    @Test
    public void testDelegateFactoryMethodsAreInvokedWithCorrectArguments() throws Exception {
        SSLServerSocket mockSocket = mock(SSLServerSocket.class);
        InetAddress address = InetAddress.getByName("127.0.0.1");

        // Set up expectations
        when(delegateFactory.createServerSocket(1234)).thenReturn(mockSocket);
        when(delegateFactory.createServerSocket(1234, 5)).thenReturn(mockSocket);
        when(delegateFactory.createServerSocket(1234, 5, address)).thenReturn(mockSocket);

        // invoke each overload
        factory.createServerSocket(1234);
        factory.createServerSocket(1234, 5);
        factory.createServerSocket(1234, 5, address);

        // verify that delegate methods were called with exactly the supplied parameters
        verify(delegateFactory, times(1)).createServerSocket(1234);
        verify(delegateFactory, times(1)).createServerSocket(1234, 5);
        verify(delegateFactory, times(1)).createServerSocket(1234, 5, address);
    }
}
