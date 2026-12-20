package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfigurableSocket;
import ch.qos.logback.core.net.ssl.SSLParameters;
import org.junit.Test;
import org.mockito.ArgumentMatcher;
import org.mockito.Mockito;

import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import java.io.IOException;
import java.lang.reflect.Field;
import java.net.InetAddress;
import java.net.Socket;

import static org.junit.Assert.assertSame;
import static org.mockito.Mockito.*;

public class ConfigurableSSLSocketFactory_createSocket_1_SBTest {

    @Test
    public void testCreateSocket() throws Exception {
        // Arrange – test data
        InetAddress address = InetAddress.getByName("1.2.3.4");
        InetAddress localAddress = InetAddress.getByName("5.6.7.8");
        int port = 1234;
        int localPort = 5678;

        // Mock the SSLSocket that the delegate will return
        SSLSocket mockSslSocket = mock(SSLSocket.class);

        // Mock the delegate SSLSocketFactory
        SSLSocketFactory delegateMock = mock(SSLSocketFactory.class);
        when(delegateMock.createSocket(address, port, localAddress, localPort)).thenReturn(mockSslSocket);

        // Mock the SSLParameters (the object that configures the socket)
        SSLParameters parametersMock = mock(SSLParameters.class);

        // Create the factory under test and inject the mocks via reflection
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory();

        Field delegateField = ConfigurableSSLSocketFactory.class.getDeclaredField("delegate");
        delegateField.setAccessible(true);
        delegateField.set(factory, delegateMock);

        Field parametersField = ConfigurableSSLSocketFactory.class.getDeclaredField("parameters");
        parametersField.setAccessible(true);
        parametersField.set(factory, parametersMock);

        // Act – invoke the method under test
        Socket resultSocket = factory.createSocket(address, port, localAddress, localPort);

        // Assert – the returned socket is the one supplied by the delegate
        assertSame("Factory should return the socket created by the delegate", mockSslSocket, resultSocket);

        // Verify that the delegate was called with the exact arguments
        verify(delegateMock, times(1)).createSocket(address, port, localAddress, localPort);

        // Verify that the parameters.configure method was called with an SSLConfigurableSocket
        // that wraps the same SSLSocket instance we supplied.
        verify(parametersMock, times(1)).configure(argThat(new ArgumentMatcher<SSLConfigurableSocket>() {
            @Override
            public boolean matches(SSLConfigurableSocket argument) {
                try {
                    // SSLConfigurableSocket holds the underlying socket in a private field named "socket"
                    Field socketField = SSLConfigurableSocket.class.getDeclaredField("socket");
                    socketField.setAccessible(true);
                    Object inner = socketField.get(argument);
                    return inner == mockSslSocket;
                } catch (Exception e) {
                    return false;
                }
            }
        }));
    }
}
