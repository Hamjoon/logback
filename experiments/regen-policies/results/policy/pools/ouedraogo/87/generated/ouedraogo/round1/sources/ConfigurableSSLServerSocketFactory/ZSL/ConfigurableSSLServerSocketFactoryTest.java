package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import org.junit.Before;
import org.junit.Rule;
import org.junit.rules.ExpectedException;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import javax.net.ServerSocketFactory;
import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;
import java.io.IOException;
import java.net.InetAddress;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link ConfigurableSSLServerSocketFactory}.
 *
 * The tests verify that:
 * <ul>
 *   <li>Each {@code createServerSocket} overload forwards the call to the delegate factory.</li>
 *   <li>The {@link SSLParametersConfiguration#configure(SSLConfigurable)} method is invoked with a wrapper that contains the socket created by the delegate.</li>
 *   <li>The socket returned by the factory is exactly the socket produced by the delegate.</li>
 *   <li>IOExceptions thrown by the delegate are propagated unchanged.</li>
 * </ul>
 *
 * The test uses real instances of {@link ConfigurableSSLServerSocketFactory} together with
 * Mockito‑based stubs for {@link SSLServerSocketFactory} and {@link SSLServerSocket}.
 * A tiny concrete subclass of {@link SSLParametersConfiguration} is used to capture the
 * {@link SSLConfigurable} argument passed to {@code configure()}.
 */
public class ConfigurableSSLServerSocketFactoryTest {

    /** Helper subclass that records the {@link SSLConfigurable} passed to {@code configure}. */
    private static class RecordingSSLParametersConfiguration extends SSLParametersConfiguration {
        private SSLConfigurable receivedConfigurable;
        private boolean configureCalled = false;

        @Override
        public void configure(SSLConfigurable socket) {
            this.configureCalled = true;
            this.receivedConfigurable = socket;
        }

        public boolean isConfigureCalled() {
            return configureCalled;
        }

        public SSLConfigurable getReceivedConfigurable() {
            return receivedConfigurable;
        }
    }

    private SSLServerSocketFactory mockDelegateFactory;
    private SSLServerSocket mockSocket;
    private RecordingSSLParametersConfiguration recordingParameters;
    private ConfigurableSSLServerSocketFactory factory;

    @Before
    public void setUp() {
        // Create Mockito mocks for the JDK classes (allowed – they are not part of Logback)
        mockDelegateFactory = mock(SSLServerSocketFactory.class);
        mockSocket = mock(SSLServerSocket.class);

        // Record calls to the configuration object
        recordingParameters = new RecordingSSLParametersConfiguration();

        // Build the factory under test
        factory = new ConfigurableSSLServerSocketFactory(recordingParameters, mockDelegateFactory);
    }

    @Test
    public void createServerSocket_portOnly_usesDelegateAndConfigures() throws Exception {
        // Arrange
        int port = 12345;
        when(mockDelegateFactory.createServerSocket(port)).thenReturn(mockSocket);

        // Act
        SSLServerSocket result = (SSLServerSocket) factory.createServerSocket(port);

        // Assert – delegate was invoked correctly
        verify(mockDelegateFactory, times(1)).createServerSocket(port);
        // Assert – the returned socket is the exact one supplied by the delegate
        assertSame("Returned socket must be the delegate's socket", mockSocket, result);
        // Assert – configuration was performed
        assertTrue("configure() should have been called", recordingParameters.isConfigureCalled());
        assertNotNull("configure() must receive a non‑null SSLConfigurable", recordingParameters.getReceivedConfigurable());

        // Additional sanity check: the wrapper should hold the same underlying socket.
        // Since SSLConfigurableServerSocket does not expose the socket, we use reflection.
        SSLConfigurable wrapper = recordingParameters.getReceivedConfigurable();
        java.lang.reflect.Field socketField = wrapper.getClass().getDeclaredField("socket");
        socketField.setAccessible(true);
        Object innerSocket = socketField.get(wrapper);
        assertSame("The wrapper should contain the delegate socket", mockSocket, innerSocket);
    }

    @Test
    public void createServerSocket_portBacklog_usesDelegateAndConfigures() throws Exception {
        // Arrange
        int port = 54321;
        int backlog = 50;
        when(mockDelegateFactory.createServerSocket(port, backlog)).thenReturn(mockSocket);

        // Act
        SSLServerSocket result = (SSLServerSocket) factory.createServerSocket(port, backlog);

        // Assert – delegate interaction
        verify(mockDelegateFactory, times(1)).createServerSocket(port, backlog);
        assertSame(mockSocket, result);
        // Assert – configuration called
        assertTrue(recordingParameters.isConfigureCalled());
        assertNotNull(recordingParameters.getReceivedConfigurable());

        // Verify the wrapper encloses the same socket (reflection as above)
        SSLConfigurable wrapper = recordingParameters.getReceivedConfigurable();
        java.lang.reflect.Field socketField = wrapper.getClass().getDeclaredField("socket");
        socketField.setAccessible(true);
        Object innerSocket = socketField.get(wrapper);
        assertSame(mockSocket, innerSocket);
    }

    @Test
    public void createServerSocket_portBacklogAddress_usesDelegateAndConfigures() throws Exception {
        // Arrange
        int port = 11111;
        int backlog = 10;
        InetAddress address = InetAddress.getByName("127.0.0.1");
        when(mockDelegateFactory.createServerSocket(port, backlog, address)).thenReturn(mockSocket);

        // Act
        SSLServerSocket result = (SSLServerSocket) factory.createServerSocket(port, backlog, address);

        // Assert – delegate interaction
        verify(mockDelegateFactory, times(1)).createServerSocket(port, backlog, address);
        assertSame(mockSocket, result);
        // Assert – configuration called
        assertTrue(recordingParameters.isConfigureCalled());
        assertNotNull(recordingParameters.getReceivedConfigurable());

        // Verify wrapper's internal socket via reflection
        SSLConfigurable wrapper = recordingParameters.getReceivedConfigurable();
        java.lang.reflect.Field socketField = wrapper.getClass().getDeclaredField("socket");
        socketField.setAccessible(true);
        Object innerSocket = socketField.get(wrapper);
        assertSame(mockSocket, innerSocket);
    }

    @Rule
    public ExpectedException thrown = ExpectedException.none();

    @Test
    public void createServerSocket_delegateThrowsIOException_propagates() throws Exception {
        // Arrange
        int port = 9999;
        IOException expected = new IOException("delegate failure");
        when(mockDelegateFactory.createServerSocket(port)).thenThrow(expected);

        // Expect the same exception to bubble up
        thrown.expect(IOException.class);
        thrown.expectMessage("delegate failure");

        // Act
        factory.createServerSocket(port);
    }
}
