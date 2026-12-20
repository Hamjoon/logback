package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.mockito.ArgumentCaptor;

import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import java.net.InetAddress;
import java.lang.reflect.Field;

/**
 * Unit test for {@link ConfigurableSSLSocketFactory#createSocket(java.net.InetAddress, int)}.
 */
public class ConfigurableSSLSocketFactory_createSocket_2_SBDTest {

    @Test
    public void testCreateSocket() throws Exception {
        // Arrange – prepare mocks and test data
        SSLSocketFactory mockDelegate = Mockito.mock(SSLSocketFactory.class);
        SSLParametersConfiguration mockParameters = Mockito.mock(SSLParametersConfiguration.class);
        SSLSocket mockSocket = Mockito.mock(SSLSocket.class);

        InetAddress host = InetAddress.getByName("127.0.0.1");
        int port = 12345;

        // The delegate should return the mocked SSLSocket
        Mockito.when(mockDelegate.createSocket(host, port)).thenReturn(mockSocket);

        // Create the factory instance with the mocked configuration and delegate
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory(mockParameters, mockDelegate);

        // Act – invoke the method under test
        java.net.Socket resultSocket = factory.createSocket(host, port);

        // Assert – the returned socket is the one supplied by the delegate
        assertSame("Factory should return the socket created by the delegate", mockSocket, resultSocket);

        // Verify that the SSL parameters configuration was asked to configure the socket
        ArgumentCaptor<SSLConfigurableSocket> captor = ArgumentCaptor.forClass(SSLConfigurableSocket.class);
        Mockito.verify(mockParameters, Mockito.times(1)).configure(captor.capture());

        // The captured SSLConfigurableSocket must wrap the same SSLSocket instance
        SSLConfigurableSocket capturedWrapper = captor.getValue();

        // Use reflection to inspect the private 'socket' field of SSLConfigurableSocket
        Field innerSocketField = SSLConfigurableSocket.class.getDeclaredField("socket");
        innerSocketField.setAccessible(true);
        Object innerSocket = innerSocketField.get(capturedWrapper);
        assertSame("SSLConfigurableSocket should wrap the socket returned by the delegate",
                mockSocket, innerSocket);
    }
}
