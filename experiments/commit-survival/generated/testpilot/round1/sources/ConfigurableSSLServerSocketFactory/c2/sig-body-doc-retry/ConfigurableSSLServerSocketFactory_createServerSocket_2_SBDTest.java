package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;
import java.net.ServerSocket;

/**
 * Tests for {@link ConfigurableSSLServerSocketFactory#createServerSocket(int, int)}.
 */
public class ConfigurableSSLServerSocketFactory_createServerSocket_2_SBDTest {

    @Test
    public void testCreateServerSocket() throws Exception {
        // ----- arrange -------------------------------------------------------
        final int port = 12345;
        final int backlog = 50;

        // mock the delegate SSLServerSocketFactory
        SSLServerSocketFactory delegateMock = Mockito.mock(SSLServerSocketFactory.class);
        SSLServerSocket sslSocketMock = Mockito.mock(SSLServerSocket.class);
        Mockito.when(delegateMock.createServerSocket(port, backlog)).thenReturn(sslSocketMock);

        // mock the SSL parameters holder (the real class in Logback is
        // ch.qos.logback.core.net.ssl.SSLParametersConfiguration)
        SSLParametersConfiguration parametersMock = Mockito.mock(SSLParametersConfiguration.class);

        // create the factory under test, injecting the mocks via the constructor
        ConfigurableSSLServerSocketFactory factory =
                new ConfigurableSSLServerSocketFactory(parametersMock, delegateMock);

        // ----- act -----------------------------------------------------------
        ServerSocket result = factory.createServerSocket(port, backlog);

        // ----- assert --------------------------------------------------------
        // the returned socket must be the same SSLServerSocket that the delegate produced
        assertSame("Factory should return the socket created by the delegate",
                sslSocketMock, result);

        // verify that the delegate was called exactly once with the supplied arguments
        Mockito.verify(delegateMock, Mockito.times(1)).createServerSocket(port, backlog);

        // capture the argument passed to parameters.configure(...)
        ArgumentCaptor<SSLConfigurableServerSocket> captor =
                ArgumentCaptor.forClass(SSLConfigurableServerSocket.class);
        Mockito.verify(parametersMock, Mockito.times(1)).configure(captor.capture());

        SSLConfigurableServerSocket configuredWrapper = captor.getValue();
        assertNotNull("Configured wrapper must not be null", configuredWrapper);
        // No further inspection of the wrapper is required for this test.
    }
}
