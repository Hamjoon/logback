package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import java.io.IOException;
import java.net.InetAddress;
import java.net.Socket;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConfigurableSSLSocketFactory_createSocket_1_SBDTest {

    @Test
    public void testCreateSocket() throws Exception {
        // Arrange
        InetAddress remoteAddr = InetAddress.getByName("1.2.3.4");
        InetAddress localAddr = InetAddress.getByName("5.6.7.8");
        int remotePort = 1234;
        int localPort = 5678;

        // Mock the delegate SSLSocketFactory and the socket it should return
        SSLSocketFactory delegateFactory = Mockito.mock(SSLSocketFactory.class);
        SSLSocket mockSocket = Mockito.mock(SSLSocket.class);
        Mockito.when(delegateFactory.createSocket(remoteAddr, remotePort, localAddr, localPort))
                .thenReturn(mockSocket);

        // Mock the SSLParameters that will be used to configure the socket
        SSLParameters mockParameters = Mockito.mock(SSLParameters.class);

        // Create the factory under test and inject the mocks
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory();
        // The class provides public setters for the two collaborators
        factory.setDelegate(delegateFactory);
        factory.setParameters(mockParameters);

        // Act
        Socket result = factory.createSocket(remoteAddr, remotePort, localAddr, localPort);

        // Assert that the returned socket is the one produced by the delegate
        assertSame("Factory should return the socket created by the delegate", mockSocket, result);

        // Verify that the delegate was called exactly once with the expected arguments
        Mockito.verify(delegateFactory, Mockito.times(1))
                .createSocket(remoteAddr, remotePort, localAddr, localPort);

        // Capture the argument passed to SSLParameters.configure(...)
        ArgumentCaptor<SSLConfigurableSocket> captor = ArgumentCaptor.forClass(SSLConfigurableSocket.class);
        Mockito.verify(mockParameters, Mockito.times(1)).configure(captor.capture());

        // The captured SSLConfigurableSocket must wrap the same SSLSocket instance
        SSLConfigurableSocket captured = captor.getValue();
        assertNotNull("configure should receive a non‑null SSLConfigurableSocket", captured);
        // Use reflection to obtain the underlying socket (the field is named 'socket' in the real class)
        java.lang.reflect.Field socketField = SSLConfigurableSocket.class.getDeclaredField("socket");
        socketField.setAccessible(true);
        Object underlying = socketField.get(captured);
        assertSame("SSLConfigurableSocket must wrap the socket returned by the delegate",
                mockSocket, underlying);
    }
}
