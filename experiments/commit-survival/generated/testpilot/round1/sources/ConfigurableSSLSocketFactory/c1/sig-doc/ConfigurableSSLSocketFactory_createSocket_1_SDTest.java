package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.SSLSocket;
import java.net.InetAddress;
import java.net.Socket;
import java.lang.reflect.Field;

/**
 * Unit test for {@link ConfigurableSSLSocketFactory#createSocket(InetAddress, int, InetAddress, int)}.
 */
public class ConfigurableSSLSocketFactory_createSocket_1_SDTest {

    @Test
    public void testCreateSocket() throws Exception {
        // Arrange – create mock SSL infrastructure
        SSLContext mockContext = Mockito.mock(SSLContext.class);
        SSLSocketFactory mockFactory = Mockito.mock(SSLSocketFactory.class);
        SSLSocket mockSocket = Mockito.mock(SSLSocket.class);

        // Define the behaviour of the mock factory
        InetAddress remoteAddr = InetAddress.getByName("127.0.0.1");
        InetAddress localAddr = InetAddress.getByName("127.0.0.2");
        int remotePort = 8443;
        int localPort = 0; // let the OS pick a local port

        Mockito.when(mockContext.getSocketFactory()).thenReturn(mockFactory);
        Mockito.when(mockFactory.createSocket(remoteAddr, remotePort, localAddr, localPort))
               .thenReturn(mockSocket);

        // Instantiate the class under test
        ConfigurableSSLSocketFactory factoryUnderTest = new ConfigurableSSLSocketFactory();

        // Inject the mocked SSLContext via reflection (ConfigurableSSLSocketFactory does not expose a public setter)
        Field ctxField = ConfigurableSSLSocketFactory.class.getDeclaredField("sslContext");
        ctxField.setAccessible(true);
        ctxField.set(factoryUnderTest, mockContext);

        // Act – invoke the method under test
        Socket result = factoryUnderTest.createSocket(remoteAddr, remotePort, localAddr, localPort);

        // Assert – the returned socket should be the mock we prepared
        assertThat(result, is(sameInstance(mockSocket)));

        // Verify that the underlying factory was called with the exact arguments
        Mockito.verify(mockFactory, Mockito.times(1))
               .createSocket(remoteAddr, remotePort, localAddr, localPort);
    }
}
