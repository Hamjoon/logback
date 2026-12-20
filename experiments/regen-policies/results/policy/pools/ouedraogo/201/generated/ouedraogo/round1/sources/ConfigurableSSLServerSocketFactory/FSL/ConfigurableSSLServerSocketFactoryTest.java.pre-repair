package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import org.junit.Before;
import org.mockito.ArgumentCaptor;

import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;
import java.io.IOException;
import java.net.InetAddress;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ConfigurableSSLServerSocketFactoryTest {

    private SSLParametersConfiguration mockConfig;
    private SSLServerSocketFactory mockDelegate;
    private SSLServerSocket mockSocket;
    private ConfigurableSSLServerSocketFactory factory;

    @Before
    public void setUp() {
        mockConfig = mock(SSLParametersConfiguration.class);
        mockDelegate = mock(SSLServerSocketFactory.class);
        mockSocket = mock(SSLServerSocket.class);
        factory = new ConfigurableSSLServerSocketFactory(mockConfig, mockDelegate);
    }

    @Test
    public void createServerSocket_WithPortBacklogAndAddress_DelegatesAndConfigures() throws IOException {
        int port = 1234;
        int backlog = 50;
        InetAddress address = InetAddress.getByName("127.0.0.1");

        // stub delegate
        when(mockDelegate.createServerSocket(port, backlog, address)).thenReturn(mockSocket);

        // invoke
        java.net.ServerSocket result = factory.createServerSocket(port, backlog, address);

        // verify delegation
        verify(mockDelegate, times(1)).createServerSocket(port, backlog, address);
        // verify configuration was applied to the socket created by the delegate
        ArgumentCaptor<SSLConfigurable> captor = ArgumentCaptor.forClass(SSLConfigurable.class);
        verify(mockConfig, times(1)).configure(captor.capture());

        // the socket returned by the factory must be the same instance we mocked
        assertSame("Factory should return the socket created by delegate", mockSocket, result);

        // the argument passed to configure must wrap the same underlying SSLServerSocket
        SSLConfigurable configurablePassed = captor.getValue();
        assertNotNull("configure must be called with a non‑null SSLConfigurable", configurablePassed);
        // The concrete class is SSLConfigurableServerSocket (package‑private). Verify by class name.
        assertTrue("configure argument should be an SSLConfigurableServerSocket",
                configurablePassed.getClass().getSimpleName().contains("SSLConfigurableServerSocket"));
        // Use reflection to obtain the wrapped socket and compare identity
        try {
            java.lang.reflect.Field socketField = configurablePassed.getClass()
                    .getDeclaredField("socket");
            socketField.setAccessible(true);
            Object wrapped = socketField.get(configurablePassed);
            assertSame("The wrapped socket inside SSLConfigurableServerSocket must be the delegate socket",
                    mockSocket, wrapped);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to inspect the wrapped socket: " + e);
        }
    }

    @Test
    public void createServerSocket_WithPortAndBacklog_DelegatesAndConfigures() throws IOException {
        int port = 0;      // let the system pick a free port
        int backlog = 10;

        when(mockDelegate.createServerSocket(port, backlog)).thenReturn(mockSocket);

        java.net.ServerSocket result = factory.createServerSocket(port, backlog);

        verify(mockDelegate, times(1)).createServerSocket(port, backlog);
        verify(mockConfig, times(1)).configure(any(SSLConfigurable.class));

        assertSame(mockSocket, result);
    }

    @Test
    public void createServerSocket_WithPortOnly_DelegatesAndConfigures() throws IOException {
        int port = 0;

        when(mockDelegate.createServerSocket(port)).thenReturn(mockSocket);

        java.net.ServerSocket result = factory.createServerSocket(port);

        verify(mockDelegate, times(1)).createServerSocket(port);
        verify(mockConfig, times(1)).configure(any(SSLConfigurable.class));

        assertSame(mockSocket, result);
    }

    @Test(expected = ClassCastException.class)
    public void createServerSocket_DelegateReturnsNonSSLServerSocket_ThrowsClassCastException() throws IOException {
        // delegate returns a plain ServerSocket which cannot be cast to SSLServerSocket
        java.net.ServerSocket plainSocket = mock(java.net.ServerSocket.class);
        when(mockDelegate.createServerSocket(anyInt())).thenReturn((SSLServerSocket) plainSocket);

        // this should trigger a ClassCastException when the factory attempts the cast
        factory.createServerSocket(0);
    }
}
