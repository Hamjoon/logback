package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;
import java.net.InetAddress;
import java.net.ServerSocket;

/**
 * Tests {@link ConfigurableSSLServerSocketFactory#createServerSocket(int, int, InetAddress)}.
 */
public class ConfigurableSSLServerSocketFactory_createServerSocket_1_SDTest {

    @Test
    public void testCreateServerSocket() throws Exception {
        // ----- arrange -------------------------------------------------------
        int port = 0;                     // let the OS pick a free port
        int backlog = 42;
        InetAddress bindAddr = InetAddress.getByName("127.0.0.1");

        // mock the low‑level SSLServerSocket that the factory will finally return
        SSLServerSocket mockSslSocket = Mockito.mock(SSLServerSocket.class);

        // mock the SSLServerSocketFactory that the ConfigurableSSLServerSocketFactory
        // delegates to (obtained from an SSLContext)
        SSLServerSocketFactory mockFactory = Mockito.mock(SSLServerSocketFactory.class);
        Mockito.when(mockFactory.createServerSocket(port, backlog, bindAddr))
               .thenReturn(mockSslSocket);

        // mock an SSLContext that hands out the mocked factory
        SSLContext mockContext = Mockito.mock(SSLContext.class);
        Mockito.when(mockContext.getServerSocketFactory()).thenReturn(mockFactory);

        // mock the SSLParametersConfiguration required by the constructor
        SSLParametersConfiguration mockParamsConfig = Mockito.mock(SSLParametersConfiguration.class);

        // instantiate the class under test and inject the mocked SSLContext
        ConfigurableSSLServerSocketFactory factory =
                new ConfigurableSSLServerSocketFactory(mockParamsConfig, mockFactory);

        // The class does not expose a public setter for the SSLContext, so we set the
        // private field via reflection.
        java.lang.reflect.Field ctxField = ConfigurableSSLServerSocketFactory.class
                .getDeclaredField("sslContext");
        ctxField.setAccessible(true);
        ctxField.set(factory, mockContext);

        // additionally configure the factory to require client authentication
        // (this will cause the factory to invoke setNeedClientAuth on the socket)
        java.lang.reflect.Method needAuthMethod = ConfigurableSSLServerSocketFactory.class
                .getMethod("setNeedClientAuth", boolean.class);
        needAuthMethod.invoke(factory, true);

        // ----- act -----------------------------------------------------------
        ServerSocket result = factory.createServerSocket(port, backlog, bindAddr);

        // ----- assert --------------------------------------------------------
        // the returned socket must be the mock we prepared
        assertSame("Factory should return the socket produced by the underlying SSLServerSocketFactory",
                mockSslSocket, result);

        // verify that the underlying factory was called with the exact arguments
        Mockito.verify(mockFactory, Mockito.times(1))
               .createServerSocket(port, backlog, bindAddr);

        // because we asked the factory to need client auth, it must have called
        // setNeedClientAuth(true) on the created socket
        Mockito.verify(mockSslSocket, Mockito.times(1)).setNeedClientAuth(true);
    }
}
