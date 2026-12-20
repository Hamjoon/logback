package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.sameInstance;

import org.mockito.Mockito;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocketFactory;
import java.lang.reflect.Field;
import java.net.InetAddress;
import java.net.Socket;

/**
 * Unit test for {@link ConfigurableSSLSocketFactory#createSocket(String, int, InetAddress, int)}.
 * The test verifies that the factory delegates the socket creation to the {@link SSLContext}
 * supplied to it.
 */
public class ConfigurableSSLSocketFactory_createSocket_3_SDTest {

    @Test
    public void testCreateSocket() throws Exception {
        // Arrange – prepare the parameters
        String host = "example.com";
        int port = 443;
        InetAddress localHost = InetAddress.getByName("127.0.0.1");
        int localPort = 0; // let the system pick a free port

        // Mock collaborators
        SSLContext mockContext = Mockito.mock(SSLContext.class);
        SSLSocketFactory mockFactory = Mockito.mock(SSLSocketFactory.class);
        Socket mockSocket = Mockito.mock(Socket.class);
        SSLParametersConfiguration mockConfig = Mockito.mock(SSLParametersConfiguration.class);
        SSLSocketFactory fallbackFactory = Mockito.mock(SSLSocketFactory.class);

        // Define mock behaviour
        Mockito.when(mockContext.getSocketFactory()).thenReturn(mockFactory);
        Mockito.when(mockFactory.createSocket(host, port, localHost, localPort)).thenReturn(mockSocket);

        // Create the instance under test using the required constructor
        ConfigurableSSLSocketFactory factory =
                new ConfigurableSSLSocketFactory(mockConfig, fallbackFactory);

        // Inject the mocked SSLContext via reflection (the field is private)
        Field ctxField = ConfigurableSSLSocketFactory.class.getDeclaredField("sslContext");
        ctxField.setAccessible(true);
        ctxField.set(factory, mockContext);

        // Act – invoke the method under test
        Socket result = factory.createSocket(host, port, localHost, localPort);

        // Assert – the returned socket must be the one supplied by the mock factory
        assertThat("Returned socket should be the mock socket", result, sameInstance(mockSocket));

        // Verify that the delegation happened with the exact arguments
        Mockito.verify(mockFactory, Mockito.times(1))
                .createSocket(host, port, localHost, localPort);
    }
}
