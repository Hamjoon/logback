package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import javax.net.ServerSocketFactory;
import javax.net.ssl.SSLServerSocket;
import java.io.IOException;
import java.net.ServerSocket;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class ConfigurableSSLServerSocketFactory_createServerSocket_2_SBTest {

    @Test
    public void testCreateServerSocket() throws IOException {
        // Arrange
        int port = 12345;
        int backlog = 50;

        // Mock the delegate ServerSocketFactory
        ServerSocketFactory delegateFactory = mock(ServerSocketFactory.class);

        // Mock the SSLParametersConfiguration (the type used by ConfigurableSSLServerSocketFactory)
        SSLParametersConfiguration parameters = mock(SSLParametersConfiguration.class);

        // Mock the SSLServerSocket that the delegate will return
        SSLServerSocket mockedSslSocket = mock(SSLServerSocket.class);
        when(delegateFactory.createServerSocket(port, backlog)).thenReturn(mockedSslSocket);

        // Create the factory under test – note the constructor expects (parameters, delegate)
        ConfigurableSSLServerSocketFactory factory =
                new ConfigurableSSLServerSocketFactory(parameters, delegateFactory);

        // Act
        ServerSocket resultSocket = factory.createServerSocket(port, backlog);

        // Assert that the returned socket is exactly the one supplied by the delegate
        assertSame("Factory should return the socket created by the delegate",
                mockedSslSocket, resultSocket);

        // Verify that the parameters.configure method was invoked once with an SSLConfigurableServerSocket
        ArgumentCaptor<SSLConfigurableServerSocket> captor =
                ArgumentCaptor.forClass(SSLConfigurableServerSocket.class);
        verify(parameters, times(1)).configure(captor.capture());

        // The captured SSLConfigurableServerSocket must wrap the mocked SSLServerSocket
        SSLConfigurableServerSocket capturedConfigurable = captor.getValue();
        assertNotNull("Captured SSLConfigurableServerSocket must not be null", capturedConfigurable);
        // Use reflection to inspect the private field that holds the underlying socket
        try {
            java.lang.reflect.Field socketField = SSLConfigurableServerSocket.class
                    .getDeclaredField("socket");
            socketField.setAccessible(true);
            Object underlying = socketField.get(capturedConfigurable);
            assertSame("The SSLConfigurableServerSocket should wrap the socket returned by the delegate",
                    mockedSslSocket, underlying);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to inspect SSLConfigurableServerSocket internals: " + e.getMessage());
        }

        // Verify no other interactions with the delegate and parameters
        verifyNoMoreInteractions(delegateFactory, parameters);
    }
}
