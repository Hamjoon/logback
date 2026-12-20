package ch.qos.logback.core.net.ssl;

// JUnit 4
import org.junit.Test;
import static org.junit.Assert.*;

// Hamcrest (optional, not used but kept as per original imports)
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

// Mockito
import org.mockito.Mockito;
import static org.mockito.Mockito.*;
import org.mockito.ArgumentCaptor;

// JDK
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import java.net.InetAddress;
import java.net.Socket;
import java.lang.reflect.Field;

/**
 * Tests {@link ConfigurableSSLSocketFactory#createSocket(String, int, InetAddress, int)}.
 */
public class ConfigurableSSLSocketFactory_createSocket_3_SBDTest {

    @Test
    public void testCreateSocket() throws Exception {
        // -----------------------------------------------------------------
        // Arrange
        // -----------------------------------------------------------------
        final String host = "example.com";
        final int port = 443;
        final InetAddress localHost = InetAddress.getByName("127.0.0.1");
        final int localPort = 12345;

        // Mock the SSLSocket that the delegate will return
        SSLSocket mockSslSocket = mock(SSLSocket.class);

        // Mock the delegate SSLSocketFactory
        SSLSocketFactory mockDelegate = mock(SSLSocketFactory.class);
        when(mockDelegate.createSocket(host, port, localHost, localPort)).thenReturn(mockSslSocket);

        // Mock the SSLParameters that will receive the configurable socket
        SSLParameters mockParameters = mock(SSLParameters.class);

        // Create the factory under test
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory();

        // Inject the mocks into the private fields of the factory
        Field delegateField = ConfigurableSSLSocketFactory.class.getDeclaredField("delegate");
        delegateField.setAccessible(true);
        delegateField.set(factory, mockDelegate);

        Field parametersField = ConfigurableSSLSocketFactory.class.getDeclaredField("parameters");
        parametersField.setAccessible(true);
        parametersField.set(factory, mockParameters);

        // -----------------------------------------------------------------
        // Act
        // -----------------------------------------------------------------
        Socket result = factory.createSocket(host, port, localHost, localPort);

        // -----------------------------------------------------------------
        // Assert
        // -----------------------------------------------------------------
        // The socket returned by the factory must be the exact instance supplied
        // by the delegate.
        assertSame("Factory should return the socket produced by the delegate",
                mockSslSocket, result);

        // Verify that the parameters.configure(...) method was invoked exactly once
        // with an SSLConfigurableSocket that wraps the same SSLSocket.
        ArgumentCaptor<SSLConfigurableSocket> captor =
                ArgumentCaptor.forClass(SSLConfigurableSocket.class);
        verify(mockParameters, times(1)).configure(captor.capture());

        SSLConfigurableSocket passedConfigurable = captor.getValue();

        // SSLConfigurableSocket does not expose the wrapped socket publicly, so we
        // reach in via reflection to confirm it is the mockSslSocket.
        Field socketField = SSLConfigurableSocket.class.getDeclaredField("socket");
        socketField.setAccessible(true);
        Object innerSocket = socketField.get(passedConfigurable);
        assertSame("SSLConfigurableSocket should wrap the socket returned by the delegate",
                mockSslSocket, innerSocket);
    }
}
