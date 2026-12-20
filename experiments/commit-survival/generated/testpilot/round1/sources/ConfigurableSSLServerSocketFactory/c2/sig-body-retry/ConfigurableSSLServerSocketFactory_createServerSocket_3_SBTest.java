package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;
import org.mockito.ArgumentCaptor;

import javax.net.ServerSocketFactory;
import java.io.IOException;
import java.net.ServerSocket;
import javax.net.ssl.SSLServerSocket;
import java.lang.reflect.Field;

/**
 * Tests for {@link ConfigurableSSLServerSocketFactory#createServerSocket(int)}.
 */
public class ConfigurableSSLServerSocketFactory_createServerSocket_3_SBTest {

    @Test
    public void testCreateServerSocket() throws IOException {
        // Arrange
        int port = 12345;

        // Mock the delegate ServerSocketFactory
        ServerSocketFactory delegate = Mockito.mock(ServerSocketFactory.class);
        // Mock the SSLParameters (Logback's own class)
        SSLParameters parameters = Mockito.mock(SSLParameters.class);
        // Mock the SSLServerSocket that the delegate will return
        SSLServerSocket mockSslSocket = Mockito.mock(SSLServerSocket.class);

        // Configure the delegate to return the mocked SSLServerSocket
        Mockito.when(delegate.createServerSocket(port)).thenReturn(mockSslSocket);

        // Create the factory under test
        ConfigurableSSLServerSocketFactory factory =
                new ConfigurableSSLServerSocketFactory(delegate, parameters);

        // Act
        ServerSocket result = factory.createServerSocket(port);

        // -----------------------------------------------------------------
        // 1. The factory must return a wrapper (not the raw socket) that
        //    implements ServerSocket.  The wrapper should contain the mocked
        //    SSLServerSocket as its internal delegate.
        // -----------------------------------------------------------------
        assertNotNull("Factory must not return null", result);
        assertNotSame("Factory should wrap the socket, not return the raw delegate",
                mockSslSocket, result);

        // -----------------------------------------------------------------
        // 2. Verify that the SSLParameters.configure(...) method was called
        //    with the wrapper instance.
        // -----------------------------------------------------------------
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        Mockito.verify(parameters).configure(captor.capture());

        Object wrapper = captor.getValue();
        assertNotNull("Wrapper passed to configure must not be null", wrapper);

        // -----------------------------------------------------------------
        // 3. Inspect the wrapper via reflection to ensure it really holds the
        //    mocked SSLServerSocket in a field named "socket".
        // -----------------------------------------------------------------
        try {
            Field socketField = wrapper.getClass().getDeclaredField("socket");
            socketField.setAccessible(true);
            Object innerSocket = socketField.get(wrapper);
            assertSame("Wrapper must contain the original SSLServerSocket",
                    mockSslSocket, innerSocket);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to verify the internal socket of the wrapper: " + e);
        }

        // -----------------------------------------------------------------
        // 4. Verify that the delegate's createServerSocket was called exactly once.
        // -----------------------------------------------------------------
        Mockito.verify(delegate, Mockito.times(1)).createServerSocket(port);
    }
}
