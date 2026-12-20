package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocketFactory;
import java.lang.reflect.Field;
import java.net.Socket;

/**
 * Unit test for {@link ConfigurableSSLSocketFactory#createSocket(String, int)}.
 */
public class ConfigurableSSLSocketFactory_createSocket_4_SDTest {

    @Test
    public void testCreateSocket() throws Exception {
        // Arrange – prepare the host/port and the mocks that will be returned.
        final String host = "example.com";
        final int port = 443;

        Socket mockedSocket = Mockito.mock(Socket.class);
        SSLSocketFactory mockedFactory = Mockito.mock(SSLSocketFactory.class);
        SSLContext mockedContext = Mockito.mock(SSLContext.class);
        SSLParametersConfiguration mockedConfig = Mockito.mock(SSLParametersConfiguration.class);
        SSLSocketFactory fallbackFactory = Mockito.mock(SSLSocketFactory.class); // second ctor arg

        // The SSLContext should return our mocked SSLSocketFactory.
        Mockito.when(mockedContext.getSocketFactory()).thenReturn(mockedFactory);
        // The SSLSocketFactory should return the mocked Socket when asked for host/port.
        Mockito.when(mockedFactory.createSocket(host, port)).thenReturn(mockedSocket);

        // Create a real ConfigurableSSLSocketFactory instance using the required constructor.
        ConfigurableSSLSocketFactory factory =
                new ConfigurableSSLSocketFactory(mockedConfig, fallbackFactory);

        // Inject the mocked SSLContext into the factory via reflection (the field is private).
        Field sslContextField = ConfigurableSSLSocketFactory.class.getDeclaredField("sslContext");
        sslContextField.setAccessible(true);
        sslContextField.set(factory, mockedContext);

        // Act – invoke the method under test.
        Socket result = factory.createSocket(host, port);

        // Assert – the socket returned must be the one supplied by the mocked SSLSocketFactory.
        assertThat("Returned socket should be the mocked instance", result, sameInstance(mockedSocket));

        // Verify that the delegation chain was exercised exactly once.
        Mockito.verify(mockedContext, Mockito.times(1)).getSocketFactory();
        Mockito.verify(mockedFactory, Mockito.times(1)).createSocket(host, port);
    }
}
