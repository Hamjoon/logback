package ch.qos.logback.core.net.ssl;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.ServerSocketFactory;

import javax.net.ssl.SSLServerSocket;

import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

/**
 * Unit test for {@link ConfigurableSSLServerSocketFactory#createServerSocket(int)}.
 */
public class ConfigurableSSLServerSocketFactory_createServerSocket_3_SBDTest {

    @Test
    public void testCreateServerSocket() throws IOException {
        // ----- arrange -------------------------------------------------------
        final int port = 12345;

        // mock the delegate ServerSocketFactory
        ServerSocketFactory delegate = Mockito.mock(ServerSocketFactory.class);
        // mock the SSLServerSocket that the delegate will return
        SSLServerSocket sslSocket = Mockito.mock(SSLServerSocket.class);
        // make the delegate return the mocked SSLServerSocket
        Mockito.when(delegate.createServerSocket(port)).thenReturn(sslSocket);

        // mock the SSLParameters (the object that performs the configuration)
        SSLParameters parameters = Mockito.mock(SSLParameters.class);

        // instantiate the factory under test with the mocked collaborators
        ConfigurableSSLServerSocketFactory factory =
                new ConfigurableSSLServerSocketFactory(delegate, parameters);

        // ----- act -----------------------------------------------------------
        ServerSocket result = factory.createServerSocket(port);

        // ----- assert --------------------------------------------------------
        // the returned socket must be the same instance that the delegate produced
        assertSame("Factory should return the socket created by the delegate",
                sslSocket, result);

        // verify that the delegate was called exactly once with the correct port
        Mockito.verify(delegate, Mockito.times(1)).createServerSocket(port);

        // capture the argument passed to parameters.configure(...)
        ArgumentCaptor<SSLConfigurableServerSocket> captor =
                ArgumentCaptor.forClass(SSLConfigurableServerSocket.class);
        Mockito.verify(parameters, Mockito.times(1)).configure(captor.capture());

        // the captured SSLConfigurableServerSocket must wrap the same SSLServerSocket
        SSLConfigurableServerSocket configurable = captor.getValue();
        assertNotNull("Configurable wrapper must not be null", configurable);
        // SSLConfigurableServerSocket provides a getServerSocket() accessor in Logback
        // (if it does not, we fall back to reflection to obtain the underlying socket)
        ServerSocket wrapped = null;
        try {
            wrapped = (ServerSocket) configurable.getClass()
                    .getMethod("getServerSocket")
                    .invoke(configurable);
        } catch (Exception e) {
            // fallback – try to read a private field named 'socket'
            try {
                java.lang.reflect.Field f = configurable.getClass().getDeclaredField("socket");
                f.setAccessible(true);
                wrapped = (ServerSocket) f.get(configurable);
            } catch (Exception ex) {
                fail("Unable to retrieve the underlying socket from SSLConfigurableServerSocket");
            }
        }
        assertSame("The configurable wrapper must contain the original SSLServerSocket",
                sslSocket, wrapped);
    }
}
