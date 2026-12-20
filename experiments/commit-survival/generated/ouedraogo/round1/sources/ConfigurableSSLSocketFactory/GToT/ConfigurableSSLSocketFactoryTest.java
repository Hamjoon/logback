package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import org.junit.Before;
import org.junit.Rule;
import org.junit.rules.ExpectedException;

import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import java.io.IOException;
import java.net.InetAddress;
import java.net.UnknownHostException;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link ConfigurableSSLSocketFactory}.
 *
 * The tests cover:
 * <ul>
 *   <li>normal operation of each {@code createSocket} overload</li>
 *   <li>propagation of {@link IOException} and {@link UnknownHostException}</li>
 *   <li>behaviour when the delegate returns a non‑SSL socket (ClassCastException)</li>
 *   <li>behaviour when the {@code SSLParametersConfiguration} instance is {@code null}
 *       (NullPointerException)</li>
 * </ul>
 *
 * All objects are created using the public constructors / factory methods that
 * appear in the supplied source code.  Mockito is used only for the
 * {@link SSLSocketFactory} delegate and the {@link SSLSocket} instances – these
 * classes belong to the JDK, not to the Logback library, so mocking them is
 * allowed by the problem statement.
 */
public class ConfigurableSSLSocketFactoryTest {

    private InetAddress localhost;
    private InetAddress otherHost;

    @Before
    public void setUp() throws Exception {
        localhost = InetAddress.getByName("127.0.0.1");
        otherHost = InetAddress.getByName("192.168.0.1");
    }

    /*** --------------------------------------------------------------------
     *  Helper to build a factory with a mock delegate that returns the given
     *  SSLSocket (or plain Socket) when any of its {@code createSocket} methods
     *  are invoked.
     * ------------------------------------------------------------------- */
    private ConfigurableSSLSocketFactory buildFactory(SSLSocketFactory delegate,
                                                      SSLParametersConfiguration parameters) {
        return new ConfigurableSSLSocketFactory(parameters, delegate);
    }

    /*** --------------------------------------------------------------------
     *  Normal behaviour tests – the delegate returns a proper {@link SSLSocket}
     *  and the configuration object is invoked exactly once.
     * ------------------------------------------------------------------- */

    @Test
    public void createSocket_InetAddress_InetAddress_AllParams_Normal() throws Exception {
        // arrange
        SSLSocket mockSocket = mock(SSLSocket.class);
        SSLSocketFactory mockDelegate = mock(SSLSocketFactory.class);
        when(mockDelegate.createSocket(localhost, 8443, otherHost, 0)).thenReturn(mockSocket);

        SSLParametersConfiguration mockConfig = mock(SSLParametersConfiguration.class);
        ConfigurableSSLSocketFactory factory = buildFactory(mockDelegate, mockConfig);

        // act
        SSLSocket result = (SSLSocket) factory.createSocket(localhost, 8443, otherHost, 0);

        // assert
        assertSame("Factory should return the socket produced by the delegate", mockSocket, result);
        verify(mockConfig, times(1)).configure(any(SSLConfigurable.class));
    }

    @Test
    public void createSocket_InetAddress_Port_Normal() throws Exception {
        SSLSocket mockSocket = mock(SSLSocket.class);
        SSLSocketFactory mockDelegate = mock(SSLSocketFactory.class);
        when(mockDelegate.createSocket(otherHost, 443)).thenReturn(mockSocket);

        SSLParametersConfiguration mockConfig = mock(SSLParametersConfiguration.class);
        ConfigurableSSLSocketFactory factory = buildFactory(mockDelegate, mockConfig);

        SSLSocket result = (SSLSocket) factory.createSocket(otherHost, 443);
        assertSame(mockSocket, result);
        verify(mockConfig, times(1)).configure(any(SSLConfigurable.class));
    }

    @Test
    public void createSocket_String_InetAddress_AllParams_Normal() throws Exception {
        SSLSocket mockSocket = mock(SSLSocket.class);
        SSLSocketFactory mockDelegate = mock(SSLSocketFactory.class);
        when(mockDelegate.createSocket("example.com", 8443, localhost, 0)).thenReturn(mockSocket);

        SSLParametersConfiguration mockConfig = mock(SSLParametersConfiguration.class);
        ConfigurableSSLSocketFactory factory = buildFactory(mockDelegate, mockConfig);

        SSLSocket result = (SSLSocket) factory.createSocket("example.com", 8443, localhost, 0);
        assertSame(mockSocket, result);
        verify(mockConfig, times(1)).configure(any(SSLConfigurable.class));
    }

    @Test
    public void createSocket_String_Port_Normal() throws Exception {
        SSLSocket mockSocket = mock(SSLSocket.class);
        SSLSocketFactory mockDelegate = mock(SSLSocketFactory.class);
        when(mockDelegate.createSocket("example.org", 443)).thenReturn(mockSocket);

        SSLParametersConfiguration mockConfig = mock(SSLParametersConfiguration.class);
        ConfigurableSSLSocketFactory factory = buildFactory(mockDelegate, mockConfig);

        SSLSocket result = (SSLSocket) factory.createSocket("example.org", 443);
        assertSame(mockSocket, result);
        verify(mockConfig, times(1)).configure(any(SSLConfigurable.class));
    }

    /*** --------------------------------------------------------------------
     *  Exception propagation tests
     * ------------------------------------------------------------------- */

    @Test(expected = IOException.class)
    public void createSocket_InetAddress_InetAddress_AllParams_DelegateThrowsIOException()
            throws Exception {
        SSLSocketFactory mockDelegate = mock(SSLSocketFactory.class);
        when(mockDelegate.createSocket(localhost, 1, otherHost, 2)).thenThrow(new IOException("boom"));

        SSLParametersConfiguration mockConfig = mock(SSLParametersConfiguration.class);
        ConfigurableSSLSocketFactory factory = buildFactory(mockDelegate, mockConfig);

        factory.createSocket(localhost, 1, otherHost, 2);
    }

    @Test(expected = IOException.class)
    public void createSocket_InetAddress_Port_DelegateThrowsIOException() throws Exception {
        SSLSocketFactory mockDelegate = mock(SSLSocketFactory.class);
        when(mockDelegate.createSocket(otherHost, 1)).thenThrow(new IOException("ioe"));

        SSLParametersConfiguration mockConfig = mock(SSLParametersConfiguration.class);
        ConfigurableSSLSocketFactory factory = buildFactory(mockDelegate, mockConfig);

        factory.createSocket(otherHost, 1);
    }

    @Test(expected = UnknownHostException.class)
    public void createSocket_String_InetAddress_AllParams_DelegateThrowsUnknownHostException()
            throws Exception {
        SSLSocketFactory mockDelegate = mock(SSLSocketFactory.class);
        when(mockDelegate.createSocket("unknown.host", 1234, localhost, 0))
                .thenThrow(new UnknownHostException("unknown host"));

        SSLParametersConfiguration mockConfig = mock(SSLParametersConfiguration.class);
        ConfigurableSSLSocketFactory factory = buildFactory(mockDelegate, mockConfig);

        factory.createSocket("unknown.host", 1234, localhost, 0);
    }

    @Test(expected = UnknownHostException.class)
    public void createSocket_String_Port_DelegateThrowsUnknownHostException() throws Exception {
        SSLSocketFactory mockDelegate = mock(SSLSocketFactory.class);
        when(mockDelegate.createSocket("nonexistent", 443))
                .thenThrow(new UnknownHostException("nonexistent"));

        SSLParametersConfiguration mockConfig = mock(SSLParametersConfiguration.class);
        ConfigurableSSLSocketFactory factory = buildFactory(mockDelegate, mockConfig);

        factory.createSocket("nonexistent", 443);
    }

    /*** --------------------------------------------------------------------
     *  Edge‑case tests – wrong delegate type and null configuration
     * ------------------------------------------------------------------- */

    @Test(expected = ClassCastException.class)
    public void createSocket_InetAddress_Port_DelegateReturnsNonSSLSocket_ShouldThrowClassCastException()
            throws Exception {
        // The delegate returns a plain Socket (mocked as Object) which cannot be cast to SSLSocket
        SSLSocketFactory mockDelegate = mock(SSLSocketFactory.class);
        when(mockDelegate.createSocket(otherHost, 443)).thenReturn(mock(Socket.class));

        SSLParametersConfiguration mockConfig = mock(SSLParametersConfiguration.class);
        ConfigurableSSLSocketFactory factory = buildFactory(mockDelegate, mockConfig);

        factory.createSocket(otherHost, 443);
    }

    @Test(expected = NullPointerException.class)
    public void createSocket_WithNullParameters_ShouldThrowNPEWhenConfiguring()
            throws Exception {
        // delegate works fine and returns a proper SSLSocket
        SSLSocket mockSocket = mock(SSLSocket.class);
        SSLSocketFactory mockDelegate = mock(SSLSocketFactory.class);
        when(mockDelegate.createSocket(localhost, 8443)).thenReturn(mockSocket);

        // Pass a null SSLParametersConfiguration – the factory stores it, but the
        // call to parameters.configure(...) will cause an NPE.
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory(null, mockDelegate);

        factory.createSocket(localhost, 8443);
    }

    /*** --------------------------------------------------------------------
     *  Verify that the configuration object receives a wrapper that actually
     *  implements {@link SSLConfigurable} and contains the original socket.
     * ------------------------------------------------------------------- */

    @Test
    public void configureIsCalledWithCorrectWrapper() throws Exception {
        SSLSocket mockSocket = mock(SSLSocket.class);
        SSLSocketFactory mockDelegate = mock(SSLSocketFactory.class);
        when(mockDelegate.createSocket(localhost, 8443)).thenReturn(mockSocket);

        SSLParametersConfiguration spyConfig = spy(new SSLParametersConfiguration());

        ConfigurableSSLSocketFactory factory = buildFactory(mockDelegate, spyConfig);
        factory.createSocket(localhost, 8443);

        // capture the argument passed to configure()
        verify(spyConfig, times(1)).configure(argThat(argument -> {
            // the argument must be an SSLConfigurable and must wrap the same socket
            if (!(argument instanceof SSLConfigurable)) {
                return false;
            }
            SSLConfigurable configurable = (SSLConfigurable) argument;
            // The concrete wrapper class in Logback is SSLConfigurableSocket;
            // we simply ensure that calling getSocket (via reflection) returns our mock.
            try {
                java.lang.reflect.Method m = configurable.getClass().getMethod("getSocket");
                Object inner = m.invoke(configurable);
                return inner == mockSocket;
            } catch (Exception e) {
                return false;
            }
        }));
    }
}
