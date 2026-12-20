package ch.qos.logback.core.net.ssl;

// Use this package and copy the imports your test needs.
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;
import javax.net.ssl.SSLParameters;
import java.io.IOException;
import java.net.ServerSocket;

/**
 * Tests for {@link ConfigurableSSLServerSocketFactory#createServerSocket(int)}.
 */
public class ConfigurableSSLServerSocketFactory_createServerSocket_3_SBTest {

    @Test
    public void testCreateServerSocket() throws IOException {
        // ----- arrange -------------------------------------------------------
        final int port = 12345;

        // mock the delegate ServerSocketFactory
        SSLServerSocketFactory delegate = Mockito.mock(SSLServerSocketFactory.class);

        // mock the SSLServerSocket that the delegate will return
        SSLServerSocket mockSslSocket = Mockito.mock(SSLServerSocket.class);
        Mockito.when(delegate.createServerSocket(port)).thenReturn(mockSslSocket);

        // mock the SSLParameters (the class used by ConfigurableSSLServerSocketFactory)
        SSLParameters parameters = Mockito.mock(SSLParameters.class);

        // create the factory under test – the real class has a constructor that
        // accepts the delegate and the parameters.
        ConfigurableSSLServerSocketFactory factory =
                new ConfigurableSSLServerSocketFactory(delegate, parameters);

        // ----- act -----------------------------------------------------------
        ServerSocket result = factory.createServerSocket(port);

        // ----- assert --------------------------------------------------------
        // the returned socket must be the same instance the delegate produced
        assertSame("Factory should return the socket created by the delegate",
                mockSslSocket, result);

        // the delegate must have been called exactly once with the given port
        Mockito.verify(delegate, Mockito.times(1)).createServerSocket(port);

        // the parameters.configure method must have been invoked once with a
        // SSLConfigurableServerSocket that wraps the mockSslSocket.
        ArgumentCaptor<SSLConfigurableServerSocket> captor =
                ArgumentCaptor.forClass(SSLConfigurableServerSocket.class);
        Mockito.verify(parameters, Mockito.times(1)).configure(captor.capture());

        SSLConfigurableServerSocket captured = captor.getValue();
        assertNotNull("configure should have been called with a non‑null wrapper", captured);

        // Verify that the wrapper really delegates to the mock SSLServerSocket.
        // The underlying field name is not part of the public API, so we use
        // reflection to inspect it.  Logback's implementation uses a private
        // field called either “socket” or “delegate”.
        Object underlying = null;
        try {
            java.lang.reflect.Field f = SSLConfigurableServerSocket.class.getDeclaredField("socket");
            f.setAccessible(true);
            underlying = f.get(captured);
        } catch (NoSuchFieldException ignored) {
            // try the alternative name used in older versions
            try {
                java.lang.reflect.Field f = SSLConfigurableServerSocket.class.getDeclaredField("delegate");
                f.setAccessible(true);
                underlying = f.get(captured);
            } catch (NoSuchFieldException | IllegalAccessException e) {
                fail("Unable to locate the underlying SSLServerSocket field: " + e);
            }
        } catch (IllegalAccessException e) {
            fail("Unable to access the underlying SSLServerSocket field: " + e);
        }

        assertThat("The wrapper should contain the socket returned by the delegate",
                underlying, sameInstance(mockSslSocket));
    }
}
