package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import org.junit.Test;
import org.mockito.Mockito;

import javax.net.ssl.SSLSocketFactory;
import java.lang.reflect.Field;
import java.net.Socket;

import static org.junit.Assert.assertSame;
import static org.mockito.Mockito.*;

public class ConfigurableSSLSocketFactory_createSocket_4_SDTest {

    @Test
    public void testCreateSocket() throws Exception {
        // Arrange
        String host = "example.com";
        int port = 443;

        // Mock the underlying SSLSocketFactory and the Socket it should return
        SSLSocketFactory mockDefaultFactory = mock(SSLSocketFactory.class);
        Socket mockSocket = mock(Socket.class);
        when(mockDefaultFactory.createSocket(host, port)).thenReturn(mockSocket);

        // Create the ConfigurableSSLSocketFactory instance
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory();

        // Use reflection to replace the private 'defaultFactory' field with our mock
        Field defaultFactoryField = ConfigurableSSLSocketFactory.class.getDeclaredField("defaultFactory");
        defaultFactoryField.setAccessible(true);
        defaultFactoryField.set(factory, mockDefaultFactory);

        // Act
        Socket result = factory.createSocket(host, port);

        // Assert
        assertSame("The socket returned by createSocket should be the one provided by the mocked default factory",
                mockSocket, result);
        // Verify that the mock default factory was called exactly once with the expected arguments
        verify(mockDefaultFactory, times(1)).createSocket(host, port);
        verifyNoMoreInteractions(mockDefaultFactory);
    }
}
