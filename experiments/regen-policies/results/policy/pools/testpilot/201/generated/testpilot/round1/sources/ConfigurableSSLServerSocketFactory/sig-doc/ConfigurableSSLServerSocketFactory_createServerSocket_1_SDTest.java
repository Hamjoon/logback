package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;
import java.io.IOException;
import java.lang.reflect.Field;
import java.net.InetAddress;
import java.net.ServerSocket;

/**
 * Tests {@link ConfigurableSSLServerSocketFactory#createServerSocket(int, int, InetAddress)}.
 */
public class ConfigurableSSLServerSocketFactory_createServerSocket_1_SDTest {

    @Test
    public void testCreateServerSocket() throws Exception {
        // --- arrange ---------------------------------------------------------
        // mock the delegate SSLServerSocketFactory
        SSLServerSocketFactory mockDelegate = Mockito.mock(SSLServerSocketFactory.class);
        // mock the SSLServerSocket that the delegate will return
        SSLServerSocket mockSocket = Mockito.mock(SSLServerSocket.class);
        // configure the delegate to return the mock socket for any arguments
        Mockito.when(mockDelegate.createServerSocket(
                Mockito.anyInt(),
                Mockito.anyInt(),
                Mockito.any(InetAddress.class)))
                .thenReturn(mockSocket);

        // instantiate the factory under test
        ConfigurableSSLServerSocketFactory factory = new ConfigurableSSLServerSocketFactory();

        // inject the mock delegate via reflection (the field is private)
        Field delegateField = ConfigurableSSLServerSocketFactory.class.getDeclaredField("delegate");
        delegateField.setAccessible(true);
        delegateField.set(factory, mockDelegate);

        // set some configuration that the factory should apply to the socket
        String[] protocols = new String[] { "TLSv1.2" };
        String[] cipherSuites = new String[] { "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256" };
        factory.setEnabledProtocols(protocols);
        factory.setEnabledCipherSuites(cipherSuites);
        factory.setNeedClientAuth(true);
        factory.setWantClientAuth(false); // explicit false to verify it is not set to true

        // --- act -------------------------------------------------------------
        InetAddress bindAddr = InetAddress.getByName("127.0.0.1");
        ServerSocket result = factory.createServerSocket(0, 50, bindAddr);

        // --- assert ----------------------------------------------------------
        // the returned socket should be the mock we prepared
        assertSame("Factory should return the socket produced by the delegate",
                mockSocket, result);

        // verify that the factory applied the configuration to the socket
        Mockito.verify(mockSocket).setEnabledProtocols(protocols);
        Mockito.verify(mockSocket).setEnabledCipherSuites(cipherSuites);
        Mockito.verify(mockSocket).setNeedClientAuth(true);
        // wantClientAuth should be set to false (the default) – we verify the call
        Mockito.verify(mockSocket).setWantClientAuth(false);
        // ensure no other unexpected interactions
        Mockito.verifyNoMoreInteractions(mockSocket, mockDelegate);
    }
}
